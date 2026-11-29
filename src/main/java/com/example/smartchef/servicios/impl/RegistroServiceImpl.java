package com.example.smartchef.servicios.impl;

import com.example.smartchef.dtos.request.RegistroComidaRequestDto;
import com.example.smartchef.dtos.response.RegistroComidaResponseDto;
import com.example.smartchef.dtos.response.ResumenDiaDto;
import com.example.smartchef.excepciones.ConflictoException;
import com.example.smartchef.excepciones.RecursoNoEncontradoException;
import com.example.smartchef.excepciones.ReglaNegocioException;
import com.example.smartchef.mappers.RegistroComidaMapper;
import com.example.smartchef.modelos.Despensa;
import com.example.smartchef.modelos.Receta;
import com.example.smartchef.modelos.RecetaIngrediente;
import com.example.smartchef.modelos.RegistroComida;
import com.example.smartchef.modelos.Usuario;
import com.example.smartchef.repositorios.DespensaRepository;
import com.example.smartchef.repositorios.RecetaRepository;
import com.example.smartchef.repositorios.RegistroComidaRepository;
import com.example.smartchef.repositorios.UsuarioRepository;
import com.example.smartchef.servicios.RegistroService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class RegistroServiceImpl implements RegistroService {

    private final RegistroComidaRepository registroComidaRepository;
    private final UsuarioRepository usuarioRepository;
    private final RecetaRepository recetaRepository;
    private final DespensaRepository despensaRepository;
    private final RegistroComidaMapper registroComidaMapper;

    @Override
    @Transactional
    public RegistroComidaResponseDto registrar(Integer usuarioId, RegistroComidaRequestDto peticion) {
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el usuario con id " + usuarioId));

        // Con receta, o comida libre con descripción
        Receta receta = null;
        if (peticion.recetaId() != null) {
            receta = recetaRepository.findById(peticion.recetaId())
                    .orElseThrow(() -> new RecursoNoEncontradoException("No existe la receta con id " + peticion.recetaId()));
        } else if (peticion.descripcion() == null || peticion.descripcion().isBlank()) {
            throw new ReglaNegocioException("Indica una receta o, si es una comida libre, una descripción");
        }

        // RN-07: un solo registro por día y momento
        if (registroComidaRepository.existsByUsuarioIdAndFechaAndMomento(usuarioId, peticion.fecha(), peticion.momento())) {
            throw new ConflictoException("Ya tienes un registro el " + peticion.fecha() + " en " + peticion.momento());
        }

        RegistroComida registro = new RegistroComida();
        registro.setUsuario(usuario);
        registro.setReceta(receta);
        registro.setDescripcion(peticion.descripcion());
        registro.setFecha(peticion.fecha());
        registro.setMomento(peticion.momento());
        RegistroComida guardado = registroComidaRepository.save(registro);

        // RN-07: si lo pide y hay receta, se resta de la despensa lo que se ha usado
        if (receta != null && Boolean.TRUE.equals(peticion.descontarDespensa())) {
            descontarDespensa(usuarioId, receta);
        }

        log.info("Registro creado: usuario {}, {} {}", usuarioId, peticion.fecha(), peticion.momento());
        return registroComidaMapper.aResponseDto(guardado);
    }

    @Override
    public List<ResumenDiaDto> semana(Integer usuarioId, LocalDate fecha) {
        if (!usuarioRepository.existsById(usuarioId)) {
            throw new RecursoNoEncontradoException("No existe el usuario con id " + usuarioId);
        }

        // La semana va de lunes a domingo (el lunes lo calcula PostgreSQL con DATE_TRUNC)
        LocalDate lunes = registroComidaRepository.calcularLunes(fecha);
        LocalDate domingo = lunes.plusDays(6);

        return registroComidaRepository.findCaloriasPorDia(usuarioId, lunes, domingo);
    }

    // RN-07: se resta lo que lleva UNA ración de la receta, sin bajar de cero.
    // Si un ingrediente se acaba, se quita de la despensa (igual que el endpoint 9 con cantidad 0)
    private void descontarDespensa(Integer usuarioId, Receta receta) {
        BigDecimal raciones = BigDecimal.valueOf(receta.getRaciones());

        for (RecetaIngrediente linea : receta.getIngredientes()) {
            Despensa despensa = despensaRepository
                    .findByUsuarioIdAndIngredienteId(usuarioId, linea.getIngrediente().getId())
                    .orElse(null);

            if (despensa != null) {
                BigDecimal usado = linea.getCantidad().divide(raciones, 2, RoundingMode.HALF_UP);
                BigDecimal queda = despensa.getCantidad().subtract(usado);

                if (queda.compareTo(BigDecimal.ZERO) > 0) {
                    despensa.setCantidad(queda);
                    despensaRepository.save(despensa);
                } else {
                    despensaRepository.delete(despensa);
                }
            }
        }
    }
}
