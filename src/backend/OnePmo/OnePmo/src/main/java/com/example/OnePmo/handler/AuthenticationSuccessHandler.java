package com.example.OnePmo.handler;

import com.example.OnePmo.service.CustomOAuth2UserService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.client.web.OAuth2AuthorizedClientRepository;
import org.springframework.security.web.authentication.SavedRequestAwareAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class AuthenticationSuccessHandler extends SavedRequestAwareAuthenticationSuccessHandler {

    @Autowired
    private CustomOAuth2UserService customOAuth2UserService;
    @Autowired
    private OAuth2AuthorizedClientRepository authorizedClientService;


    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication) throws ServletException, IOException {

        Long companyId = customOAuth2UserService.processOAuthPostLogin(authentication);

        String targetUrl;
        if (companyId != null) {
            targetUrl = "http://localhost:3000/dashboard";
        } else {
            targetUrl = "http://localhost:3000/company";
        }

        getRedirectStrategy().sendRedirect(request, response, targetUrl);
    }
}

