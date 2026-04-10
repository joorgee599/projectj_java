package com.projectj.projectj_java.app.sales.infrastructure.persistence.adapter.outbound;

import com.projectj.projectj_java.app.sales.domain.model.SaleDetail;
import com.projectj.projectj_java.app.sales.domain.port.out.SaleDetailRepositoryPort;
import com.projectj.projectj_java.app.sales.infrastructure.persistence.mapper.SalePersistenceMapper;
import com.projectj.projectj_java.app.sales.infrastructure.persistence.repository.SpringDataSaleDetailRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class SaleDetailRepositoryAdapter implements SaleDetailRepositoryPort {

    private final SpringDataSaleDetailRepository repository;
    private final SalePersistenceMapper mapper;

    @Override
    public List<SaleDetail> findBySaleId(Long saleId) {
        return mapper.toDomainDetailList(repository.findBySaleId(saleId));
    }

    @Override
    public Optional<SaleDetail> findById(Long id) {
        return repository.findById(id).map(mapper::toDomain);
    }

    @Override
    public SaleDetail save(SaleDetail detail) {
        return mapper.toDomain(repository.save(mapper.toEntity(detail)));
    }

    @Override
    public void saveAll(List<SaleDetail> details) {
        repository.saveAll(details.stream().map(mapper::toEntity).toList());
    }

    @Override
    public void deleteById(Long id) {
        repository.deleteById(id);
    }

    @Override
    public void deleteBySaleId(Long saleId) {
        repository.deleteBySaleId(saleId);
    }
}
