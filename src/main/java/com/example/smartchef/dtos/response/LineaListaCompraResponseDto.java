package com.example.smartchef.dtos.response;

import com.example.smartchef.modelos.UnidadMedida;

import java.math.BigDecimal;

public record LineaListaCompraResponseDto(
        Integer ingredienteId,
        String ingredienteNombre,
        BigDecimal cantidad,
        UnidadMedida unidadMedida,
        Boolean comprada
) {}
