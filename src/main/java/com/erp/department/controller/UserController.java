package com.erp.department.controller;

import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/** Lets the frontend know who is logged in and with which role. */
@RestController
public class UserController {

    @GetMapping("/api/me")
    public Map<String, String> me(Authentication auth) {
        OidcUser user = (OidcUser) auth.getPrincipal();
        boolean admin = auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        return Map.of(
                "name", user.getFullName() == null ? user.getEmail() : user.getFullName(),
                "email", user.getEmail(),
                "role", admin ? "ADMIN" : "USER");
    }
}
