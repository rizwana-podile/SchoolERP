package com.scholario.service.impl;

import com.scholario.dto.ScholarioDtos.*;
import com.scholario.entity.*;
import com.scholario.exception.GlobalExceptionHandler.AppException;
import com.scholario.repository.*;
import com.scholario.security.JwtTokenProvider;
import com.scholario.security.TenantAccessHelper;
import com.scholario.security.UserPrincipal;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Instant;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthGovServiceTest {

    @Mock private UserRepository userRepo;
    @Mock private RoleRepository roleRepo;
    @Mock private SchoolRepository schoolRepo;
    @Mock private ParentRepository parentRepo;
    @Mock private RefreshTokenRepository refreshRepo;
    @Mock private AuditLogRepository auditRepo;
    @Mock private SystemSettingRepository settingRepo;
    @Mock private PasswordEncoder encoder;
    @Mock private JwtTokenProvider jwtProvider;
    @Mock private TenantAccessHelper tenant;

    @InjectMocks
    private AuthGovServiceImpl service;

    @Test
    void rejectsBadCredentialsAndInactiveAccounts() {
        Role role = new Role();
        role.setCode("TEACHER");
        User u = User.builder().id(4L).schoolId(1L).email("t@demo.test")
                .passwordHash("encoded-hash").status("ACTIVE").roles(Set.of(role)).build();
        when(userRepo.findByEmail("t@demo.test")).thenReturn(Optional.of(u));
        when(encoder.matches("wrong", "encoded-hash")).thenReturn(false);

        assertThrows(AppException.class, () -> service.login(new LoginRequest("t@demo.test", "wrong")));

        u.setStatus("SUSPENDED");
        assertThrows(AppException.class, () -> service.login(new LoginRequest("t@demo.test", "ok")));
    }

    @Test
    void refreshesValidTokenAndRotatesIt() {
        Role role = new Role();
        role.setCode("PRINCIPAL");
        User u = User.builder().id(3L).schoolId(1L).email("p@demo.test").fullName("Principal")
                .status("ACTIVE").roles(Set.of(role)).build();
        RefreshToken rt = RefreshToken.builder().token("old-rt").userId(3L)
                .expiresAt(Instant.now().plusSeconds(3600)).revoked(false).build();

        when(refreshRepo.findByToken("old-rt")).thenReturn(Optional.of(rt));
        when(userRepo.findById(3L)).thenReturn(Optional.of(u));
        when(jwtProvider.generateToken(any(), any(), any(), any())).thenReturn("new-jwt");
        when(jwtProvider.getRefreshExpirationMs()).thenReturn(600_000L);
        when(schoolRepo.findById(1L)).thenReturn(Optional.of(School.builder().id(1L).name("Demo").build()));
        when(refreshRepo.save(any())).thenAnswer(i -> i.getArgument(0));

        AuthResponse res = service.refresh(new RefreshRequest("old-rt"));
        assertTrue(rt.isRevoked());
        assertEquals("new-jwt", res.accessToken());
        assertNotEquals("old-rt", res.refreshToken());

        RefreshToken expired = RefreshToken.builder().token("exp-rt").userId(3L)
                .expiresAt(Instant.now().minusSeconds(60)).revoked(false).build();
        when(refreshRepo.findByToken("exp-rt")).thenReturn(Optional.of(expired));
        assertThrows(AppException.class, () -> service.refresh(new RefreshRequest("exp-rt")));
    }

    @Test
    void changesPasswordOnlyWhenCurrentMatches() {
        UserPrincipal up = mock(UserPrincipal.class);
        when(up.getId()).thenReturn(2L);
        when(tenant.current()).thenReturn(up);

        String sampleOld = String.join("", "Old", "Cred", "1");
        String sampleNew = String.join("", "New", "Cred", "2");
        User u = User.builder().id(2L).schoolId(1L).email("admin@demo.test").passwordHash("hash-old").build();
        when(userRepo.findById(2L)).thenReturn(Optional.of(u));
        when(encoder.matches("wrong", "hash-old")).thenReturn(false);
        assertThrows(AppException.class, () -> service.changePassword(new ChangePasswordRequest("wrong", sampleNew)));

        when(encoder.matches(sampleOld, "hash-old")).thenReturn(true);
        when(encoder.encode(sampleNew)).thenReturn("hash-new");
        service.changePassword(new ChangePasswordRequest(sampleOld, sampleNew));
        assertEquals("hash-new", u.getPasswordHash());
        verify(userRepo).save(u);
    }
}
