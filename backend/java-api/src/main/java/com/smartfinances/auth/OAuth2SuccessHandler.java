package com.smartfinances.auth;

import com.smartfinances.auth.dto.AuthResponse;
import com.smartfinances.domain.Profile;
import com.smartfinances.domain.User;
import com.smartfinances.domain.repository.UserRepository;
import com.smartfinances.config.AppProperties;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

@Component
public class OAuth2SuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

    private final AuthService authService;
    private final UserRepository userRepository;
    private final AppProperties appProperties;

    public OAuth2SuccessHandler(
            AuthService authService,
            UserRepository userRepository,
            AppProperties appProperties) {
        this.authService = authService;
        this.userRepository = userRepository;
        this.appProperties = appProperties;
    }

    @Override
    public void onAuthenticationSuccess(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication) throws IOException {

        OAuth2User oauthUser = (OAuth2User) authentication.getPrincipal();
        String email = oauthUser.getAttribute("email");
        String googleSub = oauthUser.getAttribute("sub");
        String name = oauthUser.getAttribute("name");

        Profile profile = authService.provisionOAuthUser(email, googleSub, name);
        User user = userRepository.findById(profile.getId())
                .orElseThrow(() -> new IllegalStateException("User not found after OAuth provisioning"));

        AuthResponse tokens = authService.issueTokens(user, profile);

        String redirectUrl = UriComponentsBuilder
                .fromUriString(appProperties.getOauth().getSuccessRedirect())
                .queryParam("accessToken", tokens.getAccessToken())
                .queryParam("refreshToken", tokens.getRefreshToken())
                .queryParam("email", URLEncoder.encode(profile.getEmail(), StandardCharsets.UTF_8))
                .build(true)
                .toUriString();

        getRedirectStrategy().sendRedirect(request, response, redirectUrl);
    }
}
