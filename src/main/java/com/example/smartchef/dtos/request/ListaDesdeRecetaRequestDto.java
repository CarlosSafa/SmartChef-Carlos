package com.example.smartchef.dtos.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

// Endpoint 10: de qué receta y para cuántas raciones quiero comprar
public record ListaDesdeRecetaRequestDto(
        @NotNull(message = "La receta es obligatoria")
        Integer recetaId,

        @NotNull(message = "El número de raciones es obligatorio")
        @Min(value = 1, message = "Mínimo 1 ración")
        @Max(value = 12, message = "Máximo 12 raciones")
        Integer raciones
) {}
