package com.washiner.streamingapi.repository;

import com.washiner.streamingapi.domain.entity.Filme;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

@Repository
public interface FilmeRepository extends JpaRepository<Filme, Long> {

    // Busca filmes ativos com paginação
    // ativo = true → só filmes disponíveis
    Page<Filme> findByAtivoTrue(Pageable pageable);

    // Busca filmes por gênero com paginação
    Page<Filme> findByGeneroIgnoreCase(String genero, Pageable pageable);
}
