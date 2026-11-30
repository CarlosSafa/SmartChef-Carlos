package es.safareyes.smartchef.dto.response;

import es.safareyes.smartchef.entity.Categoria;
import es.safareyes.smartchef.entity.UnidadMedida;

import java.math.BigDecimal;

public record IngredienteResponseDto(
        Integer id,
        String nombre,
        UnidadMedida unidadMedida,
        Categoria categoria,
        BigDecimal calorias,
        BigDecimal precio
) {}
