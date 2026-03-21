package com.projectj.projectj_java.app.auth.infrastructure.security;

import com.projectj.projectj_java.app.users.domain.model.Permission;
import com.projectj.projectj_java.app.users.domain.model.Role;
import com.projectj.projectj_java.app.users.domain.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.GrantedAuthority;

import java.util.Collection;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class SecurityUserTest {

    private User user;
    private SecurityUser securityUser;

    @BeforeEach
    void setUp() {
        Permission readPermission = Permission.builder().name("READ_PRODUCT").build();
        Role adminRole = Role.builder()
                .name("ADMIN")
                .permissions(Set.of(readPermission))
                .build();

        user = User.builder()
                .id(1L)
                .name("Admin User")
                .email("admin@test.com")
                .password("encoded_pass")
                .roles(Set.of(adminRole))
                .directPermissions(Set.of(Permission.builder().name("DIRECT_P").build()))
                .build();

        securityUser = new SecurityUser(user);
    }

    @Test
    void getAuthorities_ShouldReturnAllRolesAndPermissions() {
        Collection<? extends GrantedAuthority> authorities = securityUser.getAuthorities();

        assertTrue(authorities.stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN")));
        assertTrue(authorities.stream().anyMatch(a -> a.getAuthority().equals("READ_PRODUCT")));
        assertTrue(authorities.stream().anyMatch(a -> a.getAuthority().equals("DIRECT_P")));
        assertEquals(3, authorities.size());
    }

    @Test
    void getAuthorities_ShouldHandleNullRolesAndPermissions() {
        User minimalUser = User.builder()
                .email("test@test.com")
                .build();
        SecurityUser minimalSecurityUser = new SecurityUser(minimalUser);

        Collection<? extends GrantedAuthority> authorities = minimalSecurityUser.getAuthorities();

        assertTrue(authorities.isEmpty());
    }

    @Test
    void getPassword_ShouldReturnEncodedPassword() {
        assertEquals("encoded_pass", securityUser.getPassword());
    }

    @Test
    void getUsername_ShouldReturnEmail() {
        assertEquals("admin@test.com", securityUser.getUsername());
    }

    @Test
    void isMethods_ShouldReturnTrue() {
        assertTrue(securityUser.isAccountNonExpired());
        assertTrue(securityUser.isAccountNonLocked());
        assertTrue(securityUser.isCredentialsNonExpired());
        assertTrue(securityUser.isEnabled());
    }
}
