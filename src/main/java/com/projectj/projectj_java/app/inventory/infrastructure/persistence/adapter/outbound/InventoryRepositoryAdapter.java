package com.projectj.projectj_java.app.inventory.infrastructure.persistence.adapter.outbound;

import com.projectj.projectj_java.app.inventory.domain.model.Inventory;
import com.projectj.projectj_java.app.inventory.domain.port.out.InventoryRepositoryPort;
import com.projectj.projectj_java.app.inventory.infrastructure.persistence.mapper.InventoryPersistenceMapper;
import com.projectj.projectj_java.app.inventory.infrastructure.persistence.repository.SpringDataInventoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class InventoryRepositoryAdapter implements InventoryRepositoryPort {

    private final SpringDataInventoryRepository repository;
    private final InventoryPersistenceMapper mapper;

    @Override
    public Page<Inventory> findAll(Pageable pageable) {
        return repository.findAll(pageable).map(mapper::toDomain);
    }

    @Override
    public List<Inventory> findAll() {
        return mapper.toDomainList(repository.findAll());
    }

    @Override
    public Optional<Inventory> findById(Long id) {
        return repository.findById(id).map(mapper::toDomain);
    }

    @Override
    public Inventory save(Inventory inventory) {
        return mapper.toDomain(repository.save(mapper.toEntity(inventory)));
    }

    @Override
    public void deleteById(Long id) {
        repository.deleteById(id);
    }

    @Override
    public boolean existsByDocument(String document) {
        return repository.existsByDocument(document);
    }

    @Override
    public boolean existsByDocumentAndIdNot(String document, Long id) {
        return repository.existsByDocumentAndIdNot(document, id);
    }
}
