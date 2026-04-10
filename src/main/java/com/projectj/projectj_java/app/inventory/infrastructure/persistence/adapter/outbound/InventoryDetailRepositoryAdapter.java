package com.projectj.projectj_java.app.inventory.infrastructure.persistence.adapter.outbound;

import com.projectj.projectj_java.app.inventory.domain.model.InventoryDetail;
import com.projectj.projectj_java.app.inventory.domain.port.out.InventoryDetailRepositoryPort;
import com.projectj.projectj_java.app.inventory.infrastructure.persistence.mapper.InventoryDetailPersistenceMapper;
import com.projectj.projectj_java.app.inventory.infrastructure.persistence.repository.SpringDataInventoryDetailRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class InventoryDetailRepositoryAdapter implements InventoryDetailRepositoryPort {

    private final SpringDataInventoryDetailRepository repository;
    private final InventoryDetailPersistenceMapper mapper;

    @Override
    public List<InventoryDetail> findByInventoryId(Long inventoryId) {
        return mapper.toDomainList(repository.findByInventoryId(inventoryId));
    }

    @Override
    public InventoryDetail save(InventoryDetail detail) {
        return mapper.toDomain(repository.save(mapper.toEntity(detail)));
    }

    @Override
    public void saveAll(List<InventoryDetail> details) {
        List<com.projectj.projectj_java.app.inventory.infrastructure.persistence.entity.InventoryDetailEntity> entities =
                details.stream().map(mapper::toEntity).collect(Collectors.toList());
        repository.saveAll(entities);
    }

    @Override
    @Transactional
    public void deleteByInventoryId(Long inventoryId) {
        repository.deleteByInventoryId(inventoryId);
    }
}
