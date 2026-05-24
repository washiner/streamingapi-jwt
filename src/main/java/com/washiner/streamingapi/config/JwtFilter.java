package com.washiner.streamingapi.config;

import com.washiner.streamingapi.repository.UsuarioRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class JwtFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UsuarioRepository usuarioRepository;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        // Pega o header Authorization da requisição
        String authHeader = request.getHeader("Authorization");

        // Se não tem header ou não começa com "Bearer " → deixa passar
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        // Remove o "Bearer " e fica só com o token
        String token = authHeader.substring(7);

        // Extrai o email do token
        // try-catch → se token expirado ou inválido não estoura 500
        // passa sem autenticar → Spring Security devolve 401
        String email = null;
        try {
            email = jwtService.extrairEmail(token);
        } catch (Exception e) {
            filterChain.doFilter(request, response);
            return;
        }

        // Se tem email E ainda não está autenticado nessa requisição
        if (email != null && SecurityContextHolder.getContext().getAuthentication() == null) {

            // Busca o usuário no banco pelo email
            var usuario = usuarioRepository.findByEmail(email)
                    .orElse(null);

            // Se usuário existe E token é válido → autentica
            if (usuario != null && jwtService.tokenValido(token, usuario)) {

                UsernamePasswordAuthenticationToken authToken =
                        new UsernamePasswordAuthenticationToken(
                                usuario,
                                null,
                                usuario.getAuthorities()
                        );

                authToken.setDetails(
                        new WebAuthenticationDetailsSource().buildDetails(request)
                );

                // Registra a autenticação no contexto do Spring Security
                SecurityContextHolder.getContext().setAuthentication(authToken);
            }
        }

        // Passa para o próximo filtro — sempre chama isso no final!
        filterChain.doFilter(request, response);
    }
}
