package com.washiner.streamingapi.mapper;

import com.washiner.streamingapi.domain.entity.Usuario;
import com.washiner.streamingapi.dto.response.UsuarioResponse;
import org.mapstruct.Mapper;

// @Mapper(componentModel = "spring") → MapStruct gera a implementação
// e registra como bean do Spring — pode usar @Autowired normalmente
@Mapper(componentModel = "spring")
public interface UsuarioMapper {

    // MapStruct lê os campos de Usuario e preenche UsuarioResponse
    // automaticamente — os nomes batem, ele faz sozinho
    UsuarioResponse toResponse(Usuario usuario);
}