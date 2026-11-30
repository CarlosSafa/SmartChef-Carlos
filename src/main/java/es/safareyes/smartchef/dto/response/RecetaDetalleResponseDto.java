package es.safareyes.smartchef.dto.response;

import es.safareyes.smartchef.entity.Dificultad;

import java.math.BigDecimal;
import java.util.List;

public record RecetaDetalleResponseDto(
        Integer id,
        String nombre,
        String descripcion,
        Dificultad dificultad,
        Integer tiempo,
        Integer raciones,
        Boolean activa,          // RN-09: false si la receta está retirada
        BigDecimal costePorRacion,
        BigDecimal caloriasPorRacion,
        List<String> preferencias,   // RN-02: VEGETARIANO, SIN_GLUTEN, RAPIDO, ECONOMICO (calculadas)
        List<RecetaIngredienteResponseDto> ingredientes,
        List<PasoResponseDto> pasos
) {}