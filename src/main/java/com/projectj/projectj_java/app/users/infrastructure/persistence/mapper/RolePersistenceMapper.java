package com.projectj.projectj_java.app.users.infrastructure.persistence.mapper;

import com.projectj.projectj_java.app.users.domain.model.Role;
import com.projectj.projectj_java.app.users.infrastructure.persistence.entity.RoleEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring", uses = { PermissionPersistenceMapper.class })
public interface RolePersistenceMapper {
    Role toDomain(RoleEntity entity);

    RoleEntity toEntity(Role domain);
}
