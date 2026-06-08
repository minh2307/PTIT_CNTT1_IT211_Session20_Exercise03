package ra.edu.ex3.service;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ra.edu.ex3.dto.LoginRequest;
import ra.edu.ex3.dto.LoginResponse;
import ra.edu.ex3.dto.RefreshRequest;
import ra.edu.ex3.entity.UserToken;
import ra.edu.ex3.exception.ApiException;
import ra.edu.ex3.repository.AppUserRepository;
import ra.edu.ex3.repository.UserTokenRepository;
import ra.edu.ex3.security.JwtProvider;

@Service
public class AuthService {
    private final AuthenticationManager authenticationManager;
    private final AppUserRepository userRepository;
    private final UserTokenRepository tokenRepository;
    private final JwtProvider jwtProvider;
    private final PasswordEncoder passwordEncoder;

    public AuthService(AuthenticationManager authenticationManager, AppUserRepository userRepository, UserTokenRepository tokenRepository, JwtProvider jwtProvider, PasswordEncoder passwordEncoder) {
        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
        this.tokenRepository = tokenRepository;
        this.jwtProvider = jwtProvider;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public LoginResponse login(LoginRequest request) {
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));
        var user = userRepository.findByUsername(request.getUsername()).orElseThrow(() -> new ApiException("Invalid login"));
        var userDetails = new org.springframework.security.core.userdetails.User(user.getUsername(), user.getPassword(), java.util.List.of());
        var accessToken = jwtProvider.generateAccessToken(userDetails);
        var refreshToken = jwtProvider.generateRefreshToken(userDetails);
        var token = new UserToken();
        token.setUser(user);
        token.setRefreshToken(refreshToken);
        token.setRevoked(false);
        token.setExpired(false);
        tokenRepository.save(token);
        return new LoginResponse(accessToken, refreshToken);
    }

    @Transactional
    public LoginResponse refresh(RefreshRequest request) {
        var token = tokenRepository.findByRefreshToken(request.getRefreshToken())
                .orElseThrow(() -> new ApiException("Refresh token not found"));
        if (token.isRevoked() || token.isExpired() || !jwtProvider.isValid(token.getRefreshToken())) {
            throw new ApiException("Refresh token invalid");
        }
        var user = token.getUser();
        var userDetails = new org.springframework.security.core.userdetails.User(user.getUsername(), user.getPassword(), java.util.List.of());
        return new LoginResponse(jwtProvider.generateAccessToken(userDetails), token.getRefreshToken());
    }

    @Transactional
    public void logout(String username) {
        var user = userRepository.findByUsername(username).orElseThrow(() -> new ApiException("User not found"));
        tokenRepository.findByUserAndRevokedFalse(user).stream().peek(t -> {
            t.setRevoked(true);
            t.setExpired(true);
        }).forEach(tokenRepository::save);
    }
}
