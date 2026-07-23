package com.example.foorint_back.FootPrint.repository;

import com.example.foorint_back.FootPrint.entity.FootPrintImg;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FootPrintImgRepository extends JpaRepository<FootPrintImg, Long> {
    List<FootPrintImg> findByFootPrint_Code(Long footPrintCode);
}
