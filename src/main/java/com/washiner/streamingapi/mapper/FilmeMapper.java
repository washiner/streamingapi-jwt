package com.washiner.streamingapi.mapper;

import com.washiner.streamingapi.domain.entity.Filme;
import com.washiner.streamingapi.dto.request.FilmeRequest;
import com.washiner.streamingapi.dto.response.FilmeResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface FilmeMapper {

    // Converte entidade para response — direto, nomes batem
    FilmeResponse toResponse(Filme filme);

    // Converte request para entidade
    // id e criadoEm não vêm do request — MapStruct ignora
    // ativo não vem do request — o padrão é true (definido na entidade)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "criadoEm", ignore = true)
    @Mapping(target = "ativo", ignore = true)
    Filme toEntity(FilmeRequest request);
}
