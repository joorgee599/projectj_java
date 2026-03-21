package com.projectj.projectj_java.app.users.infrastructure.persistence.mapper;

import com.projectj.projectj_java.app.users.domain.model.Permission;
import com.projectj.projectj_java.app.users.infrastructure.persistence.entity.PermissionEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface PermissionPersistenceMapper {
    Permission toDomain(PermissionEntity entity);

    PermissionEntity toEntity(Permission domain);
}
