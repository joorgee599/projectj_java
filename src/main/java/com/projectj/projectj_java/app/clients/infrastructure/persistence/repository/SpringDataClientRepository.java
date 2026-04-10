package com.projectj.projectj_java.app.clients.infrastructure.persistence.repository;

import com.projectj.projectj_java.app.clients.infrastructure.persistence.entity.ClientEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SpringDataClientRepository extends JpaRepository<ClientEntity, Long> {
    @Query("SELECT c FROM ClientEntity c WHERE c.email = :email AND c.deletedAt IS NULL")
    Optional<ClientEntity> findByEmailAndDeletedAtIsNull(@Param("email") String email);

    @Query("SELECT c FROM ClientEntity c WHERE c.document = :document AND c.deletedAt IS NULL")
    Optional<ClientEntity> findByDocumentAndDeletedAtIsNull(@Param("document") String document);

    @Query("SELECT COUNT(c) > 0 FROM ClientEntity c WHERE c.email = :email AND c.deletedAt IS NULL")
    boolean existsByEmailAndDeletedAtIsNull(@Param("email") String email);

    @Query("SELECT COUNT(c) > 0 FROM ClientEntity c WHERE c.email = :email AND c.id <> :id AND c.deletedAt IS NULL")
    boolean existsByEmailAndIdNotAndDeletedAtIsNull(@Param("email") String email, @Param("id") Long id);

    @Query("SELECT COUNT(c) > 0 FROM ClientEntity c WHERE c.document = :document AND c.deletedAt IS NULL")
    boolean existsByDocumentAndDeletedAtIsNull(@Param("document") String document);

    @Query("SELECT COUNT(c) > 0 FROM ClientEntity c WHERE c.document = :document AND c.id <> :id AND c.deletedAt IS NULL")
    boolean existsByDocumentAndIdNotAndDeletedAtIsNull(@Param("document") String document, @Param("id") Long id);

    @Query("SELECT c FROM ClientEntity c WHERE c.deletedAt IS NULL")
    Page<ClientEntity> findAllNotDeleted(Pageable pageable);

    @Query("SELECT c FROM ClientEntity c WHERE c.deletedAt IS NULL ORDER BY c.createdAt DESC")
    List<ClientEntity> findAllNotDeleted();

    @Query("SELECT c FROM ClientEntity c WHERE c.status = 1 AND c.deletedAt IS NULL ORDER BY c.name ASC")
    List<ClientEntity> findAllActive();

    @Modifying
    @Query("UPDATE ClientEntity c SET c.status = 0, c.deletedAt = CURRENT_TIMESTAMP WHERE c.id = :id AND c.deletedAt IS NULL")
    void softDeleteById(@Param("id") Long id);

    @Query("SELECT c FROM ClientEntity c WHERE c.userId = :userId AND c.deletedAt IS NULL")
    Optional<ClientEntity> findByUserIdAndDeletedAtIsNull(@Param("userId") Long userId);

    @Modifying
    @Query("UPDATE ClientEntity c SET c.status = 0, c.deletedAt = CURRENT_TIMESTAMP WHERE c.userId = :userId AND c.deletedAt IS NULL")
    void softDeleteByUserId(@Param("userId") Long userId);
}
