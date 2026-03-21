package com.projectj.projectj_java.app.clients.infrastructure.persistence.mapper;

import com.projectj.projectj_java.app.clients.domain.model.Client;
import com.projectj.projectj_java.app.clients.infrastructure.persistence.entity.ClientEntity;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ClientPersistenceMapper {
    Client toDomain(ClientEntity entity);
    ClientEntity toEntity(Client domain);
    List<Client> toDomainList(List<ClientEntity> entities);
}
