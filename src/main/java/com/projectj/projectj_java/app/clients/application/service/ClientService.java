package com.projectj.projectj_java.app.clients.application.service;

import com.projectj.projectj_java.app.clients.application.usecase.ClientUseCase;
import com.projectj.projectj_java.app.clients.domain.exception.ClientException;
import com.projectj.projectj_java.app.clients.domain.exception.ClientExceptionMessages;
import com.projectj.projectj_java.app.clients.domain.model.Client;
import com.projectj.projectj_java.app.clients.domain.port.out.ClientRepositoryPort;
import com.projectj.projectj_java.app.clients.domain.port.out.ClientUserPort;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service("clientService")
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ClientService implements ClientUseCase {

    private final ClientRepositoryPort clientRepositoryPort;
    private final ClientUserPort clientUserPort;

    @Override
    public Page<Client> getAll(Pageable pageable) {
        return clientRepositoryPort.findAll(pageable);
    }

    @Override
    public List<Client> getAllActive() {
        return clientRepositoryPort.findAllActive();
    }

    @Override
    public Client getById(Long id) {
        return clientRepositoryPort.findById(id)
                .orElseThrow(() -> new ClientException(
                        HttpStatus.NOT_FOUND,
                        ClientExceptionMessages.CLIENT_NOT_FOUND.getMessage()));
    }

    @Override
    public Client getByEmail(String email) {
        return clientRepositoryPort.findByEmail(email)
                .orElseThrow(() -> new ClientException(
                        HttpStatus.NOT_FOUND,
                        "Client not found for email: " + email));
    }

    @Override
    @Transactional
    public Client create(Client client, String temporaryPassword) {
        if (clientRepositoryPort.existsByEmail(client.getEmail())) {
            throw new ClientException(
                    HttpStatus.BAD_REQUEST,
                    ClientExceptionMessages.EMAIL_ALREADY_EXISTS.getMessage());
        }

        if (clientUserPort.existsByEmail(client.getEmail())) {
            throw new ClientException(
                    HttpStatus.BAD_REQUEST,
                    "Email already exists in users system");
        }

        if (client.getDocument() != null && !client.getDocument().isEmpty()
                && clientRepositoryPort.existsByDocument(client.getDocument())) {
            throw new ClientException(
                    HttpStatus.BAD_REQUEST,
                    ClientExceptionMessages.DOCUMENT_ALREADY_EXISTS.getMessage());
        }

        try {
            Long userId = clientUserPort.createClientUser(
                    client.getName(),
                    client.getEmail(),
                    temporaryPassword);

            client.setUserId(userId);
            client.setStatus(1);

            return clientRepositoryPort.save(client);
        } catch (Exception e) {
            throw new ClientException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    ClientExceptionMessages.USER_CREATION_FAILED.getMessage() + ": " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public Client update(Long id, Client client) {
        Client existingClient = clientRepositoryPort.findById(id)
                .orElseThrow(() -> new ClientException(
                        HttpStatus.NOT_FOUND,
                        ClientExceptionMessages.CLIENT_NOT_FOUND.getMessage()));

        String currentEmail = existingClient.getEmail();

        if (client.getEmail() != null && !client.getEmail().equals(currentEmail)
                && clientRepositoryPort.existsByEmailAndIdNot(client.getEmail(), id)) {
            throw new ClientException(
                    HttpStatus.BAD_REQUEST,
                    ClientExceptionMessages.EMAIL_ALREADY_EXISTS.getMessage());
        }

        if (client.getDocument() != null
                && !client.getDocument().isEmpty()
                && !client.getDocument().equals(existingClient.getDocument())
                && clientRepositoryPort.existsByDocumentAndIdNot(client.getDocument(), id)) {
            throw new ClientException(
                    HttpStatus.BAD_REQUEST,
                    ClientExceptionMessages.DOCUMENT_ALREADY_EXISTS.getMessage());
        }

        if (client.getName() != null) existingClient.setName(client.getName());
        if (client.getEmail() != null) existingClient.setEmail(client.getEmail());
        if (client.getDocument() != null) existingClient.setDocument(client.getDocument());
        if (client.getPhone() != null) existingClient.setPhone(client.getPhone());
        if (client.getAddress() != null) existingClient.setAddress(client.getAddress());
        if (client.getStatus() != null) existingClient.setStatus(client.getStatus());

        if (existingClient.getUserId() != null
                && (client.getName() != null || (client.getEmail() != null && !client.getEmail().equals(currentEmail)))) {
            clientUserPort.updateClientUser(
                    existingClient.getUserId(),
                    existingClient.getName(),
                    existingClient.getEmail());
        }

        existingClient.setId(id);
        return clientRepositoryPort.save(existingClient);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Client client = clientRepositoryPort.findById(id)
                .orElseThrow(() -> new ClientException(
                        HttpStatus.NOT_FOUND,
                        ClientExceptionMessages.CLIENT_NOT_FOUND.getMessage()));

        clientRepositoryPort.softDeleteById(id);

        if (client.getUserId() != null) {
            clientUserPort.softDeleteClientUser(client.getUserId());
        }
    }

    @Override
    @Transactional
    public Client updateStatus(Long id, Integer status) {
        Client client = clientRepositoryPort.findById(id)
                .orElseThrow(() -> new ClientException(
                        HttpStatus.NOT_FOUND,
                        ClientExceptionMessages.CLIENT_NOT_FOUND.getMessage()));

        client.setStatus(status);

        if (client.getUserId() != null) {
            clientUserPort.updateClientUserStatus(client.getUserId(), status);
        }

        return clientRepositoryPort.save(client);
    }
}
