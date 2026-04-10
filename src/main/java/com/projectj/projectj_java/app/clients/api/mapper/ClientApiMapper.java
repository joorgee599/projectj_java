package com.projectj.projectj_java.app.clients.api.mapper;

import com.projectj.projectj_java.app.clients.api.dto.request.ClientRequest;
import com.projectj.projectj_java.app.clients.api.dto.request.UpdateClientRequest;
import com.projectj.projectj_java.app.clients.api.dto.response.ClientResponse;
import com.projectj.projectj_java.app.clients.domain.model.Client;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ClientApiMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "userId", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    Client toDomain(ClientRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "userId", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    Client toDomain(UpdateClientRequest request);

    ClientResponse toResponse(Client client);

    List<ClientResponse> toResponseList(List<Client> clients);
}
