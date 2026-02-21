package com.projectj.projectj_java.app.users.infrastructure.persistence.mapper;

import com.projectj.projectj_java.app.users.domain.model.User;
import com.projectj.projectj_java.app.users.infrastructure.persistence.entity.UserEntity;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class UserPersistenceMapperTest {

    private final UserPersistenceMapper mapper = Mappers.getMapper(UserPersistenceMapper.class);

    @Test
    @DisplayName("Should map UserEntity to User domain model")
    void toDomain_Successful() {
        // Arrange
        UserEntity entity = UserEntity.builder()
                .id(1L)
                .name("Test User")
                .email("test@example.com")
                .build();

        // Act
        User domain = mapper.toDomain(entity);

        // Assert
        assertNotNull(domain);
        assertEquals(entity.getId(), domain.getId());
        assertEquals(entity.getName(), domain.getName());
        assertEquals(entity.getEmail(), domain.getEmail());
    }

    @Test
    @DisplayName("Should map User domain model to UserEntity")
    void toEntity_Successful() {
        // Arrange
        User domain = User.builder()
                .id(1L)
                .name("Test User")
                .email("test@example.com")
                .build();

        // Act
        UserEntity entity = mapper.toEntity(domain);

        // Assert
        assertNotNull(entity);
        assertEquals(domain.getId(), entity.getId());
        assertEquals(domain.getName(), entity.getName());
        assertEquals(domain.getEmail(), entity.getEmail());
    }

    @Test
    @DisplayName("Should map list of entities to list of domain models")
    void toDomainList_Successful() {
        // Arrange
        UserEntity e1 = UserEntity.builder().id(1L).build();
        UserEntity e2 = UserEntity.builder().id(2L).build();
        List<UserEntity> entities = Arrays.asList(e1, e2);

        // Act
        List<User> domains = mapper.toDomainList(entities);

        // Assert
        assertNotNull(domains);
        assertEquals(2, domains.size());
        assertEquals(1L, domains.get(0).getId());
        assertEquals(2L, domains.get(1).getId());
    }
}
