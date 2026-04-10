package com.projectj.projectj_java.app.clients.infrastructure.persistence.adapter.outbound;

import com.projectj.projectj_java.app.clients.domain.model.Client;
import com.projectj.projectj_java.app.clients.domain.port.out.ClientRepositoryPort;
import com.projectj.projectj_java.app.clients.infrastructure.persistence.entity.ClientEntity;
import com.projectj.projectj_java.app.clients.infrastructure.persistence.mapper.ClientPersistenceMapper;
import com.projectj.projectj_java.app.clients.infrastructure.persistence.repository.SpringDataClientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class ClientRepositoryAdapter implements ClientRepositoryPort {

    private final SpringDataClientRepository repository;
    private final ClientPersistenceMapper mapper;

    @Override
    public Page<Client> findAll(Pageable pageable) {
        return repository.findAllNotDeleted(pageable).map(mapper::toDomain);
    }

    @Override
    public List<Client> findAll() {
        return mapper.toDomainList(repository.findAllNotDeleted());
    }

    @Override
    public List<Client> findAllActive() {
        return mapper.toDomainList(repository.findAllActive());
    }

    @Override
    public Optional<Client> findById(Long id) {
        return repository.findById(id)
                .filter(entity -> entity.getDeletedAt() == null)
                .map(mapper::toDomain);
    }

    @Override
    public Optional<Client> findByEmail(String email) {
        return repository.findByEmailAndDeletedAtIsNull(email).map(mapper::toDomain);
    }

    @Override
    public Optional<Client> findByDocument(String document) {
        return repository.findByDocumentAndDeletedAtIsNull(document).map(mapper::toDomain);
    }

    @Override
    public Client save(Client client) {
        ClientEntity entity = mapper.toEntity(client);
        ClientEntity saved = repository.save(entity);
        return mapper.toDomain(saved);
    }

    @Override
    public void softDeleteById(Long id) {
        repository.softDeleteById(id);
    }

    @Override
    public boolean existsByEmail(String email) {
        return repository.existsByEmailAndDeletedAtIsNull(email);
    }

    @Override
    public boolean existsByEmailAndIdNot(String email, Long id) {
        return repository.existsByEmailAndIdNotAndDeletedAtIsNull(email, id);
    }

    @Override
    public boolean existsByDocument(String document) {
        return repository.existsByDocumentAndDeletedAtIsNull(document);
    }

    @Override
    public boolean existsByDocumentAndIdNot(String document, Long id) {
        return repository.existsByDocumentAndIdNotAndDeletedAtIsNull(document, id);
    }

    @Override
    public Optional<Client> findByUserId(Long userId) {
        return repository.findByUserIdAndDeletedAtIsNull(userId).map(mapper::toDomain);
    }

    @Override
    public void softDeleteByUserId(Long userId) {
        repository.softDeleteByUserId(userId);
    }
}
