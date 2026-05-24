package com.washiner.streamingapi.service;

import com.washiner.streamingapi.domain.entity.Filme;
import com.washiner.streamingapi.dto.request.FilmeRequest;
import com.washiner.streamingapi.dto.response.FilmeResponse;
import com.washiner.streamingapi.exception.FilmeNaoEncontradoException;
import com.washiner.streamingapi.mapper.FilmeMapper;
import com.washiner.streamingapi.repository.FilmeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class FilmeService {

    private final FilmeRepository filmeRepository;
    private final FilmeMapper filmeMapper;

    // ===== LISTAR =====
    // Qualquer usuário autenticado pode listar
    // Retorna só filmes ativos com paginação
    @Transactional(readOnly = true)
    public Page<FilmeResponse> listar(Pageable pageable) {
        return filmeRepository.findByAtivoTrue(pageable)
                // converte cada Filme em FilmeResponse
                .map(filmeMapper::toResponse);
    }

    // ===== BUSCAR POR ID =====
    @Transactional(readOnly = true)
    public FilmeResponse buscarPorId(Long id) {
        return filmeRepository.findById(id)
                .map(filmeMapper::toResponse)
                .orElseThrow(() -> new FilmeNaoEncontradoException(id));
    }

    // ===== BUSCAR POR GÊNERO =====
    @Transactional(readOnly = true)
    public Page<FilmeResponse> buscarPorGenero(String genero, Pageable pageable) {
        return filmeRepository.findByGeneroIgnoreCase(genero, pageable)
                .map(filmeMapper::toResponse);
    }

    // ===== CADASTRAR =====
    // Só ADMIN — controlado pelo SecurityConfig
    @Transactional
    public FilmeResponse cadastrar(FilmeRequest request) {
        // MapStruct converte request em entidade
        Filme filme = filmeMapper.toEntity(request);
        // Salva no banco
        Filme salvo = filmeRepository.save(filme);
        // Converte entidade salva em response e devolve
        return filmeMapper.toResponse(salvo);
    }

    // ===== ATUALIZAR =====
    @Transactional
    public FilmeResponse atualizar(Long id, FilmeRequest request) {
        // Verifica se existe — lança exception se não
        Filme filme = filmeRepository.findById(id)
                .orElseThrow(() -> new FilmeNaoEncontradoException(id));

        // Atualiza os campos manualmente
        // Não usamos MapStruct aqui para não sobrescrever id e criadoEm
        filme.setTitulo(request.titulo());
        filme.setDescricao(request.descricao());
        filme.setGenero(request.genero());
        filme.setAno(request.ano());
        filme.setNota(request.nota());

        // save() com entidade existente → faz UPDATE no banco
        return filmeMapper.toResponse(filmeRepository.save(filme));
    }

    // ===== DELETAR =====
    // Deleção lógica — não remove do banco, só marca como inativo
    // Boa prática: nunca deletar dados em produção
    @Transactional
    public void deletar(Long id) {
        Filme filme = filmeRepository.findById(id)
                .orElseThrow(() -> new FilmeNaoEncontradoException(id));

        // Marca como inativo — não some do banco
        filme.setAtivo(false);
        filmeRepository.save(filme);
    }
}
