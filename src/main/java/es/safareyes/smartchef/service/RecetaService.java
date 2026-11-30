package es.safareyes.smartchef.service;

import es.safareyes.smartchef.dto.request.RecetaCreacionDto;
import es.safareyes.smartchef.dto.request.RecetaModificacionDto;
import es.safareyes.smartchef.dto.response.RecetaDetalleResponseDto;
import es.safareyes.smartchef.dto.response.RecetaTarjetaDto;
import es.safareyes.smartchef.entity.Dificultad;
import es.safareyes.smartchef.repository.RecetaCoincidenciaView;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface RecetaService {

    // preferencias null: se usan las del perfil del usuario (RN-03)
    Page<RecetaTarjetaDto> listar(String nombre, List<Dificultad> dificultades, Integer tiempoMax,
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
