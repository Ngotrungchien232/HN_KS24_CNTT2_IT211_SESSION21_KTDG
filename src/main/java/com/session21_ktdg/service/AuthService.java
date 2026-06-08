package com.session21_ktdg.service;

import com.session21_ktdg.config.JwtTokenProvider;
import com.session21_ktdg.dto.LoginRequest;
import com.session21_ktdg.dto.LoginResponse;
import com.session21_ktdg.dto.TokenRefreshResponse;
import com.session21_ktdg.exception.BadRequestException;
import com.session21_ktdg.exception.ResourceNotFoundException;
import com.session21_ktdg.exception.UnauthorizedException;
import com.session21_ktdg.model.RefreshToken;
import com.session21_ktdg.model.User;
import com.session21_ktdg.repository.DataStore;
import com.session21_ktdg.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import java.util.Date;

@Service
public class AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JwtTokenProvider tokenProvider;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @Autowired
    private DataStore dataStore;

    @Autowired
    private RefreshTokenService refreshTokenService;

    public LoginResponse login(LoginRequest request) {
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new BadRequestException("Tài khoản hoặc mật khẩu không chính xác"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BadRequestException("Tài khoản hoặc mật khẩu không chính xác");
        }

        if (!user.isActive()) {
            throw new BadRequestException("Tài khoản của bạn đã bị khóa");
        }

        String accessToken = tokenProvider.generateAccessToken(user.getUsername(), user.getRole().name());
        RefreshToken refreshToken = refreshTokenService.createRefreshToken(user.getId());

        return LoginResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken.getToken())
                .username(user.getUsername())
                .role(user.getRole().name())
                .build();
    }

    public TokenRefreshResponse refreshToken(String requestRefreshToken) {
        RefreshToken refreshToken = refreshTokenService.findByToken(requestRefreshToken)
                .orElseThrow(() -> new UnauthorizedException("Refresh Token không hợp lệ hoặc đã hết hạn"));

        refreshTokenService.verifyExpiration(refreshToken);

        User user = refreshToken.getUser();
        if (!user.isActive()) {
            throw new UnauthorizedException("Tài khoản đã bị khóa");
        }

        String newAccessToken = tokenProvider.generateAccessToken(user.getUsername(), user.getRole().name());
        return new TokenRefreshResponse(newAccessToken, requestRefreshToken);
    }

    public void logout(String accessToken) {
        if (accessToken != null) {
            dataStore.revokedTokens.add(accessToken);
        }
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (principal instanceof User) {
            User user = (User) principal;
            refreshTokenService.deleteByUser(user);
        }
    }

    public void revokeUserAccess(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tài khoản để thu hồi quyền"));
        
        user.setMinTokenValidTimestamp(System.currentTimeMillis());
        userRepository.save(user);
        
        refreshTokenService.deleteByUser(user);
    }
}
