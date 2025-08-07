package auth_service.auth.service;


import auth_service.auth.dtos.LoginRequest;
import auth_service.auth.dtos.LoginResponse;
import auth_service.auth.dtos.RegisterRequest;
import auth_service.auth.entity.RefreshToken;
import auth_service.auth.entity.User;
import auth_service.auth.repository.UserRepository;
import auth_service.auth.security.JwtService;
import auth_service.auth.security.RefreshTokenService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AuthService {

    @Autowired
    private AuthenticationManager authManager;
    @Autowired
    private JwtService jwtService;
    @Autowired
    private RefreshTokenService refreshTokenService;
    @Autowired
    private UserRepository userRepo;
    @Autowired
    private PasswordEncoder passwordEncoder;

    public LoginResponse login(LoginRequest request) {
        try {
            Authentication auth = authManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getUsername(), request.getPassword())
            );


            User user = userRepo.findByUsername(request.getUsername()).orElseThrow();
            String accessToken = jwtService.generateToken((UserDetails) auth.getPrincipal());
            RefreshToken refreshToken = refreshTokenService.createRefreshToken(user);

            return new LoginResponse(accessToken, refreshToken.getToken());

        } catch (AuthenticationException ex) {
            throw new BadCredentialsException("Invalid username or password");
        }
    }

    public LoginResponse refresh(String refreshTokenStr) {
        RefreshToken token = refreshTokenService.findByToken(refreshTokenStr)
                .map(refreshTokenService::verifyExpiration)
                .orElseThrow(() -> new RuntimeException("Invalid refresh token"));

        String newAccessToken = jwtService.generateToken(new org.springframework.security.core.userdetails.User(
                token.getUser().getUsername(), token.getUser().getPassword(), List.of()));

        return new LoginResponse(newAccessToken, token.getToken());
    }

    public void register(RegisterRequest request) {
        if (userRepo.existsByUsername(request.getUsername())) {
            throw new RuntimeException("Username already taken");
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole("USER");

        userRepo.save(user);
    }
}
