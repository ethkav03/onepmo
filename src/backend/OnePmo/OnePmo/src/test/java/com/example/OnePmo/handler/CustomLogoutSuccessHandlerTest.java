package com.example.OnePmo.handler;

import com.example.OnePmo.service.CustomOAuth2UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;

import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
public class CustomLogoutSuccessHandlerTest {

    @Mock
    private CustomOAuth2UserService customOAuth2UserService;

    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpServletResponse response;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private CustomLogoutSuccessHandler logoutSuccessHandler;

    @Test
    void testOnLogoutSuccess() throws Exception {
        // When
        logoutSuccessHandler.onLogoutSuccess(request, response, authentication);

        // Then
        verify(customOAuth2UserService).logoutUser(authentication);
        verify(response).sendRedirect("http://localhost:3000/login");
    }
}


