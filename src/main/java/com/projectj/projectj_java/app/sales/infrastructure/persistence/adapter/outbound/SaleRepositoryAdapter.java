package com.projectj.projectj_java.app.sales.infrastructure.persistence.adapter.outbound;

import com.projectj.projectj_java.app.sales.domain.model.Sale;
import com.projectj.projectj_java.app.sales.domain.model.SaleStatus;
import com.projectj.projectj_java.app.sales.domain.port.out.SaleRepositoryPort;
import com.projectj.projectj_java.app.sales.infrastructure.persistence.mapper.SalePersistenceMapper;
import com.projectj.projectj_java.app.sales.infrastructure.persistence.repository.SpringDataSaleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class SaleRepositoryAdapter implements SaleRepositoryPort {

    private final SpringDataSaleRepository repository;
    private final SalePersistenceMapper mapper;

    @Override
    public Page<Sale> findAll(Pageable pageable) {
        return repository.findAll(pageable).map(mapper::toDomain);
    }

    @Override
    public List<Sale> findAll() {
        return mapper.toDomainList(repository.findAll());
    }

    @Override
    public Optional<Sale> findById(Long id) {
        return repository.findById(id).map(mapper::toDomain);
    }

    @Override
    public List<Sale> findByClientId(Long clientId) {
        return mapper.toDomainList(repository.findByClientId(clientId));
    }

    @Override
    public Optional<Sale> findFirstByClientIdAndStatus(Long clientId, SaleStatus status) {
        return repository.findFirstByClientIdAndStatus(clientId, status).map(mapper::toDomain);
    }

    @Override
    public Sale save(Sale sale) {
        return mapper.toDomain(repository.save(mapper.toEntity(sale)));
    }

    @Override
    public void deleteById(Long id) {
        repository.deleteById(id);
    }
}
