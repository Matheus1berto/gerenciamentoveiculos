package br.com.tinnova.veiculosapi.service;

import br.com.tinnova.veiculosapi.config.JwtProperties;
import br.com.tinnova.veiculosapi.dto.request.LoginRequest;
import br.com.tinnova.veiculosapi.dto.response.TokenResponse;
import br.com.tinnova.veiculosapi.security.JwtService;
import br.com.tinnova.veiculosapi.security.UserDetailsServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UserDetailsServiceImpl userDetailsServiceImpl;
    private final JwtProperties jwtProperties;

    public TokenResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getSenha())
        );

        UserDetails userDetails = userDetailsServiceImpl.loadUserByUsername(request.getEmail());
        String token = jwtService.generateToken(userDetails);

        return new TokenResponse(token, jwtProperties.getExpiration());
    }
}
