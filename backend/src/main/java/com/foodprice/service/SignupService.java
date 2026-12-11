// ============================================================
// Fichier : backend/src/main/java/com/foodprice/service/SignupService.java
// Étape   : P1 – Self-register USER
// Rôle    : Inscription publique forçant le rôle USER
// ============================================================
package com.foodprice.service;

import com.foodprice.dto.auth.SignupRequest;
import com.foodprice.dto.auth.UserSummaryDto;
import com.foodprice.entity.User;
import com.foodprice.entity.enums.UserRole;
import com.foodprice.exception.DuplicateEntryException;
import com.foodprice.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class SignupService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuditLogService auditLogService;

    @Transactional
    public UserSummaryDto signup(SignupRequest request, String ipAddress) {
        if (userRepository.existsByEmailIgnoreCase(request.email())) {
            throw new DuplicateEntryException("Email already registered", "EMAIL_ALREADY_EXISTS");
        }

        User user = new User();
        user.setEmail(request.email().trim().toLowerCase());
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setFullName(request.fullName().trim());
        user.setPhone(request.phone() != null && !request.phone().isBlank() ? request.phone().trim() : null);
        user.setRole(UserRole.USER);
        user.setActive(true);

        User saved = userRepository.save(user);

        auditLogService.log(
                saved.getId(),
                "SELF_REGISTER",
                "users",
                saved.getId(),
                "{\"email\":\"" + saved.getEmail() + "\",\"role\":\"USER\"}",
                ipAddress
        );

        return new UserSummaryDto(
                saved.getId(),
                saved.getEmail(),
                saved.getFullName(),
                saved.getRole(),
                saved.getPhone(),
                Boolean.TRUE.equals(saved.getActive())
        );
    }
}
