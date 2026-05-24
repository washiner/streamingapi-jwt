package com.washiner.streamingapi.domain.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "filmes")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Filme {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String titulo;

    // TEXT no banco — sem limite de tamanho
    // columnDefinition força o tipo exato da coluna
    @Column(columnDefinition = "TEXT")
    private String descricao;

    @Column(nullable = false, length = 50)
    private String genero;

    @Column(nullable = false)
    private Integer ano;

    // DECIMAL(3,1) no banco — ex: 8.5, 10.0, 7.3
    // precision=3 → 3 dígitos no total
    // scale=1 → 1 dígito depois da vírgula
    @Column(nullable = false, precision = 3, scale = 1)
    private BigDecimal nota;

    // @Builder.Default → garante que o Builder do Lombok
    // respeita o valor padrão true
    @Builder.Default
    @Column(nullable = false)
    private boolean ativo = true;

    @Column(name = "criado_em", nullable = false)
    private LocalDateTime criadoEm;

    @PrePersist
    public void prePersist() {
        criadoEm = LocalDateTime.now();
    }
}
