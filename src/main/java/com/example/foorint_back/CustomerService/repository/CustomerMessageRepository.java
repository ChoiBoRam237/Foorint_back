package com.example.foorint_back.CustomerService.repository;

import com.example.foorint_back.CustomerService.entity.CustomerMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CustomerMessageRepository extends JpaRepository<CustomerMessage, Long> {
    List<CustomerMessage> findByCustomerRoom_Code(Long customerRoomCode);
    Optional<CustomerMessage> findFirstByChatRoom_CodeAndTypeOrderByCreatedAtDesc(Long customerRoomCode);
    Long countByCustomerRoom_CodeAndCodeGreaterThan(Long customerRoomCode, Long code);
    void deleteByCustomerRoom_Code(Long customerRoomCode);
}
