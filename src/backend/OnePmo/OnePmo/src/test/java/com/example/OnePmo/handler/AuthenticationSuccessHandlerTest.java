package com.example.OnePmo.handler;

import com.example.OnePmo.service.CustomOAuth2UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.Spy;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.RedirectStrategy;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class AuthenticationSuccessHandlerTest {

    @Mock
    private CustomOAuth2UserService customOAuth2UserService;

    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpServletResponse response;

    @Mock
    private Authentication authentication;
    @Mock
    private RedirectStrategy redirectStrategy;

    @Spy
    @InjectMocks
    private AuthenticationSuccessHandler authenticationSuccessHandler;

    @BeforeEach
    void setUp() {

        MockitoAnnotations.openMocks(this);
        authenticationSuccessHandler.setRedirectStrategy(redirectStrategy);
    }


    @Test
    void testOnAuthenticationSuccess_UserWithCompanyId() throws Exception {
        when(customOAuth2UserService.processOAuthPostLogin(authentication)).thenReturn(1L);

        authenticationSuccessHandler.onAuthenticationSuccess(request, response, authentication);

        verify(redirectStrategy).sendRedirect(request, response, "http://localhost:3000/dashboard");
    }

    @Test
    void testOnAuthenticationSuccess_UserWithoutCompanyId() throws Exception {
        when(customOAuth2UserService.processOAuthPostLogin(authentication)).thenReturn(null);

        authenticationSuccessHandler.onAuthenticationSuccess(request, response, authentication);

        verify(redirectStrategy).sendRedirect(request, response, "http://localhost:3000/company");
    }
}

