package com.example.foorint_back.FootPrint.repository;

import com.example.foorint_back.FootPrint.entity.FootPrint;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface FootPrintRepository extends JpaRepository<FootPrint, Long> {
    List<FootPrint> findByUser_Code(Long userCode);
    List<FootPrint> findByUser_CodeAndLocationOrderByStartDate(Long userCode, String location);

    @Query("""
        SELECT f
        FROM FootPrint f
        WHERE f.user.code = :userCode
    
        AND (
            :year = -1
            OR FUNCTION('YEAR', f.startDate) = :year
        )
    
        AND (
            :categoryCode = -1
            OR f.category.code = :categoryCode
        )
    
        AND (
            :keyword = ''
            OR f.title LIKE CONCAT('%', :keyword, '%')
        )
    """)
    List<FootPrint> findByFilter(
        @Param("userCode") Long userCode,
        @Param("year") Integer year,
        @Param("categoryCode") Integer categoryCode,
        @Param("keyword") String keyword
    );

    @Query("""
        SELECT DISTINCT FUNCTION('YEAR', f.startDate)
        FROM FootPrint f
        WHERE f.user.code = :userCode
        ORDER BY FUNCTION('YEAR', f.startDate) DESC
    """)
    List<Long> findYearListByUserCode(Long userCode);

    @Query("""
        SELECT f
        FROM FootPrint f
        WHERE f.user.code = :userCode
            AND YEAR(f.startDate) = :year
            AND MONTH(f.startDate) = :month
    """)
    List<FootPrint> findByYearAndMonth(
        @Param("userCode") Long userCode,
        @Param("year") Integer year,
        @Param("month") Integer month
    );

    @Query("""
        SELECT f
        FROM FootPrint f
        WHERE f.user.code = :userCode
            AND YEAR(f.startDate) = :year
            AND MONTH(f.startDate) = :month
            AND DAY(f.startDate) = :day
    """)
    List<FootPrint> findByYearAndMonthAndDate(
        @Param("userCode") Long userCode,
        @Param("year") Integer year,
        @Param("month") Integer month,
        @Param("day") Integer day
    );
}
