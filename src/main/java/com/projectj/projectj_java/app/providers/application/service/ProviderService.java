package com.projectj.projectj_java.app.providers.application.service;

import com.projectj.projectj_java.app.providers.application.usecase.ProviderUseCase;
import com.projectj.projectj_java.app.providers.domain.exception.ProviderException;
import com.projectj.projectj_java.app.providers.domain.exception.ProviderExceptionMessages;
import com.projectj.projectj_java.app.providers.domain.model.Provider;
import com.projectj.projectj_java.app.providers.domain.port.out.ProviderRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProviderService implements ProviderUseCase {

    private final ProviderRepositoryPort repositoryPort;

    @Override
    @Transactional
    public Provider create(Provider provider) {
        // Validate unique email
        if (repositoryPort.existsByEmail(provider.getEmail())) {
            throw new ProviderException(
                    HttpStatus.BAD_REQUEST,
                    ProviderExceptionMessages.PROVIDER_EMAIL_ALREADY_EXISTS.getMessage());
        }
        
        // Set default values
        if (provider.getStatus() == null) {
            provider.setStatus(1);
        }
        
        return repositoryPort.save(provider);
    }

    @Override
    @Transactional
    public Provider update(Long id, Provider provider) {
        // Verify provider exists
        Provider existingProvider = repositoryPort.findById(id)
                .orElseThrow(() -> new ProviderException(
                        HttpStatus.NOT_FOUND,
                        ProviderExceptionMessages.PROVIDER_NOT_FOUND.getMessage()));
        
        // Validate unique email if changed
        if (provider.getEmail() != null && !provider.getEmail().equals(existingProvider.getEmail())) {
            if (repositoryPort.existsByEmailAndIdNot(provider.getEmail(), id)) {
                throw new ProviderException(
                        HttpStatus.BAD_REQUEST,
                        ProviderExceptionMessages.PROVIDER_EMAIL_ALREADY_EXISTS.getMessage());
            }
        }
        
        // Update only provided fields
        if (provider.getName() != null) existingProvider.setName(provider.getName());
        if (provider.getContactName() != null) existingProvider.setContactName(provider.getContactName());
        if (provider.getEmail() != null) existingProvider.setEmail(provider.getEmail());
        if (provider.getPhone() != null) existingProvider.setPhone(provider.getPhone());
        if (provider.getAddress() != null) existingProvider.setAddress(provider.getAddress());
        if (provider.getDescription() != null) existingProvider.setDescription(provider.getDescription());
        if (provider.getStatus() != null) existingProvider.setStatus(provider.getStatus());
        
        existingProvider.setId(id);
        return repositoryPort.save(existingProvider);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (!repositoryPort.findById(id).isPresent()) {
            throw new ProviderException(
                    HttpStatus.NOT_FOUND,
                    ProviderExceptionMessages.PROVIDER_NOT_FOUND.getMessage());
        }
        repositoryPort.deleteById(id);
    }

    @Override
    public Provider getById(Long id) {
        return repositoryPort.findById(id)
                .orElseThrow(() -> new ProviderException(
                        HttpStatus.NOT_FOUND,
                        ProviderExceptionMessages.PROVIDER_NOT_FOUND.getMessage()));
    }

    @Override
    public List<Provider> getAll() {
        try {
            return repositoryPort.findAll();
        } catch (Exception e) {
            throw new ProviderException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    ProviderExceptionMessages.UNEXPECTED_ERROR.getMessage());
        }
    }

    @Override
    public List<Provider> getAllByIds(List<Long> ids) {
        try {
            return repositoryPort.findAllById(ids);
        } catch (Exception e) {
            throw new ProviderException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    ProviderExceptionMessages.UNEXPECTED_ERROR.getMessage());
        }
    }

    @Override
    @Transactional
    public Provider updateStatus(Long id, Integer status) {
        Provider existingProvider = repositoryPort.findById(id)
                .orElseThrow(() -> new ProviderException(
                        HttpStatus.NOT_FOUND,
                        ProviderExceptionMessages.PROVIDER_NOT_FOUND.getMessage()));
        
        existingProvider.setStatus(status);
        return repositoryPort.save(existingProvider);
    }
}
