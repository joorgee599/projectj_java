package com.projectj.projectj_java.app.users.infrastructure.persistence.mapper;

import com.projectj.projectj_java.app.users.domain.model.User;
import com.projectj.projectj_java.app.users.infrastructure.persistence.entity.UserEntity;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring", uses = { RolePersistenceMapper.class, PermissionPersistenceMapper.class })
public interface UserPersistenceMapper {
    User toDomain(UserEntity entity);

    UserEntity toEntity(User user);

    List<User> toDomainList(List<UserEntity> entities);

    List<UserEntity> toEntityList(List<User> users);
}
