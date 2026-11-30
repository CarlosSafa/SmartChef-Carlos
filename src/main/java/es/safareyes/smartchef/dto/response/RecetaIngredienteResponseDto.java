package es.safareyes.smartchef.dto.response;

import es.safareyes.smartchef.entity.UnidadMedida;

import java.math.BigDecimal;

// Un ingrediente dentro del detalle de una receta
public record RecetaIngredienteResponseDto(
        Integer ingredienteId,
        String nombreIngrediente,
        BigDecimal cantidad,
        UnidadMedida unidadMedida
) {}
