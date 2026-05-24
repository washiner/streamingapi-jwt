package com.washiner.streamingapi.domain.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "refresh_tokens")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RefreshToken {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // O token em si — string única que o usuário vai guardar
    @Column(nullable = false, unique = true)
    private String token;

    // Qual usuário é dono desse refresh token
    // @ManyToOne → muitos tokens podem pertencer a um usuário
    // LAZY → só carrega o usuário do banco quando realmente precisar
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    // Quando esse token expira — 7 dias após o login
    @Column(name = "expira_em", nullable = false)
    private LocalDateTime expiraEm;

    // Se o token foi revogado — false = válido, true = inválido
    // false por padrão — token nasce válido
    @Column(nullable = false)
    private boolean revogado = false;

    @Column(name = "criado_em", nullable = false)
    private LocalDateTime criadoEm;

    @PrePersist
    public void prePersist() {
        criadoEm = LocalDateTime.now();
    }
}
