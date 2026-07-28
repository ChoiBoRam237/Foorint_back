package com.example.foorint_back.FootPrint.repository;

import com.example.foorint_back.FootPrint.entity.FootPrintImg;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FootPrintImgRepository extends JpaRepository<FootPrintImg, Long> {
    List<FootPrintImg> findByUser_Code(Long userCode);

    List<FootPrintImg> findByFootPrint_Code(Long footPrintCode);

    @Query("""
        SELECT f
        FROM FootPrintImg f
        WHERE f.user.code = :userCode
            
        AND (
            :year = -1
            OR FUNCTION('YEAR', f.createdAt) = :year
        )
    """)
    List<FootPrintImg> findByFilter(
        @Param("userCode") Long userCode,
        @Param("year") Integer year
    );
}
