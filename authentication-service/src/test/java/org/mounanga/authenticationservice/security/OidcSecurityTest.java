package org.mounanga.authenticationservice.security;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class OidcSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtAuthenticationConverter jwtAuthenticationConverter;

    @Autowired
    private OAuth2TokenValidator<Jwt> usernameClaimValidator;

    @Test
    void rejectsRequestsWithoutBearerToken() throws Exception {
        mockMvc.perform(get("/users/all")).andExpect(status().isUnauthorized());
    }

    @Test
    void rejectsHttpBasicCredentials() throws Exception {
        mockMvc.perform(get("/users/all").header("Authorization", "Basic dXNlcjpwYXNz"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void enforcesRoleClaimsOnProtectedEndpoints() throws Exception {
        mockMvc.perform(get("/users/all").with(jwt().authorities(new SimpleGrantedAuthority("USER"))))
                .andExpect(status().isForbidden());
    }

    @Test
    void mapsOidcClaimsToPrincipalAndAuthorities() {
        Jwt token = Jwt.withTokenValue("token")
                .header("alg", "RS256")
                .subject("8b0f3c2e")
                .claim("preferred_username", "jdoe")
                .claim("roles", List.of("ADMIN"))
                .build();

        var authentication = jwtAuthenticationConverter.convert(token);

        assertThat(authentication.getName()).isEqualTo("jdoe");
        assertThat(authentication.getAuthorities()).extracting(GrantedAuthority::getAuthority).containsExactly("ADMIN");
    }

    @Test
    void rejectsTokensWithoutUsernameClaim() {
        Jwt withUsername = Jwt.withTokenValue("token").header("alg", "RS256").claim("preferred_username", "jdoe").build();
        Jwt withoutUsername = Jwt.withTokenValue("token").header("alg", "RS256").subject("8b0f3c2e").build();

        assertThat(usernameClaimValidator.validate(withUsername).hasErrors()).isFalse();
        assertThat(usernameClaimValidator.validate(withoutUsername).hasErrors()).isTrue();
    }
}
