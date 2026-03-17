package com.projectj.projectj_java.app.users.infrastructure.persistence.mapper;

import com.projectj.projectj_java.app.users.domain.model.User;
import com.projectj.projectj_java.app.users.infrastructure.persistence.entity.UserEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class UserPersistenceMapperTest {

    private UserPersistenceMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = Mappers.getMapper(UserPersistenceMapper.class);

        PermissionPersistenceMapper pMapper = Mappers.getMapper(PermissionPersistenceMapper.class);
        RolePersistenceMapper rMapper = Mappers.getMapper(RolePersistenceMapper.class);
        ReflectionTestUtils.setField(rMapper, "permissionPersistenceMapper", pMapper);

        ReflectionTestUtils.setField(mapper, "rolePersistenceMapper", rMapper);
        ReflectionTestUtils.setField(mapper, "permissionPersistenceMapper", pMapper);
    }

    @Test
    void toDomain_ShouldMapCorrectly() {
        UserEntity entity = UserEntity.builder()
                .id(1L)
                .email("test@example.com")
                .name("Test")
                .build();

        User domain = mapper.toDomain(entity);

        assertNotNull(domain);
        assertEquals(entity.getEmail(), domain.getEmail());
    }

    @Test
    void toEntity_ShouldMapCorrectly() {
        User domain = User.builder()
                .id(1L)
                .email("test@example.com")
                .build();

        UserEntity entity = mapper.toEntity(domain);

        assertNotNull(entity);
        assertEquals(domain.getEmail(), entity.getEmail());
    }

    @Test
    void toDomainList_ShouldMapCorrectly() {
        UserEntity entity = UserEntity.builder().id(1L).email("t1@e.com").build();
        List<User> result = mapper.toDomainList(List.of(entity));
        assertEquals(1, result.size());
        assertEquals("t1@e.com", result.get(0).getEmail());
    }

    @Test
    void toEntityList_ShouldMapCorrectly() {
        User domain = User.builder().id(1L).email("t1@e.com").build();
        List<UserEntity> result = mapper.toEntityList(List.of(domain));
        assertEquals(1, result.size());
        assertEquals("t1@e.com", result.get(0).getEmail());
    }
}
