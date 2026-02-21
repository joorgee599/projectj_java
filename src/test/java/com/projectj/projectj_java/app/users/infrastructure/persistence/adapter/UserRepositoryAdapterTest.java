package com.projectj.projectj_java.app.users.infrastructure.persistence.adapter.inbound;

import com.projectj.projectj_java.app.users.domain.model.User;
import com.projectj.projectj_java.app.users.infrastructure.persistence.entity.UserEntity;
import com.projectj.projectj_java.app.users.infrastructure.persistence.mapper.UserPersistenceMapper;
import com.projectj.projectj_java.app.users.infrastructure.persistence.repository.SpringDataUserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserRepositoryAdapterTest {

    @Mock
    private SpringDataUserRepository springDataUserRepository;

    @Mock
    private UserPersistenceMapper userPersistenceMapper;

    @InjectMocks
    private UserRepositoryAdapter userRepositoryAdapter;

    @Test
    @DisplayName("Should find all users and map them to domain models")
    void findAll_Successful() {
        // Arrange
        UserEntity entity = UserEntity.builder().id(1L).build();
        User domain = User.builder().id(1L).build();

        when(springDataUserRepository.findAll()).thenReturn(Arrays.asList(entity));
        when(userPersistenceMapper.toDomainList(anyList())).thenReturn(Arrays.asList(domain));

        // Act
        List<User> result = userRepositoryAdapter.findAll();

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(springDataUserRepository, times(1)).findAll();
        verify(userPersistenceMapper, times(1)).toDomainList(anyList());
    }
}
