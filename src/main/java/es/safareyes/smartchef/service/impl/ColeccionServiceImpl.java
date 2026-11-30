package es.safareyes.smartchef.service.impl;

import es.safareyes.smartchef.dto.response.ColeccionResponseDto;
import es.safareyes.smartchef.exception.ConflictoException;
import es.safareyes.smartchef.exception.RecursoNoEncontradoException;
import es.safareyes.smartchef.mapper.ColeccionMapper;
import es.safareyes.smartchef.entity.Coleccion;
import es.safareyes.smartchef.entity.Receta;
import es.safareyes.smartchef.entity.Usuario;
import es.safareyes.smartchef.repository.ColeccionRepository;
import es.safareyes.smartchef.repository.RecetaRepository;
import es.safareyes.smartchef.repository.UsuarioRepository;
import es.safareyes.smartchef.service.ColeccionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class ColeccionServiceImpl implements ColeccionService {

    private final ColeccionRepository coleccionRepository;
    private final UsuarioRepository usuarioRepository;
    private final RecetaRepository recetaRepository;
    private final ColeccionMapper coleccionMapper;

    @Override
    public List<ColeccionResponseDto> listar(Integer usuarioId) {
        if (!usuarioRepository.existsById(usuarioId)) {
            throw new RecursoNoEncontradoException("No existe el usuario con id " + usuarioId);
        }
        List<Coleccion> colecciones = coleccionRepository.findByUsuarioId(usuarioId);
        return coleccionMapper.aResponseDtoList(colecciones);
    }

    @Override
    @Transactional
    public ColeccionResponseDto guardarReceta(Integer usuarioId, String nombre, Integer recetaId) {
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el usuario con id " + usuarioId));
        Receta receta = recetaRepository.findById(recetaId)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe la receta con id " + recetaId));

        Coleccion coleccion = coleccionRepository.findByUsuarioIdAndNombreIgnoreCase(usuarioId, nombre)
                .orElse(null);

        if (coleccion == null) {
            coleccion = new Coleccion();
            coleccion.setNombre(nombre);
            coleccion.setUsuario(usuario);
            log.info("Colección '{}' creada para el usuario {}", nombre, usuarioId);
        }

        // RN-08: sin recetas repetidas en una colección
        if (coleccion.getRecetas().contains(receta)) {
            throw new ConflictoException("La receta " + recetaId + " ya está en la colección " + nombre);
        }

        coleccion.getRecetas().add(receta);
        Coleccion guardada = coleccionRepository.save(coleccion);

        log.info("Receta {} guardada en la colección '{}' del usuario {}", recetaId, nombre, usuarioId);
        return coleccionMapper.aResponseDto(guardada);
    }
}
