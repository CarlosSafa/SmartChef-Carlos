package com.example.smartchef.dtos.response;

import com.example.smartchef.modelos.EstadoLista;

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
