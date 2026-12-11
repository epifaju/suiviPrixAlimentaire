// ============================================================
// Fichier : backend/src/test/java/com/foodprice/service/SignupServiceTest.java
// Étape   : P1 – Self-register USER
// Rôle    : Tests unitaires SignupService (rôle forcé USER, doublon)
// ============================================================
package com.foodprice.service;

import com.foodprice.dto.auth.SignupRequest;
import com.foodprice.dto.auth.UserSummaryDto;
import com.foodprice.entity.User;
import com.foodprice.entity.enums.UserRole;
import com.foodprice.exception.DuplicateEntryException;
import com.foodprice.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SignupServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private AuditLogService auditLogService;

    @InjectMocks
    private SignupService signupService;

    @Test
    void should_create_user_with_forced_USER_role_when_signup_succeeds() {
        SignupRequest request = new SignupRequest(
                "  New.User@Example.com ",
                "Password123!",
                "  Alice Doe  ",
                "  +258840000001  "
        );

        when(userRepository.existsByEmailIgnoreCase(request.email())).thenReturn(false);
        when(passwordEncoder.encode("Password123!")).thenReturn("encoded-hash");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User saved = invocation.getArgument(0);
            saved.setId(42L);
            return saved;
        });

        UserSummaryDto summary = signupService.signup(request, "10.0.0.5");

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());
        User persisted = userCaptor.getValue();

        assertThat(persisted.getEmail()).isEqualTo("new.user@example.com");
        assertThat(persisted.getFullName()).isEqualTo("Alice Doe");
        assertThat(persisted.getPhone()).isEqualTo("+258840000001");
        assertThat(persisted.getRole()).isEqualTo(UserRole.USER);
        assertThat(persisted.getActive()).isTrue();
        assertThat(persisted.getPasswordHash()).isEqualTo("encoded-hash");

        assertThat(summary.id()).isEqualTo(42L);
        assertThat(summary.email()).isEqualTo("new.user@example.com");
        assertThat(summary.role()).isEqualTo(UserRole.USER);
        assertThat(summary.active()).isTrue();

        verify(auditLogService).log(
                eq(42L),
                eq("SELF_REGISTER"),
                eq("users"),
                eq(42L),
                anyString(),
                eq("10.0.0.5")
        );
    }

    @Test
    void should_throw_duplicate_when_email_already_registered() {
        SignupRequest request = new SignupRequest(
                "taken@foodprice.local",
                "Password123!",
                "Taken User",
                null
        );
        when(userRepository.existsByEmailIgnoreCase(request.email())).thenReturn(true);

        assertThatThrownBy(() -> signupService.signup(request, "127.0.0.1"))
                .isInstanceOf(DuplicateEntryException.class)
                .extracting(ex -> ((DuplicateEntryException) ex).getCode())
                .isEqualTo("EMAIL_ALREADY_EXISTS");

        verify(userRepository, never()).save(any(User.class));
        verify(auditLogService, never()).log(any(), anyString(), anyString(), any(), any(), any());
    }
}
