package es.safareyes.smartchef.dto.response;

import es.safareyes.smartchef.entity.Dificultad;

// Los datos de la "tarjeta" de una receta: catálogo (endpoint 1) y colecciones (endpoint 12)
public record RecetaTarjetaDto(
        Integer id,
        String nombre,
        Dificultad dificultad,
        Integer tiempo,
        Integer raciones,
        Boolean activa
) {}
