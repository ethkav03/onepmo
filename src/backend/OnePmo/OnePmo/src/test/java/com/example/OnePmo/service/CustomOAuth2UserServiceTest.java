package com.example.OnePmo.service;

import com.example.OnePmo.dao.UserRepository;
import com.example.OnePmo.model.entity.User;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.client.OAuth2AuthorizeRequest;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientManager;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.OAuth2AccessToken;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.test.context.ActiveProfiles;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
@Transactional
public class CustomOAuth2UserServiceTest {
    @Mock
    private UserRepository userRepository;

    @Mock
    private OAuth2AuthorizedClientManager authorizedClientManager;

    @InjectMocks
    private CustomOAuth2UserService customOAuth2UserService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testProcessOAuthPostLogin_UpdateUser() {
        String email = "JohnDoe@gmail.com";

        Authentication auth = mock(Authentication.class);
        OAuth2User oAuth2User = mock(OAuth2User.class);
        when(auth.getPrincipal()).thenReturn(oAuth2User);
        when(oAuth2User.getAttribute("email")).thenReturn(email);

        User user = User.builder().companyId(123L).build();

        when(userRepository.findByEmail(email)).thenReturn(Optional.of(user));

        Long companyId = customOAuth2UserService.processOAuthPostLogin(auth);
        assertEquals(123L, companyId);
    }

    @Test
    void testProcessOAuthPostLogin_CreateNewUser() {
        String email = "new@gmail.com";
        Authentication auth = mock(Authentication.class);
        OAuth2User oAuth2User = mock(OAuth2User.class);
        when(auth.getPrincipal()).thenReturn(oAuth2User);

        when(oAuth2User.getAttribute("email")).thenReturn(email);
        when(oAuth2User.getAttribute("given_name")).thenReturn("Jane");
        when(oAuth2User.getAttribute("family_name")).thenReturn("Doe");
        when(oAuth2User.getAttribute("picture")).thenReturn("pic-url");

        User newUser = User.builder().companyId(123L).build();

        when(userRepository.findByEmail(email)).thenReturn(Optional.empty());
        when(userRepository.save(any(User.class))).thenReturn(newUser);

        Long companyId = customOAuth2UserService.processOAuthPostLogin(auth);
        assertEquals(123L, companyId);
    }

    @Test
    void testGetAuthenticatedUserId() {
        String email = "JohnDoe@gmail.com";

        Authentication auth = mock(Authentication.class);
        OAuth2User oAuth2User = mock(OAuth2User.class);
        when(auth.getPrincipal()).thenReturn(oAuth2User);
        when(oAuth2User.getAttribute("email")).thenReturn(email);

        User user = User.builder().id(1L).build();

        when(userRepository.findByEmail(email)).thenReturn(Optional.of(user));

        Long result = customOAuth2UserService.getAuthenticatedUserId(auth);
        assertEquals(1L, result);
    }


    @Test
    void testGetAuthenticatedUser() {
        String email = "JohnDoe@gmail.com";

        Authentication auth = mock(Authentication.class);
        OAuth2User oAuth2User = mock(OAuth2User.class);
        when(auth.getPrincipal()).thenReturn(oAuth2User);
        when(oAuth2User.getAttribute("email")).thenReturn(email);

        User user = User.builder().id(1L).email(email).firstName("John").lastName("Doe").build();

        when(userRepository.findByEmail(email)).thenReturn(Optional.of(user));

        User result = customOAuth2UserService.getAuthenticatedUser(auth);
        assertEquals(user, result);
    }
    @Test
    void testGetAuthenticatedUser_NotOAuth2User() {
        Authentication auth = mock(Authentication.class);
        when(auth.getPrincipal()).thenReturn("someNonOAuth2UserObject");

        assertThrows(IllegalStateException.class, () -> customOAuth2UserService.getAuthenticatedUser(auth));
    }

    @Test
    void testGetAuthenticatedUser_UserNotFound() {
        Authentication auth = mock(Authentication.class);
        OAuth2User oAuth2User = mock(OAuth2User.class);
        when(auth.getPrincipal()).thenReturn(oAuth2User);
        when(oAuth2User.getAttribute("email")).thenReturn("notfound@gmail.com");

        when(userRepository.findByEmail("notfound@gmail.com")).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> customOAuth2UserService.getAuthenticatedUser(auth));
    }

    @Test
    void testGetAccessToken() {
        Authentication auth = mock(OAuth2AuthenticationToken.class);
        OAuth2AccessToken token = mock(OAuth2AccessToken.class);
        OAuth2AuthorizedClient client = mock(OAuth2AuthorizedClient.class);

        when(((OAuth2AuthenticationToken) auth).getAuthorizedClientRegistrationId()).thenReturn("google");
        when(authorizedClientManager.authorize(any(OAuth2AuthorizeRequest.class))).thenReturn(client);
        when(client.getAccessToken()).thenReturn(token);
        when(token.getTokenValue()).thenReturn("token-val");

        String result = customOAuth2UserService.getAccessToken(auth);
        assertEquals("token-val", result);
    }

    @Test
    void testGetAccessToken_ClientNull() {
        Authentication auth = mock(OAuth2AuthenticationToken.class);
        when(((OAuth2AuthenticationToken) auth).getAuthorizedClientRegistrationId()).thenReturn("google");
        when(authorizedClientManager.authorize(any(OAuth2AuthorizeRequest.class))).thenReturn(null);

        assertThrows(IllegalStateException.class, () -> customOAuth2UserService.getAccessToken(auth));
    }
}
