package es.safareyes.smartchef.dto.response;

import es.safareyes.smartchef.entity.EstadoLista;

import java.time.LocalDateTime;
import java.util.List;

public record ListaCompraResponseDto(
        Integer id,
        Integer usuarioId,
        EstadoLista estado,
        LocalDateTime creadaEn,
        LocalDateTime cerradaEn,
        List<LineaListaCompraResponseDto> lineas
) {}
