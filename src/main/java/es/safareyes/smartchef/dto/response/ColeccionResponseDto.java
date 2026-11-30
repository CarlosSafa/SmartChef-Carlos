package es.safareyes.smartchef.dto.response;

import java.util.List;

public record ColeccionResponseDto(
        Integer id,
        String nombre,
        Integer usuarioId,
        List<RecetaTarjetaDto> recetas
) {}