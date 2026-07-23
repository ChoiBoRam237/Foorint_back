package com.example.foorint_back.User.repository;

import com.example.foorint_back.User.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository  extends JpaRepository<User, Long>{
    Optional<User> findBySocialId(String socialId);
}
