package com.projectj.projectj_java.app.clients.application.service;

import com.projectj.projectj_java.app.clients.application.usecase.ClientUseCase;
import com.projectj.projectj_java.app.clients.domain.exception.ClientException;
import com.projectj.projectj_java.app.clients.domain.exception.ClientExceptionMessages;
import com.projectj.projectj_java.app.clients.domain.model.Client;
import com.projectj.projectj_java.app.clients.domain.port.out.ClientRepositoryPort;
import com.projectj.projectj_java.app.users.domain.model.Role;
import com.projectj.projectj_java.app.users.domain.model.User;
import com.projectj.projectj_java.app.users.domain.port.out.RoleRepositoryPort;
import com.projectj.projectj_java.app.users.domain.port.out.UserRepositoryPort;
import com.projectj.projectj_java.app.users.domain.port.out.PasswordHasherPort;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service("clientService")
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ClientService implements ClientUseCase {

    private final ClientRepositoryPort clientRepositoryPort;
    private final UserRepositoryPort userRepositoryPort;
    private final RoleRepositoryPort roleRepositoryPort;
    private final PasswordHasherPort passwordHasherPort;

    @Override
    public List<Client> getAll() {
        try {
            return clientRepositoryPort.findAll();
        } catch (Exception e) {
            throw new ClientException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    ClientExceptionMessages.UNEXPECTED_ERROR.getMessage());
        }
    }

    @Override
    public Client getById(Long id) {
        return clientRepositoryPort.findById(id)
                .orElseThrow(() -> new ClientException(
                        HttpStatus.NOT_FOUND,
                        ClientExceptionMessages.CLIENT_NOT_FOUND.getMessage()));
    }

    @Override
    @Transactional
    public Client create(Client client, String temporaryPassword) {
        // 1. Validate email doesn't exist in clients table
        if (clientRepositoryPort.existsByEmail(client.getEmail())) {
            throw new ClientException(
                    HttpStatus.BAD_REQUEST,
                    ClientExceptionMessages.EMAIL_ALREADY_EXISTS.getMessage());
        }

        // 2. Validate email doesn't exist in users table
        if (userRepositoryPort.existsByEmail(client.getEmail())) {
            throw new ClientException(
                    HttpStatus.BAD_REQUEST,
                    "Email already exists in users system");
        }

        // 3. Validate document is unique if provided
        if (client.getDocument() != null && !client.getDocument().isEmpty()) {
            if (clientRepositoryPort.existsByDocument(client.getDocument())) {
                throw new ClientException(
                        HttpStatus.BAD_REQUEST,
                        ClientExceptionMessages.DOCUMENT_ALREADY_EXISTS.getMessage());
            }
        }

        // 4. Find CLIENT role
        Role clientRole = roleRepositoryPort.findByName("CLIENT")
                .orElseThrow(() -> new ClientException(
                        HttpStatus.INTERNAL_SERVER_ERROR,
                        ClientExceptionMessages.CLIENT_ROLE_NOT_FOUND.getMessage()));

        // 5. Create User for Client
        try {
            User user = User.builder()
                    .name(client.getName())
                    .email(client.getEmail())
                    .password(passwordHasherPort.hash(temporaryPassword))
                    .status(1) // Active
                    .build();

            // Assign CLIENT role
            Set<Role> roles = new HashSet<>();
            roles.add(clientRole);
            user.setRoles(roles);

            User createdUser = userRepositoryPort.save(user);

            // 6. Create Client with user_id
            client.setUserId(createdUser.getId());
            client.setStatus(1); // Active by default
            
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
        // Validate client exists
        Client existingClient = clientRepositoryPort.findById(id)
                .orElseThrow(() -> new ClientException(
                        HttpStatus.NOT_FOUND,
                        ClientExceptionMessages.CLIENT_NOT_FOUND.getMessage()));

        // Validate email uniqueness in clients table (excluding current)
        if (client.getEmail() != null && 
            !client.getEmail().equals(existingClient.getEmail())) {
            if (clientRepositoryPort.existsByEmailAndIdNot(client.getEmail(), id)) {
                throw new ClientException(
                        HttpStatus.BAD_REQUEST,
                        ClientExceptionMessages.EMAIL_ALREADY_EXISTS.getMessage());
            }
        }

        // Validate document uniqueness if provided (excluding current)
        if (client.getDocument() != null && 
            !client.getDocument().isEmpty() &&
            !client.getDocument().equals(existingClient.getDocument())) {
            if (clientRepositoryPort.existsByDocumentAndIdNot(client.getDocument(), id)) {
                throw new ClientException(
                        HttpStatus.BAD_REQUEST,
                        ClientExceptionMessages.DOCUMENT_ALREADY_EXISTS.getMessage());
            }
        }

        // Update client fields
        if (client.getName() != null) existingClient.setName(client.getName());
        if (client.getEmail() != null) existingClient.setEmail(client.getEmail());
        if (client.getDocument() != null) existingClient.setDocument(client.getDocument());
        if (client.getPhone() != null) existingClient.setPhone(client.getPhone());
        if (client.getAddress() != null) existingClient.setAddress(client.getAddress());
        if (client.getStatus() != null) existingClient.setStatus(client.getStatus());

        // Update associated user if exists and email changed
        if (existingClient.getUserId() != null && 
            client.getEmail() != null && 
            !client.getEmail().equals(existingClient.getEmail())) {
            userRepositoryPort.findById(existingClient.getUserId()).ifPresent(user -> {
                user.setEmail(client.getEmail());
                if (client.getName() != null) {
                    user.setName(client.getName());
                }
                userRepositoryPort.save(user);
            });
        }

        existingClient.setId(id);
        return clientRepositoryPort.save(existingClient);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (!clientRepositoryPort.findById(id).isPresent()) {
            throw new ClientException(
                    HttpStatus.NOT_FOUND,
                    ClientExceptionMessages.CLIENT_NOT_FOUND.getMessage());
        }
        clientRepositoryPort.deleteById(id);
        // Note: User is not deleted, only client record
    }

    @Override
    @Transactional
    public Client updateStatus(Long id, Integer status) {
        Client client = clientRepositoryPort.findById(id)
                .orElseThrow(() -> new ClientException(
                        HttpStatus.NOT_FOUND,
                        ClientExceptionMessages.CLIENT_NOT_FOUND.getMessage()));
        
        client.setStatus(status);
        return clientRepositoryPort.save(client);
    }
}
