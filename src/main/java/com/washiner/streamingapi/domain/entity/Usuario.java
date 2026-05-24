package com.washiner.streamingapi.domain.entity;

import com.washiner.streamingapi.domain.enums.Role;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

// @Entity → diz ao JPA que essa classe representa uma tabela no banco
@Entity

// @Table → especifica o nome exato da tabela no banco
@Table(name = "usuarios")

// Lombok — gera getters, setters, construtores automaticamente
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder

// UserDetails → interface do Spring Security
// Ao implementar ela, o Spring sabe que essa classe representa um usuário autenticável
public class Usuario implements UserDetails {

    @Id
    // IDENTITY → deixa o banco gerar o id (BIGSERIAL que criamos no Flyway)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // @Column → mapeia o campo para a coluna exata da tabela
    @Column(nullable = false, length = 100)
    private String nome;

    @Column(nullable = false, unique = true, length = 150)
    private String email;

    // Vai guardar a senha já criptografada — nunca a senha pura
    @Column(nullable = false)
    private String senha;

    // @Enumerated(STRING) → guarda "USER" ou "ADMIN" no banco
    // Nunca usar ORDINAL — guarda 0 ou 1, muda a ordem do enum e quebra tudo
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    @Column(name = "criado_em", nullable = false)
    private LocalDateTime criadoEm;

    // ===== MÉTODOS DO UserDetails =====
    // O Spring Security chama esses métodos para saber as permissões do usuário

    // Retorna as permissões do usuário — aqui é a Role dele
    // SimpleGrantedAuthority → transforma a Role em algo que o Spring entende
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + role.name()));
    }

    // O Spring Security usa getUsername() para identificar o usuário
    // No nosso caso o identificador é o email
    @Override
    public String getUsername() {
        return email;
    }

    // O Spring Security usa getPassword() para validar a senha
    // Retorna o campo senha — que vai estar criptografado
    @Override
    public String getPassword() {
        return senha;
    }

    // Os 3 métodos abaixo controlam o estado da conta
    // true → conta ativa e válida
    // Por simplicidade deixamos sempre true — em produção você implementa lógica real
    @Override
    public boolean isAccountNonExpired() { return true; }

    @Override
    public boolean isAccountNonLocked() { return true; }

    @Override
    public boolean isCredentialsNonExpired() { return true; }

    // Se false → usuário desativado não consegue logar
    // Por simplicidade sempre true — em produção você adiciona campo "ativo" na tabela
    @Override
    public boolean isEnabled() { return true; }

    // @PrePersist → executa esse método automaticamente ANTES de salvar no banco
    // Garante que criado_em sempre vai ter valor sem precisar setar manualmente
    @PrePersist
    public void prePersist() {
        criadoEm = LocalDateTime.now();
    }
}