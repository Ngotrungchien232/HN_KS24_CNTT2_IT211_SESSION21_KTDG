package com.session21_ktdg.config;

import com.session21_ktdg.model.User;
import com.session21_ktdg.repository.DataStore;
import com.session21_ktdg.repository.UserRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;
import java.util.Date;
import java.util.Optional;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    @Autowired
    private JwtTokenProvider tokenProvider;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private DataStore dataStore;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        try {
            String jwt = getJwtFromRequest(request);

            if (StringUtils.hasText(jwt) && tokenProvider.validateToken(jwt)) {
                // Kiểm tra blacklist
                if (dataStore.revokedTokens.contains(jwt)) {
                    filterChain.doFilter(request, response);
                    return;
                }

                String username = tokenProvider.getUsernameFromToken(jwt);
                Optional<User> userOpt = userRepository.findByUsername(username);

                if (userOpt.isPresent()) {
                    User user = userOpt.get();

                    // Kiểm tra xem token có được sinh ra trước thời điểm Admin thu hồi quyền truy cập không
                    Date issuedAt = tokenProvider.getIssuedAtFromToken(jwt);
                    if (issuedAt.getTime() < user.getMinTokenValidTimestamp()) {
                        // Token đã bị thu hồi do Admin ép đăng xuất
                        filterChain.doFilter(request, response);
                        return;
                    }

                    if (user.isActive()) {
                        // Spring Security hasRole('ROLE') mong đợi authority dạng ROLE_XXX
                        String roleName = "ROLE_" + user.getRole().name();
                        SimpleGrantedAuthority authority = new SimpleGrantedAuthority(roleName);

                        UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                                user, null, Collections.singletonList(authority));
                        authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                        SecurityContextHolder.getContext().setAuthentication(authentication);
                    }
                }
            }
        } catch (Exception ex) {
            // Không log lỗi quá chi tiết, chỉ cần cho luồng tiếp tục, Security sẽ xử lý 401
        }

        filterChain.doFilter(request, response);
    }

    private String getJwtFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }
}
