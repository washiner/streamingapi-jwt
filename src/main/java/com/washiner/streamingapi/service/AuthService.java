package com.washiner.streamingapi.service;

import com.washiner.streamingapi.config.JwtService;
import com.washiner.streamingapi.domain.entity.RefreshToken;
import com.washiner.streamingapi.domain.entity.Usuario;
import com.washiner.streamingapi.domain.enums.Role;
import com.washiner.streamingapi.dto.request.LoginRequest;
import com.washiner.streamingapi.dto.request.RegisterRequest;
import com.washiner.streamingapi.dto.response.AuthResponse;
import com.washiner.streamingapi.exception.EmailJaCadastradoException;
import com.washiner.streamingapi.exception.RefreshTokenInvalidoException;
import com.washiner.streamingapi.repository.RefreshTokenRepository;
import com.washiner.streamingapi.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    // Lê o tempo de expiração do refresh token do application.properties
    @Value("${jwt.refresh-expiration}")
    private Long refreshExpiration;

    // ===== REGISTER =====
    @Transactional
    public AuthResponse register(RegisterRequest request) {

        // Verifica se email já existe — lança exception se sim
        if (usuarioRepository.existsByEmail(request.email())) {
            throw new EmailJaCadastradoException(request.email());
        }

        // Cria o usuário — senha criptografada com BCrypt
        // Role padrão USER — admin só via banco diretamente
        Usuario usuario = Usuario.builder()
                .nome(request.nome())
                .email(request.email())
                // passwordEncoder.encode() → transforma "123456" em "$2a$10$..."
                .senha(passwordEncoder.encode(request.senha()))
                .role(Role.USER)
                .build();

        // Salva no banco
        usuarioRepository.save(usuario);

        // Gera os tokens e devolve
        return gerarTokens(usuario);
    }

    // ===== LOGIN =====
    @Transactional
    public AuthResponse login(LoginRequest request) {

        // AuthenticationManager valida email e senha
        // Se errado → lança BadCredentialsException automaticamente
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.email(),
                        request.senha()
                )
        );

        // Se chegou aqui → credenciais corretas
        // Busca o usuário completo no banco
        Usuario usuario = usuarioRepository.findByEmail(request.email())
                .orElseThrow();

        // Revoga todos os refresh tokens anteriores desse usuário
        // Evita acúmulo de tokens no banco
        refreshTokenRepository.revogarTodosPorUsuario(usuario);

        // Gera novos tokens
        return gerarTokens(usuario);
    }

    // ===== REFRESH =====
    @Transactional
    public AuthResponse refresh(String refreshTokenString) {

        // Busca o refresh token no banco
        RefreshToken refreshToken = refreshTokenRepository
                .findByToken(refreshTokenString)
                .orElseThrow(RefreshTokenInvalidoException::new);

        // Verifica se foi revogado
        if (refreshToken.isRevogado()) {
            throw new RefreshTokenInvalidoException();
        }

        // Verifica se expirou
        if (refreshToken.getExpiraEm().isBefore(LocalDateTime.now())) {
            throw new RefreshTokenInvalidoException();
        }

        // Token válido → revoga o atual e gera um novo par de tokens
        // Boa prática: cada refresh gera tokens novos — rotation
        refreshToken.setRevogado(true);
        refreshTokenRepository.save(refreshToken);

        // Gera novos tokens para o mesmo usuário
        return gerarTokens(refreshToken.getUsuario());
    }

    // ===== LOGOUT =====
    @Transactional
    public void logout(Usuario usuario) {
        // Revoga todos os refresh tokens do usuário
        // JWT continua válido até expirar (15 min) — isso é normal
        // Em produção usa blacklist de JWT para invalidar imediatamente
        refreshTokenRepository.revogarTodosPorUsuario(usuario);
    }

    // ===== MÉTODO PRIVADO — gera JWT + RefreshToken =====
    // Usado por register, login e refresh — evita repetição de código
    private AuthResponse gerarTokens(Usuario usuario) {

        // Gera o JWT — válido 15 minutos
        String accessToken = jwtService.gerarToken(usuario);

        // Cria o refresh token — string aleatória única
        RefreshToken refreshToken = RefreshToken.builder()
                .token(UUID.randomUUID().toString())
                .usuario(usuario)
                // agora + tempo de expiração em milissegundos convertido para segundos
                .expiraEm(LocalDateTime.now()
                        .plusSeconds(refreshExpiration / 1000))
                .revogado(false)
                .build();

        refreshTokenRepository.save(refreshToken);

        return new AuthResponse(accessToken, refreshToken.getToken());
    }
}
