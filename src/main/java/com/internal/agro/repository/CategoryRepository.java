package com.internal.agro.repository;

import com.internal.agro.entity.category.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface CategoryRepository extends JpaRepository<Category, Long> {

    @Query(value = """
        SELECT c.* 
        FROM categories c
        LEFT JOIN product_categories pc ON c.id = pc.category_id
        GROUP BY c.id
        ORDER BY COUNT(pc.product_id) DESC
        LIMIT 5
    """, nativeQuery = true)
    List<Category> findTop5ByProductCountNative();
}

