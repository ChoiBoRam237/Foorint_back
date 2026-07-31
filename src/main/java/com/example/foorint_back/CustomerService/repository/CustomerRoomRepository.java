package com.example.foorint_back.CustomerService.repository;

import com.example.foorint_back.CustomerService.entity.CustomerRoom;
import com.example.foorint_back.User.enums.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CustomerRoomRepository extends JpaRepository<CustomerRoom, Long> {
    Optional<CustomerRoom> findByUser_Code(Long userCode);
    Boolean existsByUser_Code(Long userCode);

    @Query("""
        SELECT DISTINCT cm.customerRoom
        FROM CustomerMessage cm
        WHERE cm.user.userRole <> :userRole
    """)
    List<CustomerRoom> findRoomsHasUserMessage(@Param("userRole") UserRole userRole);
}