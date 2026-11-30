package es.safareyes.smartchef.dto.response;

import es.safareyes.smartchef.entity.UnidadMedida;

import java.math.BigDecimal;

public record LineaListaCompraResponseDto(
        Integer ingredienteId,
        String ingredienteNombre,
        BigDecimal cantidad,
        UnidadMedida unidadMedida,
        Boolean comprada
) {}
