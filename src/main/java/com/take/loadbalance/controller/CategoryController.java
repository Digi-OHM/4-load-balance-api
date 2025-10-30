package com.take.loadbalance.controller;

import com.take.loadbalance.entity.CategoryEntity;
import com.take.loadbalance.service.CategoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RequestMapping(path = "/api/category")
@RestController
@Slf4j
@RequiredArgsConstructor
public class CategoryController {
    private final CategoryService categoryService;

    @GetMapping("/{categoryCode}")
    public ResponseEntity<CategoryEntity> getCategoryByCode(@PathVariable String categoryCode) {
        return categoryService.getCategoryByCodeService(categoryCode)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping("/create")
    public ResponseEntity<String> postCreateCategory(@RequestBody CategoryEntity categoryEntity) {
        return categoryService.postCreateCategoryService(categoryEntity)
                .map(saved -> ResponseEntity.ok("Category created with code: " + saved.getCategoryCode()))
                .orElseGet(() -> ResponseEntity.badRequest().body("Category name already exists"));
    }

    @PostMapping("/edit")
    public ResponseEntity<String> postEditCategory(@RequestBody CategoryEntity categoryEntity) {
        return categoryService.postEditCategoryService(categoryEntity)
                .map(saved -> ResponseEntity.ok("Category edited with code: " + saved.getCategoryCode()))
                .orElseGet(() -> ResponseEntity.badRequest().body("Category not found to edit: " + categoryEntity.getCategoryCode()));
    }

    @DeleteMapping("/delete/{categoryCode}")
    public ResponseEntity<String> deleteCategory(@PathVariable String categoryCode) {
        return categoryService.deleteCategoryByCode(categoryCode)
                .map(saved -> ResponseEntity.ok("Category deleted with code: " + saved.getCategoryCode()))
                .orElseGet(() -> ResponseEntity.badRequest().body("Category not found: " + categoryCode));
    }

    @GetMapping("/page") // input Integer page, Integer size, String searchKey
    public ResponseEntity<Page<CategoryEntity>> getCategoryPageable( @RequestParam(defaultValue = "0") Integer page, @RequestParam(defaultValue = "10") Integer size, @RequestParam(required = false) String searchKey ) {
        return ResponseEntity.ok(categoryService.getCategoryPageableService(page, size, searchKey));
    }

}
