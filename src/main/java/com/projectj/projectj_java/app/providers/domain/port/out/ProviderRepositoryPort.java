package com.projectj.projectj_java.app.providers.domain.port.out;

import com.projectj.projectj_java.app.providers.domain.model.Provider;

import java.util.List;
import java.util.Optional;

public interface ProviderRepositoryPort {
    List<Provider> findAll();
    Optional<Provider> findById(Long id);
    List<Provider> findAllById(List<Long> ids);
    Provider save(Provider provider);
    void deleteById(Long id);
    boolean existsByEmail(String email);
    boolean existsByEmailAndIdNot(String email, Long id);
}
