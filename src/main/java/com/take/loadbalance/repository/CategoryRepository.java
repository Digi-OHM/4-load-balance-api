package com.take.loadbalance.repository;

import com.take.loadbalance.entity.CategoryEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface CategoryRepository extends JpaRepository<CategoryEntity, Long> {
    Optional<CategoryEntity> findByCategoryCodeAndIsDeleteFalse(String categoryCode);

    @Query("SELECT c FROM CategoryEntity c WHERE c.isDelete = :isDelete AND (:searchKey IS NULL OR :searchKey = '' OR LOWER(c.categoryCode) LIKE LOWER(CONCAT('%', :searchKey, '%')) OR LOWER(c.categoryName) LIKE LOWER(CONCAT('%', :searchKey, '%')))")
    Page<CategoryEntity> searchCategories(@Param("isDelete") Integer isDelete, @Param("searchKey") String searchKey, Pageable pageable);

    Optional<CategoryEntity> findTopByOrderByIdDesc();

    boolean existsByCategoryNameAndIsDeleteFalse(String categoryName);
    Optional<CategoryEntity> findByCategoryNameAndIsDeleteFalse(String categoryName);

}

