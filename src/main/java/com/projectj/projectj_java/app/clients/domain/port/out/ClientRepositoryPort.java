package com.projectj.projectj_java.app.clients.domain.port.out;

import com.projectj.projectj_java.app.clients.domain.model.Client;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface ClientRepositoryPort {
    Page<Client> findAll(Pageable pageable);
    List<Client> findAll();
    List<Client> findAllActive();
    Optional<Client> findById(Long id);
    Optional<Client> findByEmail(String email);
    Optional<Client> findByDocument(String document);
    Optional<Client> findByUserId(Long userId);
    Client save(Client client);
    void softDeleteById(Long id);
    void softDeleteByUserId(Long userId);
    boolean existsByEmail(String email);
    boolean existsByEmailAndIdNot(String email, Long id);
    boolean existsByDocument(String document);
    boolean existsByDocumentAndIdNot(String document, Long id);
}
