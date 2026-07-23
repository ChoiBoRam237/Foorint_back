package com.example.foorint_back.FootPrint.repository;

import com.example.foorint_back.FootPrint.entity.FootPrint;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FootPrintRepository extends JpaRepository<FootPrint, Long> {
}
