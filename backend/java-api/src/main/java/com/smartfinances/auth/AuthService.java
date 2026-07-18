package com.smartfinances.auth;

import com.smartfinances.auth.dto.AuthResponse;
import com.smartfinances.auth.dto.LoginRequest;
import com.smartfinances.auth.dto.RegisterRequest;
import com.smartfinances.auth.dto.UpdateMeRequest;
import com.smartfinances.auth.dto.UserResponse;
import com.smartfinances.domain.AppRole;
import com.smartfinances.domain.Convite;
import com.smartfinances.domain.ConviteStatus;
import com.smartfinances.domain.Profile;
import com.smartfinances.domain.RefreshToken;
import com.smartfinances.domain.User;
import com.smartfinances.domain.repository.ConviteRepository;
import com.smartfinances.domain.repository.ProfileRepository;
import com.smartfinances.domain.repository.RefreshTokenRepository;
import com.smartfinances.domain.repository.UserRepository;
import com.smartfinances.security.JwtService;
import com.smartfinances.security.UserPrincipal;
import com.smartfinances.shared.ApiException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.HexFormat;
import java.util.UUID;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final ProfileRepository profileRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final ConviteRepository conviteRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(
            UserRepository userRepository,
            ProfileRepository profileRepository,
            RefreshTokenRepository refreshTokenRepository,
            ConviteRepository conviteRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService) {
        this.userRepository = userRepository;
        this.profileRepository = profileRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.conviteRepository = conviteRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmailIgnoreCase(request.getEmail())) {
            throw new ApiException("EMAIL_EXISTS", "E-mail já cadastrado", 409);
        }

        String userId = UUID.randomUUID().toString();
        User user = new User();
        user.setId(userId);
        user.setEmail(request.getEmail().trim().toLowerCase());
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));

        Profile profile = buildProfileForNewUser(user, request.getNome(), request.getEmail());
        applyPendingInvite(profile, request.getEmail());
        userRepository.save(user);
        profileRepository.save(profile);

        return issueTokens(user, profile);
    }

    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmailIgnoreCase(request.getEmail().trim())
                .orElseThrow(() -> new ApiException("UNAUTHORIZED", "Credenciais inválidas", 401));

        if (user.getPasswordHash() == null || !passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new ApiException("UNAUTHORIZED", "Credenciais inválidas", 401);
        }

        Profile profile = profileRepository.findById(user.getId())
                .orElseThrow(() -> new ApiException("NOT_FOUND", "Perfil não encontrado", 404));

        return issueTokens(user, profile);
    }

    @Transactional
    public AuthResponse refresh(String refreshTokenValue) {
        if (refreshTokenValue == null || refreshTokenValue.isBlank()) {
            throw new ApiException("UNAUTHORIZED", "Refresh token ausente", 401);
        }

        RefreshToken stored = refreshTokenRepository.findByTokenHash(hashToken(refreshTokenValue))
                .orElseThrow(() -> new ApiException("UNAUTHORIZED", "Refresh token inválido", 401));

        if (!stored.isActive()) {
            throw new ApiException("UNAUTHORIZED", "Refresh token expirado ou revogado", 401);
        }

        stored.setRevokedAt(Instant.now());
        refreshTokenRepository.save(stored);

        User user = userRepository.findById(stored.getUserId())
                .orElseThrow(() -> new ApiException("NOT_FOUND", "Usuário não encontrado", 404));
        Profile profile = profileRepository.findById(user.getId())
                .orElseThrow(() -> new ApiException("NOT_FOUND", "Perfil não encontrado", 404));

        return issueTokens(user, profile);
    }

    @Transactional
    public void logout(String refreshTokenValue) {
        if (refreshTokenValue == null || refreshTokenValue.isBlank()) {
            return;
        }
        refreshTokenRepository.findByTokenHash(hashToken(refreshTokenValue)).ifPresent(token -> {
            token.setRevokedAt(Instant.now());
            refreshTokenRepository.save(token);
        });
    }

    public UserResponse getMe(UserPrincipal principal) {
        Profile profile = profileRepository.findById(principal.getId())
                .orElseThrow(() -> new ApiException("NOT_FOUND", "Perfil não encontrado", 404));
        return toUserResponse(profile);
    }

    @Transactional
    public UserResponse updateMe(UserPrincipal principal, UpdateMeRequest request) {
        Profile profile = profileRepository.findById(principal.getId())
                .orElseThrow(() -> new ApiException("NOT_FOUND", "Perfil não encontrado", 404));
        if (request.getNome() != null && !request.getNome().isBlank()) {
            profile.setFullName(request.getNome().trim());
        }
        profileRepository.save(profile);
        return toUserResponse(profile);
    }

    @Transactional
    public AuthResponse issueTokens(User user, Profile profile) {
        UserPrincipal principal = new UserPrincipal(
                user.getId(),
                user.getEmail(),
                profile.getFullName(),
                profile.getRole(),
                profile.getWorkspaceId(),
                user.getPasswordHash());

        String accessToken = jwtService.generateAccessToken(principal);
        String refreshTokenValue = jwtService.generateRefreshTokenValue();

        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setUserId(user.getId());
        refreshToken.setTokenHash(hashToken(refreshTokenValue));
        refreshToken.setExpiresAt(jwtService.refreshTokenExpiry());
        refreshTokenRepository.save(refreshToken);

        return new AuthResponse(accessToken, refreshTokenValue, toUserResponse(profile));
    }

    @Transactional
    public Profile provisionOAuthUser(String email, String googleSub, String fullName) {
        User user = userRepository.findByGoogleSub(googleSub)
                .or(() -> userRepository.findByEmailIgnoreCase(email))
                .orElse(null);

        if (user == null) {
            user = new User();
            user.setId(UUID.randomUUID().toString());
            user.setEmail(email.trim().toLowerCase());
            user.setGoogleSub(googleSub);

            Profile profile = buildProfileForNewUser(user, fullName, email);
            applyPendingInvite(profile, email);

            userRepository.save(user);
            profileRepository.save(profile);
            return profile;
        }

        if (user.getGoogleSub() == null) {
            user.setGoogleSub(googleSub);
            userRepository.save(user);
        }

        return profileRepository.findById(user.getId())
                .orElseThrow(() -> new ApiException("NOT_FOUND", "Perfil não encontrado", 404));
    }

    private Profile buildProfileForNewUser(User user, String fullName, String email) {
        Profile profile = new Profile();
        profile.setId(user.getId());
        profile.setEmail(email.trim().toLowerCase());
        profile.setFullName(fullName == null || fullName.isBlank()
                ? email.split("@")[0]
                : fullName.trim());
        profile.setRole(AppRole.admin);
        profile.setWorkspaceId(user.getId());
        return profile;
    }

    private void applyPendingInvite(Profile profile, String email) {
        conviteRepository.findFirstByEmailIgnoreCaseAndStatusOrderByCriadoEmDesc(email, ConviteStatus.pendente)
                .ifPresent(convite -> applyInvite(profile, convite));
    }

    private void applyInvite(Profile profile, Convite convite) {
        if (convite.getInvitedBy() == null) {
            return;
        }
        Profile inviter = profileRepository.findById(convite.getInvitedBy()).orElse(null);
        if (inviter == null) {
            return;
        }
        profile.setRole(convite.getRole());
        profile.setWorkspaceId(inviter.getWorkspaceId());
        if (convite.getNome() != null && !convite.getNome().isBlank()) {
            profile.setFullName(convite.getNome().trim());
        }
        convite.setStatus(ConviteStatus.aceito);
        conviteRepository.save(convite);
    }

    public UserResponse toUserResponse(Profile profile) {
        return new UserResponse(
                profile.getId(),
                profile.getFullName(),
                profile.getEmail(),
                profile.getRole().name());
    }

    private String hashToken(String token) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 not available", ex);
        }
    }
}
