package gr.uniwa.helpdesk.web;

import gr.uniwa.helpdesk.persistence.AppUserRepository;
import gr.uniwa.helpdesk.security.TokenService;
import jakarta.validation.Valid;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;
import java.time.Instant;

@RestController
class AuthController {

    private final AuthenticationManager authManager;
    private final AppUserRepository users;
    private final TokenService tokens;

    AuthController(AuthenticationManager authManager, AppUserRepository users, TokenService tokens) {
        this.authManager = authManager;
        this.users = users;
        this.tokens = tokens;
    }

    /** username + password → JWT. Λάθος στοιχεία → BadCredentialsException → 401 (ProblemHandler). */
    @PostMapping("/api/auth/token")
    TokenResponse token(@Valid @RequestBody LoginRequest req) {
        authManager.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated(req.username(), req.password()));
        Jwt jwt = tokens.issue(users.findByUsername(req.username()).orElseThrow());
        long expiresIn = Duration.between(Instant.now(), jwt.getExpiresAt()).toSeconds();
        return new TokenResponse(jwt.getTokenValue(), "Bearer", expiresIn);
    }
}
