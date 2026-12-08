package com.iiitb.academicerp.placement.controller;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @GetMapping("/me")
    public Map<String, Object> currentUser(Authentication authentication) {
        String email = authentication.getName();
        String name = authentication.getName();
        String picture = null;

        if (authentication.getPrincipal() instanceof OAuth2User oauth2User) {
            Object emailAttr = oauth2User.getAttribute("email");
            Object nameAttr = oauth2User.getAttribute("name");
            Object picAttr = oauth2User.getAttribute("picture");
            if (emailAttr != null) {
                email = emailAttr.toString();
            }
            if (nameAttr != null) {
                name = nameAttr.toString();
            }
            if (picAttr != null) {
                picture = picAttr.toString();
            }
        }

        boolean isAdmin = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch("ROLE_ADMIN"::equals);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("name", name);
        response.put("email", email);
        response.put("picture", picture);
        response.put("role", isAdmin ? "ROLE_ADMIN" : "ROLE_USER");
        response.put("roleLabel", isAdmin ? "ADMIN" : "NORMAL USER");
        return response;
    }
}
