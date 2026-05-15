package com.example.lab6.config;

import com.example.lab6.entity.Users;
import com.example.lab6.repository.UsersRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.JdbcUserDetailsManager;
import org.springframework.security.provisioning.UserDetailsManager;
import org.springframework.security.web.DefaultRedirectStrategy;
import org.springframework.security.web.RedirectStrategy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.savedrequest.DefaultSavedRequest;

import javax.sql.DataSource;

@Configuration
public class WebSecurityConfig {

    private final UsersRepository usersRepository;

    public WebSecurityConfig(UsersRepository usersRepository) {
        this.usersRepository = usersRepository;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public UserDetailsManager users(DataSource dataSource) {
        JdbcUserDetailsManager users = new JdbcUserDetailsManager(dataSource);

        // Query 1: Obtener usuario y contraseña
        // Orden: username, password, enabled
        String sql1 = "SELECT username, password, enabled FROM users WHERE username = ?";
        users.setUsersByUsernameQuery(sql1);

        // Query 2: Obtener el rol del usuario
        // Orden: username, authority
        String sql2 = "SELECT name FROM roles JOIN users on roles.id = users.role_idWHERE id = ?";
        users.setAuthoritiesByUsernameQuery(sql2);

        return users;
    }

    @Bean
    public UserDetailsService userDetailsService() {

        return username -> {

            Users usuario = usersRepository
                    .findByUsernameIgnoreCase(username)
                    .orElseThrow(() ->
                            new UsernameNotFoundException("Usuario no encontrado"));

            return User.builder()
                    .username(usuario.getUsername())
                    .password(usuario.getPassword())
                    .build();
        };
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

        http
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/login").permitAll()



                        .requestMatchers("/admin/dashboard", "/mesas/editar/**", "/mesas/borrar/**").hasAuthority("ROLE_ADMIN")
                        .requestMatchers("/mesas/guardar").hasAuthority("ADMIN")


                        .requestMatchers("/user/dashboard").hasAnyAuthority( "ROLE_USER")
                        .anyRequest().authenticated()

                )

                .formLogin(form -> form
                        .successHandler((request, response, authentication) -> {
                            HttpSession session = request.getSession();
                            String username = authentication.getName();
                            var usuario = usersRepository.findByUsernameIgnoreCase(username);
                            session.setAttribute("usuario", usuario);
                            // Obtener la página que intentó acceder antes del login
                            DefaultSavedRequest defaultSavedRequest =
                                    (DefaultSavedRequest) request.getSession()
                                            .getAttribute("SPRING_SECURITY_SAVED_REQUEST");

//                            if (defaultSavedRequest != null) {
//                                // Si vino de una URL protegida, ir a esa URL
//                                String targetURL = defaultSavedRequest.getRedirectUrl();
//                                redirectStrategy.sendRedirect(request, response, targetURL);
//                            } else {
                                // Si no, redireccionar según el rol
                                String rol = authentication.getAuthorities().stream()
                                        .findFirst()
                                        .map(GrantedAuthority::getAuthority)
                                        .orElse("");

                                if ("ROL_ADMIN".equals(rol)) {
                                    response.sendRedirect("/admin/dashboard");
                                } else if ("ROL_USER".equals(rol)) {
                                    response.sendRedirect("/user/dashboard");
                                }
//                            }
                        })
                                .loginPage("/login")
                        .loginProcessingUrl("/processLogin")

                        .permitAll()
                )

                .logout(logout -> logout
                        .logoutUrl("/logout")
                );

        http.csrf(csrf -> csrf.disable());

        return http.build();
    }



}
