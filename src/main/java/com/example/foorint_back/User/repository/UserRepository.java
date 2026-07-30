package com.example.foorint_back.User.repository;

import com.example.foorint_back.User.entity.User;
import com.example.foorint_back.User.enums.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository  extends JpaRepository<User, Long>{
    Optional<User> findBySocialId(String socialId);
    Optional<User> findByUserRole(UserRole userRole);
}
