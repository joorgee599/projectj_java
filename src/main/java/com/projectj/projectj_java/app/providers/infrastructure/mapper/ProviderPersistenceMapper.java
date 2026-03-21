package com.projectj.projectj_java.app.providers.infrastructure.mapper;

import com.projectj.projectj_java.app.providers.domain.model.Provider;
import com.projectj.projectj_java.app.providers.infrastructure.entity.ProviderEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ProviderPersistenceMapper {
    
    Provider toDomain(ProviderEntity entity);
    
    ProviderEntity toEntity(Provider provider);
    
    List<Provider> toDomainList(List<ProviderEntity> entities);
}
