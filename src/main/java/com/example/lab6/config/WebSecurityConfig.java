package com.example.lab6.config;

import com.example.lab6.entity.Users;
import com.example.lab6.repository.UsersRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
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

@Configuration
public class WebSecurityConfig {

    private final UsersRepository usersRepository;

    public WebSecurityConfig(UsersRepository usersRepository) {
        this.usersRepository = usersRepository;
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
                        .anyRequest().authenticated()


                        .requestMatchers("/mesas/nuevo", "/mesas/editar/**", "/mesas/borrar/**").hasAuthority("ROLE_ADMIN")
                        .requestMatchers("/mesas/guardar").hasAuthority("ADMIN")


                        .requestMatchers("/reservas/lista").hasAnyAuthority( "ROLE_USER")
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
                                    response.sendRedirect("/admin/canciones");
                                } else if ("ROL_USER".equals(rol)) {
                                    response.sendRedirect("/user/playlist");
                                }
//                            }
                        })
                        .permitAll()
                )

                .logout(logout -> logout
                        .logoutSuccessUrl("/login?logout")
                );

        http.csrf(csrf -> csrf.disable());

        return http.build();
    }

}
