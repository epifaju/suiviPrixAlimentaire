// ============================================================
// Fichier : backend/src/test/java/com/foodprice/service/UserServiceTest.java
// Étape   : 10 – Dashboard admin, utilisateurs, exports
// ============================================================
package com.foodprice.service;

import com.foodprice.dto.user.UserRequest;
import com.foodprice.entity.User;
import com.foodprice.entity.enums.UserRole;
import com.foodprice.exception.AuthException;
import com.foodprice.repository.UserRepository;
import com.foodprice.repository.user.UserAdminDao;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private UserAdminDao userAdminDao;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private AuditLogService auditLogService;

    @InjectMocks
    private UserService userService;

    @Test
    void should_reject_duplicate_email_on_create() {
        UserRequest request = new UserRequest(
                "dup@test.local", "Dup User", null, UserRole.COLLECTOR, true
        );
        when(userRepository.existsByEmailIgnoreCase("dup@test.local")).thenReturn(true);

        assertThatThrownBy(() -> userService.createUser(request, "127.0.0.1"))
                .isInstanceOf(AuthException.class);
    }

    @Test
    void should_reset_password_and_return_temporary() {
        User user = new User();
        user.setId(2L);
        user.setEmail("u@test.local");
        user.setPasswordHash("hash");
        when(userRepository.findById(2L)).thenReturn(Optional.of(user));
        when(passwordEncoder.encode(anyString())).thenReturn("new-hash");

        String temp = userService.resetPassword(2L, "127.0.0.1");

        assertThat(temp).hasSize(12);
        verify(userRepository).save(user);
        verify(auditLogService).log(any(), anyString(), anyString(), any(), any(), anyString());
    }
}
