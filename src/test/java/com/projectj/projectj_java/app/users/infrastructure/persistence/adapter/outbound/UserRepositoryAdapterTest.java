package com.projectj.projectj_java.app.users.infrastructure.persistence.adapter.outbound;

import com.projectj.projectj_java.app.users.domain.model.Role;
import com.projectj.projectj_java.app.users.domain.model.User;
import com.projectj.projectj_java.app.users.domain.port.out.RoleRepositoryPort;
import com.projectj.projectj_java.app.users.infrastructure.persistence.adapter.outbound.UserRepositoryAdapter;
import com.projectj.projectj_java.app.users.infrastructure.persistence.entity.UserEntity;
import com.projectj.projectj_java.app.users.infrastructure.persistence.mapper.UserPersistenceMapper;
import com.projectj.projectj_java.app.users.infrastructure.persistence.repository.SpringDataUserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserRepositoryAdapterTest {

    @Mock
    private SpringDataUserRepository repository;

    @Mock
    private UserPersistenceMapper mapper;

    @Mock
    private RoleRepositoryPort roleRepositoryPort;

    @InjectMocks
    private UserRepositoryAdapter adapter;

    private UserEntity userEntity;
    private User userDomain;

    @BeforeEach
    void setUp() {
        userEntity = UserEntity.builder()
                .id(1L)
                .email("test@example.com")
                .name("Test User")
                .build();

        userDomain = User.builder()
                .id(1L)
                .email("test@example.com")
                .name("Test User")
                .build();
    }

    @Test
    void findByEmail_ShouldReturnUser_WhenFound() {
        when(repository.findByEmailAndDeletedAtIsNull("test@example.com")).thenReturn(Optional.of(userEntity));
        when(mapper.toDomain(userEntity)).thenReturn(userDomain);

        Optional<User> result = adapter.findByEmail("test@example.com");

        assertTrue(result.isPresent());
        assertEquals("test@example.com", result.get().getEmail());
    }

    @Test
    void save_ShouldReturnSavedUser() {
        when(mapper.toEntity(userDomain)).thenReturn(userEntity);
        when(repository.save(userEntity)).thenReturn(userEntity);
        when(mapper.toDomain(userEntity)).thenReturn(userDomain);

        User result = adapter.save(userDomain);

        assertNotNull(result);
        assertEquals("test@example.com", result.getEmail());
    }

    @Test
    void findById_ShouldReturnUser_WhenFound() {
        when(repository.findById(1L)).thenReturn(Optional.of(userEntity));
        when(mapper.toDomain(userEntity)).thenReturn(userDomain);

        Optional<User> result = adapter.findById(1L);

        assertTrue(result.isPresent());
        assertEquals(1L, result.get().getId());
    }

    @Test
    void findAll_ShouldReturnList() {
        when(repository.findAllNotDeleted()).thenReturn(List.of(userEntity));
        when(mapper.toDomainList(anyList())).thenReturn(List.of(userDomain));

        List<User> result = adapter.findAll();

        assertFalse(result.isEmpty());
        assertEquals(1, result.size());
    }

    @Test
    void softDeleteById_ShouldCallRepository() {
        doNothing().when(repository).softDeleteById(1L);
        adapter.softDeleteById(1L);
        verify(repository, times(1)).softDeleteById(1L);
    }

    @Test
    void createNewUserWithRole_ShouldReturnUserId() {
        Role role = Role.builder().id(1L).name("CLIENT").build();
        User userDomainBuilt = User.builder()
                .name("Alice")
                .email("alice@example.com")
                .password("hashed")
                .status(1)
                .build();
        UserEntity savedEntity = UserEntity.builder().id(5L).build();

        when(roleRepositoryPort.findByName("CLIENT")).thenReturn(Optional.of(role));
        when(mapper.toEntity(any(User.class))).thenReturn(savedEntity);
        when(repository.save(savedEntity)).thenReturn(savedEntity);

        Long result = adapter.createNewUserWithRole("Alice", "alice@example.com", "hashed", "CLIENT");

        assertEquals(5L, result);
        verify(roleRepositoryPort).findByName("CLIENT");
        verify(mapper).toEntity(any(User.class));
        verify(repository).save(savedEntity);
    }
}