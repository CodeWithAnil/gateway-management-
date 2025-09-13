package com.nt.lms.api_gateway_lms.service;

import com.nt.lms.api_gateway_lms.dto.CustomUserDetails;
import com.nt.lms.api_gateway_lms.entities.Role;
import com.nt.lms.api_gateway_lms.entities.Users;
import com.nt.lms.api_gateway_lms.repository.RoleRepository;
import com.nt.lms.api_gateway_lms.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import reactor.test.StepVerifier;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

class CustomUserDetailsServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private RoleRepository roleRepository;

    @InjectMocks
    private CustomUserDetailsService customUserDetailsService;

    private Users testUser;
    private Role testRole;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        testUser = new Users();
        testUser.setUserId(1);
        testUser.setEmail("test@example.com");
        testUser.setPassword("encodedPass");
        testUser.setFirstName("John");
        testUser.setLastName("Doe");
        testUser.setActive(true);
        testUser.setRoleId(101L);

        testRole = new Role();
        testRole.setRoleId(101L);
        testRole.setName("ROLE_USER");
    }

    @Test
    void testFindByUsername_Success() {
        when(userRepository.findByEmailIgnoreCase(anyString())).thenReturn(Optional.of(testUser));
        when(roleRepository.findById(101L)).thenReturn(Optional.of(testRole));

        StepVerifier.create(customUserDetailsService.findByUsername("test@example.com"))
                .assertNext(userDetails -> {
                    CustomUserDetails cud = (CustomUserDetails) userDetails;
                    org.junit.jupiter.api.Assertions.assertEquals("1", cud.getUserId());
                    org.junit.jupiter.api.Assertions.assertEquals("test@example.com", cud.getUsername());
                    org.junit.jupiter.api.Assertions.assertEquals("encodedPass", cud.getPassword());
                    org.junit.jupiter.api.Assertions.assertTrue(cud.isEnabled());
                    org.junit.jupiter.api.Assertions.assertTrue(
                            cud.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_USER"))
                    );
                })
                .verifyComplete();
    }

    @Test
    void testFindByUsername_UserNotFound() {
        when(userRepository.findByEmailIgnoreCase(anyString())).thenReturn(Optional.empty());

        RuntimeException exception = org.junit.jupiter.api.Assertions.assertThrows(
                RuntimeException.class,
                () -> customUserDetailsService.findByUsername("notfound@example.com")
        );

        org.junit.jupiter.api.Assertions.assertEquals("User not found", exception.getMessage());
    }

    @Test
    void testFindByUsername_RoleNotFound() {
        when(userRepository.findByEmailIgnoreCase(anyString())).thenReturn(Optional.of(testUser));
        when(roleRepository.findById(101L)).thenReturn(Optional.empty());

        StepVerifier.create(customUserDetailsService.findByUsername("test@example.com"))
                .expectErrorMatches(throwable ->
                        throwable instanceof UsernameNotFoundException &&
                                throwable.getMessage().equals("User not found: test@example.com")
                )
                .verify();
    }
}
