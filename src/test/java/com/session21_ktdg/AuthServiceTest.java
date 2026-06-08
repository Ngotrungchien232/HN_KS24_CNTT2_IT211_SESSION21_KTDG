package com.session21_ktdg;

import com.session21_ktdg.config.JwtTokenProvider;
import com.session21_ktdg.dto.LoginRequest;
import com.session21_ktdg.dto.LoginResponse;
import com.session21_ktdg.dto.TokenRefreshResponse;
import com.session21_ktdg.exception.BadRequestException;
import com.session21_ktdg.exception.UnauthorizedException;
import com.session21_ktdg.model.RefreshToken;
import com.session21_ktdg.model.Role;
import com.session21_ktdg.model.User;
import com.session21_ktdg.repository.DataStore;
import com.session21_ktdg.repository.UserRepository;
import com.session21_ktdg.service.AuthService;
import com.session21_ktdg.service.RefreshTokenService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import java.time.Instant;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class AuthServiceTest {

    @InjectMocks
    private AuthService authService;

    @Mock
    private UserRepository userRepository;

    @Mock
    private JwtTokenProvider tokenProvider;

    @Mock
    private BCryptPasswordEncoder passwordEncoder;

    @Mock
    private RefreshTokenService refreshTokenService;

    @org.mockito.Spy
    private DataStore dataStore = new DataStore();

    @BeforeEach
    public void setup() {
        MockitoAnnotations.openMocks(this);
        dataStore.init();
    }

    @Test
    public void testLogin_Success() {
        LoginRequest request = new LoginRequest();
        request.setUsername("patient1");
        request.setPassword("pat123");

        User user = User.builder()
                .id(4L)
                .username("patient1")
                .password("encoded_pat123")
                .role(Role.PATIENT)
                .active(true)
                .build();

        RefreshToken mockRefreshToken = RefreshToken.builder()
                .id(1L)
                .token("mockRefreshToken")
                .user(user)
                .expiryDate(Instant.now().plusSeconds(600))
                .build();

        when(userRepository.findByUsername("patient1")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("pat123", "encoded_pat123")).thenReturn(true);
        when(tokenProvider.generateAccessToken("patient1", "PATIENT")).thenReturn("mockAccessToken");
        when(refreshTokenService.createRefreshToken(user.getId())).thenReturn(mockRefreshToken);

        LoginResponse response = authService.login(request);

        assertNotNull(response);
        assertEquals("mockAccessToken", response.getAccessToken());
        assertEquals("mockRefreshToken", response.getRefreshToken());
        assertEquals("patient1", response.getUsername());
    }

    @Test
    public void testLogin_Fail_WrongPassword() {
        LoginRequest request = new LoginRequest();
        request.setUsername("patient1");
        request.setPassword("wrong");

        User user = User.builder()
                .id(4L)
                .username("patient1")
                .password("encoded_pat123")
                .role(Role.PATIENT)
                .active(true)
                .build();

        when(userRepository.findByUsername("patient1")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrong", "encoded_pat123")).thenReturn(false);

        assertThrows(BadRequestException.class, () -> authService.login(request));
    }

    @Test
    public void testRefreshToken_Success() {
        String refreshTokenStr = "validRefreshToken";
        
        User user = User.builder()
                .id(4L)
                .username("patient1")
                .role(Role.PATIENT)
                .active(true)
                .minTokenValidTimestamp(0L)
                .build();

        RefreshToken mockRefreshToken = RefreshToken.builder()
                .id(1L)
                .token(refreshTokenStr)
                .user(user)
                .expiryDate(Instant.now().plusSeconds(600))
                .build();
                
        when(refreshTokenService.findByToken(refreshTokenStr)).thenReturn(Optional.of(mockRefreshToken));
        when(refreshTokenService.verifyExpiration(mockRefreshToken)).thenReturn(mockRefreshToken);
        when(tokenProvider.generateAccessToken("patient1", "PATIENT")).thenReturn("newAccessToken");

        TokenRefreshResponse response = authService.refreshToken(refreshTokenStr);

        assertNotNull(response);
        assertEquals("newAccessToken", response.getAccessToken());
        assertEquals(refreshTokenStr, response.getRefreshToken());
    }

    @Test
    public void testRefreshToken_Fail_InvalidToken() {
        when(refreshTokenService.findByToken(anyString())).thenReturn(Optional.empty());
        assertThrows(UnauthorizedException.class, () -> authService.refreshToken("invalidToken"));
    }
}
