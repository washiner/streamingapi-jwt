package com.washiner.streamingapi.config;

import com.washiner.streamingapi.domain.entity.Usuario;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

// @Service → registra como bean do Spring
// Responsabilidade única: tudo relacionado a JWT fica aqui
@Service
public class JwtService {

    // @Value → lê o valor do application.properties
    // jwt.secret=minha-chave-secreta...
    @Value("${jwt.secret}")
    private String secret;

    // Tempo de expiração do JWT em milissegundos — 15 minutos
    @Value("${jwt.expiration}")
    private Long expiration;

    // Converte a String secret em uma chave criptográfica real
    // O algoritmo HS256 exige uma chave de no mínimo 256 bits
    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    // Gera um JWT para o usuário
    // Coloca os Claims: sub (email), role, iat (criado em), exp (expira em)
    public String gerarToken(Usuario usuario) {
        return Jwts.builder()
                // subject → quem é o dono do token (email)
                .subject(usuario.getEmail())
                // claim customizado → a role do usuário
                .claim("role", usuario.getRole().name())
                // quando o token foi gerado
                .issuedAt(new Date())
                // quando o token expira — agora + 15 minutos
                .expiration(new Date(System.currentTimeMillis() + expiration))
                // assina o token com nossa chave secreta
                .signWith(getSigningKey())
                .compact();
    }

    // Extrai todos os Claims do token
    // Claims = todos os campos dentro do JWT (sub, role, exp, iat)
    private Claims extrairClaims(String token) {
        return Jwts.parser()
                // informa a chave para validar a assinatura
                .verifyWith(getSigningKey())
                .build()
                // lê e valida o token — lança exception se inválido
                .parseSignedClaims(token)
                .getPayload();
    }

    // Extrai só o email (subject) do token
    public String extrairEmail(String token) {
        return extrairClaims(token).getSubject();
    }

    // Verifica se o token é válido para esse usuário
    public boolean tokenValido(String token, Usuario usuario) {
        String email = extrairEmail(token);
        // email do token bate com o usuário E token não expirou
        return email.equals(usuario.getEmail()) && !tokenExpirado(token);
    }

    // Verifica se o token já expirou
    private boolean tokenExpirado(String token) {
        // expiration do token é antes de agora → expirado
        return extrairClaims(token).getExpiration().before(new Date());
    }
}
