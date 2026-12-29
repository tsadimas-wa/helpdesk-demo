package gr.uniwa.helpdesk.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    /** Η αλυσίδα φίλτρων: ΠΟΙΟΣ (authentication) μπορεί να κάνει ΤΙ (authorization). */
    @Bean
    SecurityFilterChain api(HttpSecurity http) throws Exception {
        return http
                // Stateless REST με Bearer token: δεν υπάρχει session cookie, άρα ούτε κίνδυνος CSRF.
                .csrf(csrf -> csrf.disable())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.POST, "/api/auth/token").permitAll()
                        .requestMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/tickets").hasRole("CUSTOMER")
                        .requestMatchers(HttpMethod.POST, "/api/tickets/*/claim", "/api/tickets/*/resolve")
                            .hasAnyRole("AGENT", "ADMIN")
                        .anyRequest().authenticated())
                // Κάθε αίτημα φέρει "Authorization: Bearer <JWT>" που ελέγχει το BearerTokenAuthenticationFilter.
                .oauth2ResourceServer(rs -> rs.jwt(jwt -> jwt.jwtAuthenticationConverter(rolesFromJwt())))
                .build();
    }

    /** Το claim "roles": ["AGENT"] γίνεται authority ROLE_AGENT, ώστε να δουλεύει το hasRole("AGENT"). */
    private JwtAuthenticationConverter rolesFromJwt() {
        var authorities = new JwtGrantedAuthoritiesConverter();
        authorities.setAuthoritiesClaimName("roles");
        authorities.setAuthorityPrefix("ROLE_");
        var converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(authorities);
        return converter;
    }

    /** {bcrypt}$2a$10$...: το prefix λέει ποιος αλγόριθμος έφτιαξε το hash. */
    @Bean
    PasswordEncoder passwordEncoder() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }

    /** Χρησιμοποιείται ΜΟΝΟ από το /api/auth/token για να ελέγξει username/password. */
    @Bean
    AuthenticationManager authenticationManager(UserDetailsService users, PasswordEncoder encoder) {
        var provider = new DaoAuthenticationProvider(users);
        provider.setPasswordEncoder(encoder);
        return new ProviderManager(provider);
    }
}
