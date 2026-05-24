package com.washiner.streamingapi.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import com.washiner.streamingapi.repository.UsuarioRepository;

import java.util.List;

// @Configuration → essa classe declara beans do Spring
// @EnableWebSecurity → ativa a configuração de segurança
@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtFilter jwtFilter;
    private final UsuarioRepository usuarioRepository;

    // Define quais endpoints são públicos e quais precisam de autenticação
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // Desabilita CSRF — não precisamos para APIs REST com JWT
                // CSRF é para formulários HTML com sessão — não é nosso caso
                .csrf(AbstractHttpConfigurer::disable)

                // ===== CORS =====
                // Usa a configuração que definimos no método corsConfigurationSource()
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))

                // ===== SESSÃO =====
                // STATELESS → Spring não cria sessão HTTP
                // Cada requisição precisa trazer o JWT — sem estado no servidor
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                // ===== REGRAS DE ACESSO =====
                .authorizeHttpRequests(auth -> auth

                        // Endpoints públicos — qualquer um acessa sem token
                        .requestMatchers("/v1/auth/**").permitAll()

                        // Swagger — acesso público para documentação
                        .requestMatchers(
                                "/swagger-ui/**",
                                "/swagger-ui.html",
                                "/v3/api-docs/**"
                        ).permitAll()

                        // GET filmes — USER e ADMIN podem ver
                        .requestMatchers(HttpMethod.GET, "/v1/filmes/**").hasAnyRole("USER", "ADMIN")

                        // POST, PUT, DELETE filmes — só ADMIN
                        .requestMatchers(HttpMethod.POST, "/v1/filmes/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/v1/filmes/**").hasRole("ADMIN")

                        // Qualquer outra requisição precisa estar autenticado
                        .anyRequest().authenticated()
                )

                // ===== PROVEDOR DE AUTENTICAÇÃO =====
                // Registra nosso AuthenticationProvider
                .authenticationProvider(authenticationProvider())

                // ===== FILTRO JWT =====
                // Adiciona nosso JwtFilter ANTES do filtro padrão do Spring
                // Assim o JWT é validado antes de qualquer verificação de autenticação
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    // ===== CORS =====
    // Define quais origens, métodos e headers são permitidos
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();

        // Origens permitidas — só esses domínios podem chamar a API
        // Em produção coloca o domínio real do frontend
        config.setAllowedOrigins(List.of(
                "http://localhost:3000",   // React local
                "http://localhost:4200",   // Angular local
                "http://localhost:5173"    // Vite/Vue local
        ));

        // Métodos HTTP permitidos
        config.setAllowedMethods(List.of(
                "GET", "POST", "PUT", "DELETE", "OPTIONS"
        ));

        // Headers permitidos nas requisições
        config.setAllowedHeaders(List.of(
                "Authorization",    // onde vai o JWT
                "Content-Type",     // tipo do corpo da requisição
                "Accept"
        ));

        // Permite enviar cookies e credenciais junto com a requisição
        config.setAllowCredentials(true);

        // Aplica essa configuração para todos os endpoints
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }

    // Ensina o Spring a buscar o usuário pelo email no banco
    // UserDetailsService → interface que o Spring usa para carregar usuário
    @Bean
    public UserDetailsService userDetailsService() {
        return email -> usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException(
                        "Usuário não encontrado: " + email));
    }

    // Junta UserDetailsService + PasswordEncoder
    // DaoAuthenticationProvider → valida email e senha no banco
    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        // Como buscar o usuário
        provider.setUserDetailsService(userDetailsService());
        // Como verificar a senha
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    // BCrypt → algoritmo de criptografia de senha
    // Nunca guardamos senha pura — sempre criptografada
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // AuthenticationManager → usado no AuthService para autenticar login
    // Spring gerencia esse bean automaticamente
    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
}
