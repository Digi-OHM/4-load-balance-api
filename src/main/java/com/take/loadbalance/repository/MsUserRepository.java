package com.take.loadbalance.repository;

import com.take.loadbalance.entity.MsUserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface MsUserRepository extends JpaRepository<MsUserEntity, Long> {
    MsUserEntity findByUserCode(String userCode);
    Optional<MsUserEntity> findByUsernameAndIsDelete(String username, Integer isDelete);
    Optional<MsUserEntity> findByUsername(String username);

    @Query("SELECT COALESCE(MAX(u.id), 0) FROM MsUserEntity u")
    Long findLastId();
}
