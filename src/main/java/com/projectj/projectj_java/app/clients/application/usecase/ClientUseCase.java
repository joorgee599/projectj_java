package com.projectj.projectj_java.app.clients.application.usecase;

import com.projectj.projectj_java.app.clients.domain.model.Client;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface ClientUseCase {
    Page<Client> getAll(Pageable pageable);
    List<Client> getAllActive();
    Client getById(Long id);
    Client getByEmail(String email);
    Client create(Client client, String temporaryPassword);
    Client update(Long id, Client client);
    void delete(Long id);
    Client updateStatus(Long id, Integer status);
}
