package es.safareyes.smartchef.service;

import es.safareyes.smartchef.dto.request.ListaDesdeRecetaRequestDto;
import es.safareyes.smartchef.dto.response.ListaCompraResponseDto;

public interface ListaCompraService {

    // usuarioId es provisional hasta el login de la Fase 4
    ListaCompraResponseDto anadirDesdeReceta(Integer usuarioId, ListaDesdeRecetaRequestDto peticion);

    ListaCompraResponseDto cerrar(Integer listaId, Integer usuarioId);
}
