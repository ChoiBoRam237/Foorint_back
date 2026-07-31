package com.example.foorint_back.CustomerService.repository;

import com.example.foorint_back.CustomerService.entity.CustomerRoom;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CustomerRoomRepository extends JpaRepository<CustomerRoom, Long> {
    Optional<CustomerRoom> findByUser_Code(Long userCode);
    Boolean existsByUser_Code(Long userCode);
}
