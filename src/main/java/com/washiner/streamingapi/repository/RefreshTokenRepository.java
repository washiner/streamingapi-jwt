package com.washiner.streamingapi.repository;

import com.washiner.streamingapi.domain.entity.RefreshToken;
import com.washiner.streamingapi.domain.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {

    // Busca o token pelo valor — usado na renovação do JWT
    Optional<RefreshToken> findByToken(String token);

    // @Modifying → avisa o Spring que essa query altera dados
    // @Query → quando o nome do método não é suficiente, escrevemos o JPQL
    // Marca todos os tokens de um usuário como revogados — usado no logout
    @Modifying
    @Query("UPDATE RefreshToken r SET r.revogado = true WHERE r.usuario = :usuario")
    void revogarTodosPorUsuario(Usuario usuario);
}
