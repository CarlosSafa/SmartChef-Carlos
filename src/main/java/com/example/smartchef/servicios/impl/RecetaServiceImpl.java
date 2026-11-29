package com.example.smartchef.servicios.impl;

import com.example.smartchef.dtos.request.RecetaCreacionDto;
import com.example.smartchef.dtos.request.RecetaIngredienteRequestDto;
import com.example.smartchef.dtos.request.RecetaModificacionDto;
import com.example.smartchef.dtos.response.RecetaDetalleResponseDto;
import com.example.smartchef.dtos.response.RecetaTarjetaDto;
import com.example.smartchef.excepciones.AccesoDenegadoException;
import com.example.smartchef.excepciones.RecursoNoEncontradoException;
import com.example.smartchef.excepciones.ReglaNegocioException;
import com.example.smartchef.mappers.RecetaMapper;
import com.example.smartchef.modelos.Dificultad;
import com.example.smartchef.modelos.Ingrediente;
import com.example.smartchef.modelos.Paso;
import com.example.smartchef.modelos.Receta;
import com.example.smartchef.modelos.RecetaIngrediente;
import com.example.smartchef.modelos.Rol;
import com.example.smartchef.modelos.Usuario;
import com.example.smartchef.repositorios.DespensaRepository;
import com.example.smartchef.repositorios.IngredienteRepository;
import com.example.smartchef.repositorios.RecetaCoincidenciaView;
import com.example.smartchef.repositorios.RecetaRepository;
import com.example.smartchef.repositorios.RecetaSpecifications;
import com.example.smartchef.repositorios.UsuarioRepository;
import com.example.smartchef.servicios.RecetaService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class RecetaServiceImpl implements RecetaService {

    private final RecetaRepository recetaRepository;
    private final IngredienteRepository ingredienteRepository;
    private final UsuarioRepository usuarioRepository;
    private final DespensaRepository despensaRepository;
    private final RecetaMapper recetaMapper;

    @Override
    public Page<RecetaTarjetaDto> listar(String nombre, List<Dificultad> dificultades, Integer tiempoMax,
                                          List<String> preferencias, Integer usuarioId, Pageable pageable) {
        // RN-03: si la búsqueda no indica preferencias, se usan las guardadas en el perfil del usuario
        if (preferencias == null) {
            preferencias = usuarioRepository.findNombresPreferencias(usuarioId);
        }

        // RN-03: las recetas que no cumplen una preferencia se quitan del resultado
        List<Integer> recetasQuitadas = new ArrayList<>();
        if (preferencias.contains("VEGETARIANO")) {
            recetasQuitadas.addAll(recetaRepository.findRecetasQueNoCumplen("VEGETARIANO"));
        }
        if (preferencias.contains("SIN_GLUTEN")) {
            recetasQuitadas.addAll(recetaRepository.findRecetasQueNoCumplen("SIN_GLUTEN"));
        }
        if (preferencias.contains("ECONOMICO")) {
            recetasQuitadas.addAll(recetaRepository.findRecetasCaras());
        }

        Specification<Receta> filtro = RecetaSpecifications.conFiltros(nombre, dificultades, tiempoMax,
                preferencias.contains("RAPIDO"), recetasQuitadas);
        return recetaRepository.findAll(filtro, pageable).map(recetaMapper::aTarjeta);
    }

    @Override
    public RecetaDetalleResponseDto buscarPorId(Integer id) {
        Receta receta = recetaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe la receta con id " + id));

        // RN-02: calorías y coste por ración salen de los ingredientes (las sumas las hace la base de datos)
        BigDecimal raciones = BigDecimal.valueOf(receta.getRaciones());
        BigDecimal caloriasPorRacion = recetaRepository.sumarCalorias(id).divide(raciones, 2, RoundingMode.HALF_UP);
        BigDecimal costePorRacion = recetaRepository.sumarCoste(id).divide(raciones, 2, RoundingMode.HALF_UP);

        // RN-02: las preferencias se calculan, no se guardan a mano
        List<String> preferencias = new ArrayList<>();
        if (!recetaRepository.findRecetasQueNoCumplen("VEGETARIANO").contains(id)) {
            preferencias.add("VEGETARIANO");
        }
        if (!recetaRepository.findRecetasQueNoCumplen("SIN_GLUTEN").contains(id)) {
            preferencias.add("SIN_GLUTEN");
        }
        if (receta.getTiempo() <= 30) {
            preferencias.add("RAPIDO");
        }
        if (costePorRacion.compareTo(new BigDecimal("2.50")) <= 0) {
            preferencias.add("ECONOMICO");
        }

        return recetaMapper.aDetalleCompleto(receta, costePorRacion, caloriasPorRacion, preferencias);
    }
    @Override
    @Transactional
    public RecetaDetalleResponseDto crear(Integer autorId, RecetaCreacionDto peticion) {
        // RN-01: los pasos van numerados 1, 2, 3... sin huecos
        for (int i = 0; i < peticion.pasos().size(); i++) {
            int numeroEsperado = i + 1;
            if (peticion.pasos().get(i).numero() != numeroEsperado) {
                throw new ReglaNegocioException("Los pasos deben ir numerados 1, 2, 3... sin huecos");
            }
        }

        // No se puede repetir un ingrediente en la misma receta
        List<Integer> idsVistos = new ArrayList<>();
        for (RecetaIngredienteRequestDto linea : peticion.ingredientes()) {
            if (idsVistos.contains(linea.ingredienteId())) {
                throw new ReglaNegocioException("El ingrediente " + linea.ingredienteId() + " está repetido");
            }
            idsVistos.add(linea.ingredienteId());
        }

        Usuario autor = usuarioRepository.findById(autorId)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el usuario con id " + autorId));

        // Crear la receta con sus pasos
        Receta receta = recetaMapper.aEntidad(peticion);
        receta.setAutor(autor);
        for (Paso paso : receta.getPasos()) {
            paso.setReceta(receta);
        }
        Receta guardada = recetaRepository.save(receta);

        // Añadir los ingredientes con su cantidad
        for (RecetaIngredienteRequestDto linea : peticion.ingredientes()) {
            Ingrediente ingrediente = ingredienteRepository.findById(linea.ingredienteId())
                    .orElseThrow(() -> new RecursoNoEncontradoException("No existe el ingrediente con id " + linea.ingredienteId()));

            RecetaIngrediente recetaIngrediente = new RecetaIngrediente();
            recetaIngrediente.setReceta(guardada);
            recetaIngrediente.setIngrediente(ingrediente);
            recetaIngrediente.setCantidad(linea.cantidad());
            guardada.getIngredientes().add(recetaIngrediente);
        }

        log.info("Receta creada: id={}, nombre={}", guardada.getId(), guardada.getNombre());
        return buscarPorId(guardada.getId());
    }

    @Override
    @Transactional
    public RecetaDetalleResponseDto modificar(Integer id, Integer usuarioId, RecetaModificacionDto peticion) {
        Receta receta = buscarRecetaConPermiso(id, usuarioId);

        recetaMapper.actualizar(receta, peticion);
        recetaRepository.save(receta);

        log.info("Receta modificada: id={}, por el usuario {}", id, usuarioId);
        return buscarPorId(id);
    }

    @Override
    @Transactional
    public void retirar(Integer id, Integer usuarioId) {
        Receta receta = buscarRecetaConPermiso(id, usuarioId);

        // RN-09: la receta no se borra de la base de datos, solo se marca como retirada
        receta.setActiva(false);
        recetaRepository.save(receta);

        log.info("Receta retirada: id={}, por el usuario {}", id, usuarioId);
    }

    // RN-10: solo el autor de la receta o un ADMIN pueden modificarla o retirarla
    private Receta buscarRecetaConPermiso(Integer id, Integer usuarioId) {
        Receta receta = recetaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe la receta con id " + id));
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el usuario con id " + usuarioId));

        boolean esAutor = receta.getAutor().getId().equals(usuario.getId());
        boolean esAdmin = usuario.getRol() == Rol.ADMIN;
        if (!esAutor && !esAdmin) {
            throw new AccesoDenegadoException("Solo el autor de la receta o un administrador pueden cambiarla");
        }
        return receta;
    }

    @Override
    public List<RecetaCoincidenciaView> buscarPorIngredientes(Integer usuarioId, List<Integer> ingredientes) {
        // Si no manda ingredientes, se busca con su despensa (RN-04: lo caducado no cuenta)
        List<Integer> tengo = ingredientes;
        if (tengo == null || tengo.isEmpty()) {
            tengo = despensaRepository.findIngredientesSinCaducar(usuarioId);
        }

        // Sin ningún ingrediente no hay nada que proponer
        if (tengo.isEmpty()) {
            return List.of();
        }
        return recetaRepository.buscarPorIngredientes(tengo);
    }
}
