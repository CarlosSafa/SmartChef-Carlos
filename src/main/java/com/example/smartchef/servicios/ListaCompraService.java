package com.example.smartchef.servicios;

import com.example.smartchef.dtos.request.ListaDesdeRecetaRequestDto;
import com.example.smartchef.dtos.response.ListaCompraResponseDto;

public interface ListaCompraService {

    // usuarioId es provisional hasta el login de la Fase 4
    ListaCompraResponseDto anadirDesdeReceta(Integer usuarioId, ListaDesdeRecetaRequestDto peticion);

    ListaCompraResponseDto cerrar(Integer listaId, Integer usuarioId);
}
