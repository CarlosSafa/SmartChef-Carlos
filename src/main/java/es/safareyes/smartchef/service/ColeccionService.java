package es.safareyes.smartchef.service;

import es.safareyes.smartchef.dto.response.ColeccionResponseDto;

import java.util.List;

public interface ColeccionService {

    List<ColeccionResponseDto> listar(Integer usuarioId);

    ColeccionResponseDto guardarReceta(Integer usuarioId, String nombre, Integer recetaId);
}
