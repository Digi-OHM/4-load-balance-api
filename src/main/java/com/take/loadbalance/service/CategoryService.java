package com.take.loadbalance.service;

import com.take.loadbalance.entity.CategoryEntity;
import com.take.loadbalance.repository.CategoryRepository;
import com.take.loadbalance.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class CategoryService {
    private final CategoryRepository categoryRepository;

    public Optional<CategoryEntity> getCategoryByCodeService(String categoryCode) {
        return categoryRepository.findByCategoryCodeAndIsDeleteFalse(categoryCode);
    }

    public Optional<CategoryEntity> postEditCategoryService(CategoryEntity categoryEntity) {
        Optional<CategoryEntity> optEntity = categoryRepository.findByCategoryCodeAndIsDeleteFalse(categoryEntity.getCategoryCode());
        if (optEntity.isEmpty()) {
            return Optional.empty();
        }

        CategoryEntity existing = optEntity.get();
        Optional<CategoryEntity> duplicate = categoryRepository.findByCategoryNameAndIsDeleteFalse(categoryEntity.getCategoryName());
        if (duplicate.isPresent() && !duplicate.get().getCategoryCode().equals(categoryEntity.getCategoryCode())) {
            return Optional.empty();
        }

        existing.setCategoryName(categoryEntity.getCategoryName());
        existing.setUpdateAt(LocalDateTime.now());
        existing.setUpdateBy(SecurityUtils.getCurrentUsername());
        return Optional.of(categoryRepository.save(existing));
    }


    public Optional<CategoryEntity> deleteCategoryByCode(String categoryCode) {
        Optional<CategoryEntity> optEntity = categoryRepository.findByCategoryCodeAndIsDeleteFalse(categoryCode);
        if (optEntity.isEmpty()) {
            return Optional.empty();
        }

        CategoryEntity existing = optEntity.get();
        existing.setIsDelete(1);
        existing.setUpdateAt(LocalDateTime.now());
        existing.setUpdateBy(SecurityUtils.getCurrentUsername());

        return Optional.of(categoryRepository.save(existing));
    }


    public Optional<CategoryEntity> postCreateCategoryService(CategoryEntity categoryEntity) {
        if (categoryRepository.existsByCategoryNameAndIsDeleteFalse(categoryEntity.getCategoryName())){
            return Optional.empty();
        }

        var lastCode = categoryRepository.findTopByOrderByIdDesc()
                .map(CategoryEntity::getCategoryCode)
                .orElse("C000");

        CategoryEntity entity = new CategoryEntity();
        entity.setCategoryCode("C" + String.format("%03d", Integer.parseInt(lastCode.substring(1)) + 1));
        entity.setCategoryName(categoryEntity.getCategoryName());
        entity.setCreateAt(LocalDateTime.now());
        entity.setCreateBy(SecurityUtils.getCurrentUsername());
        entity.setIsDelete(0);

        return Optional.of(categoryRepository.save(entity));
    }

    public Page<CategoryEntity> getCategoryPageableService(Integer page, Integer size, String searchKey){
        Pageable pageable = PageRequest.of(page, size);
        return categoryRepository.searchCategories(0, searchKey, pageable);
    }
}
