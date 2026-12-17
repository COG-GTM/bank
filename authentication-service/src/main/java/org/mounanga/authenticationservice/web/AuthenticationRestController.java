package org.mounanga.authenticationservice.web;

import org.mounanga.authenticationservice.dto.LoginResponseDTO;
import org.mounanga.authenticationservice.service.AuthenticationService;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/authentication")
public class AuthenticationRestController {

    private final AuthenticationService authenticationService;

    public AuthenticationRestController(AuthenticationService authenticationService) {
        this.authenticationService = authenticationService;
    }

    @PostMapping("/login")
    public LoginResponseDTO authenticate(JwtAuthenticationToken authentication) {
        return authenticationService.authenticate(authentication.getName());
    }
}
