package com.example.lab6.repository;

import com.example.lab6.entity.Users;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UsersRepository extends JpaRepository<Users, Integer>{

    Optional<Users> findByUsernameIgnoreCase(String username);

}
