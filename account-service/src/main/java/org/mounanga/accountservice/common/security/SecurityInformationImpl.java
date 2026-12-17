package org.mounanga.accountservice.common.security;

import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

@Component
public class SecurityInformationImpl implements SecurityInformation {

    @Override
    public String getUsername() {
        if (SecurityContextHolder.getContext().getAuthentication() instanceof JwtAuthenticationToken token) {
            return token.getName();
        }
        throw new AuthenticationCredentialsNotFoundException("No OIDC access token in the security context");
    }
}
