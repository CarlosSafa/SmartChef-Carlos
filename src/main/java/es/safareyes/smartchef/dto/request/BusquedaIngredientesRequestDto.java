package es.safareyes.smartchef.dto.request;

import java.util.List;

// Endpoint 7: los ids de los ingredientes que tengo.
// Si la lista llega vacía, se busca con lo que hay en mi despensa.
public record BusquedaIngredientesRequestDto(
        List<Integer> ingredientes
) {}
