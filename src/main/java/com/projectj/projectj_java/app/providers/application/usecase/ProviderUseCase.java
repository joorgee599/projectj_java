package com.projectj.projectj_java.app.providers.application.usecase;

import com.projectj.projectj_java.app.providers.domain.model.Provider;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

/**
 * Provider use case interface defining all CRUD operations.
 * Follows the same pattern as CategoryUseCase and BrandUseCase.
 */
public interface ProviderUseCase {
    
    Provider create(Provider provider);
    
    Provider update(Long id, Provider provider);
    
    void delete(Long id);
    
    Provider getById(Long id);
    
    Page<Provider> getAll(Pageable pageable);

    List<Provider> getAllActive();
    
    List<Provider> getAllByIds(List<Long> ids);
    
    /**
     * Updates only the status of a provider.
     * @param id the provider id
     * @param status the new status value
     * @return updated provider
     */
    Provider updateStatus(Long id, Integer status);
}
