package com.example.foorint_back.Category.repository;

import com.example.foorint_back.Category.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {
    List<Category> findByUser_CodeOrUserIsNull(Long userCode);
}
