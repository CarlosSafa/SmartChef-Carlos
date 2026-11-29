package com.example.smartchef.dtos.response;

import com.example.smartchef.modelos.Momento;

import java.time.LocalDate;

public record RegistroComidaResponseDto(
        Integer id,
        Integer usuarioId,
        Integer recetaId,
        String recetaNombre,
        Boolean recetaActiva,    // RN-09: false si la receta está retirada (null si es comida libre)
        String descripcion,
        LocalDate fecha,
        Momento momento
) {}
