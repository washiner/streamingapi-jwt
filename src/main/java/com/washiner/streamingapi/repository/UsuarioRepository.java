package com.washiner.streamingapi.repository;

import com.washiner.streamingapi.domain.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

// JpaRepository<Usuario, Long>
// → Usuario = entidade que gerencia
// → Long = tipo do id dessa entidade
@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    // Spring gera o SQL automaticamente pelo nome do método
    // findBy + Email → SELECT * FROM usuarios WHERE email = ?
    Optional<Usuario> findByEmail(String email);

    // Verifica se já existe um usuário com esse email
    // Usado no cadastro para evitar duplicatas
    boolean existsByEmail(String email);
}
