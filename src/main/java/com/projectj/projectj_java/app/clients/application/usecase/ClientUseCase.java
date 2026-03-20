package com.projectj.projectj_java.app.clients.application.usecase;

import com.projectj.projectj_java.app.clients.domain.model.Client;

import java.util.List;

public interface ClientUseCase {
    List<Client> getAll();
    Client getById(Long id);
    Client create(Client client, String temporaryPassword);
    Client update(Long id, Client client);
    void delete(Long id);
    Client updateStatus(Long id, Integer status);
}
