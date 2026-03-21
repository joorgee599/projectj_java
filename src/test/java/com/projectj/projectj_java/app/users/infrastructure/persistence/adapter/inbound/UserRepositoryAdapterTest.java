package com.projectj.projectj_java.app.users.infrastructure.persistence.adapter.inbound;

import com.projectj.projectj_java.app.users.domain.model.User;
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
        when(repository.findByEmail("test@example.com")).thenReturn(Optional.of(userEntity));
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
        when(repository.findAll()).thenReturn(List.of(userEntity));
        when(mapper.toDomainList(anyList())).thenReturn(List.of(userDomain));

        List<User> result = adapter.findAll();

        assertFalse(result.isEmpty());
        assertEquals(1, result.size());
    }

    @Test
    void deleteById_ShouldCallRepository() {
        doNothing().when(repository).deleteById(1L);
        adapter.deleteById(1L);
        verify(repository, times(1)).deleteById(1L);
    }
}
