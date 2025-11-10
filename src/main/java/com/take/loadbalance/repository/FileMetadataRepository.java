package com.take.loadbalance.repository;

import com.take.loadbalance.entity.FileMetadataEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface FileMetadataRepository extends JpaRepository <FileMetadataEntity, Long> {

    Optional<FileMetadataEntity> findTopByOrderByIdDesc();

    @Query("SELECT f FROM FileMetadataEntity f WHERE f.isDelete = :isDelete AND f.fileOn = :fileOn AND (:searchKey IS NULL OR :searchKey = '' OR LOWER(f.fileCode) LIKE LOWER(CONCAT('%', :searchKey, '%')) OR LOWER(f.fileName) LIKE LOWER(CONCAT('%', :searchKey, '%')))")
    Page<FileMetadataEntity> searchFiles(@Param("isDelete") Integer isDelete, @Param("fileOn") String fileOn, @Param("searchKey") String searchKey, Pageable pageable);

    Optional<FileMetadataEntity> findByFileCodeAndIsDeleteFalse(String fileCode);

}
