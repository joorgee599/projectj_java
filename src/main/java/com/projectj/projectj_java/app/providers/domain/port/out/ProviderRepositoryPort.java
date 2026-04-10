package com.projectj.projectj_java.app.providers.domain.port.out;

import com.projectj.projectj_java.app.providers.domain.model.Provider;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface ProviderRepositoryPort {
    Page<Provider> findAll(Pageable pageable);
    List<Provider> findAllActive();
    Optional<Provider> findById(Long id);
    List<Provider> findAllById(List<Long> ids);
    Provider save(Provider provider);
    void deleteById(Long id);
    boolean existsByEmail(String email);
    boolean existsByEmailAndIdNot(String email, Long id);
}
