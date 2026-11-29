package com.example.smartchef.servicios;

import com.example.smartchef.dtos.request.RecetaCreacionDto;
import com.example.smartchef.dtos.request.RecetaModificacionDto;
import com.example.smartchef.dtos.response.RecetaDetalleResponseDto;
import com.example.smartchef.modelos.Dificultad;
import com.example.smartchef.repositorios.RecetaCoincidenciaView;
import com.example.smartchef.repositorios.RecetaTarjetaView;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface RecetaService {

    // preferencias null: se usan las del perfil del usuario (RN-03)
    Page<RecetaTarjetaView> listar(String nombre, List<Dificultad> dificultades, Integer tiempoMax,
                                   List<String> preferencias, Integer usuarioId, Pageable pageable);

    RecetaDetalleResponseDto buscarPorId(Integer id);

    // autorId: el chef que la publica (provisional hasta el login de la Fase 4)
    RecetaDetalleResponseDto crear(Integer autorId, RecetaCreacionDto peticion);

    // usuarioId: quien la cambia (RN-10: el autor o un ADMIN)
    RecetaDetalleResponseDto modificar(Integer id, Integer usuarioId, RecetaModificacionDto peticion);

    void retirar(Integer id, Integer usuarioId);

    // ingredientes vacío: se usa la despensa del usuario
    List<RecetaCoincidenciaView> buscarPorIngredientes(Integer usuarioId, List<Integer> ingredientes);
}
