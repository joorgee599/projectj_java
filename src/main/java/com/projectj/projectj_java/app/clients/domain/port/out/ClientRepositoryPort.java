package com.projectj.projectj_java.app.clients.domain.port.out;

import com.projectj.projectj_java.app.clients.domain.model.Client;

import java.util.List;
import java.util.Optional;

public interface ClientRepositoryPort {
    List<Client> findAll();
    Optional<Client> findById(Long id);
    Optional<Client> findByEmail(String email);
    Optional<Client> findByDocument(String document);
    Client save(Client client);
    void deleteById(Long id);
    boolean existsByEmail(String email);
    boolean existsByEmailAndIdNot(String email, Long id);
    boolean existsByDocument(String document);
    boolean existsByDocumentAndIdNot(String document, Long id);
}
