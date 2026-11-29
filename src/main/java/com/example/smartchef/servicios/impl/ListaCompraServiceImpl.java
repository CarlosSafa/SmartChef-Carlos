package com.example.smartchef.servicios.impl;

import com.example.smartchef.dtos.request.ListaDesdeRecetaRequestDto;
import com.example.smartchef.dtos.response.ListaCompraResponseDto;
import com.example.smartchef.excepciones.AccesoDenegadoException;
import com.example.smartchef.excepciones.ConflictoException;
import com.example.smartchef.excepciones.RecursoNoEncontradoException;
import com.example.smartchef.mappers.ListaCompraMapper;
import com.example.smartchef.modelos.*;
import com.example.smartchef.repositorios.*;
import com.example.smartchef.servicios.ListaCompraService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class ListaCompraServiceImpl implements ListaCompraService {

    private final ListaCompraRepository listaCompraRepository;
    private final LineaListaCompraRepository lineaRepository;
    private final RecetaRepository recetaRepository;
    private final UsuarioRepository usuarioRepository;
    private final DespensaRepository despensaRepository;
    private final ListaCompraMapper listaCompraMapper;

    @Override
    @Transactional
    public ListaCompraResponseDto anadirDesdeReceta(Integer usuarioId, ListaDesdeRecetaRequestDto peticion) {
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el usuario con id " + usuarioId));
        Receta receta = recetaRepository.findById(peticion.recetaId())
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe la receta con id " + peticion.recetaId()));

        // RN-05: solo una lista abierta por persona. Si ya tiene una se usa esa; si no, se crea
        ListaCompra lista = listaCompraRepository.findByUsuarioIdAndEstado(usuarioId, EstadoLista.ABIERTA)
                .orElse(null);
        if (lista == null) {
            lista = listaCompraRepository.save(ListaCompra.builder().usuario(usuario).build());
        }

        BigDecimal racionesPedidas = BigDecimal.valueOf(peticion.raciones());
        BigDecimal racionesReceta = BigDecimal.valueOf(receta.getRaciones());

        for (RecetaIngrediente recetaIngrediente : receta.getIngredientes()) {
            Integer ingredienteId = recetaIngrediente.getIngrediente().getId();

            // RN-05: cantidad escalada a las raciones pedidas, menos lo que ya hay en la despensa
            BigDecimal necesito = recetaIngrediente.getCantidad().multiply(racionesPedidas)
                    .divide(racionesReceta, 2, RoundingMode.HALF_UP);
            BigDecimal tengo = despensaRepository.cantidadEnDespensa(usuarioId, ingredienteId);
            BigDecimal falta = necesito.subtract(tengo);

            // Solo se añade lo que falta. Si el ingrediente ya está en la lista, se suma a esa línea
            if (falta.compareTo(BigDecimal.ZERO) > 0) {
                LineaListaCompra linea = lineaRepository.findByListaIdAndIngredienteId(lista.getId(), ingredienteId)
                        .orElse(LineaListaCompra.builder()
                                .lista(lista).ingrediente(recetaIngrediente.getIngrediente())
                                .cantidad(BigDecimal.ZERO)
                                .build());
                linea.setCantidad(linea.getCantidad().add(falta));
                lineaRepository.save(linea);
            }
        }

        log.info("Receta {} añadida a la lista de la compra {} del usuario {}", receta.getId(), lista.getId(), usuarioId);
        return listaCompraMapper.aResponseDto(lista, lineaRepository.findByListaId(lista.getId()));
    }

    @Override
    @Transactional
    public ListaCompraResponseDto cerrar(Integer listaId, Integer usuarioId) {
        ListaCompra lista = listaCompraRepository.findById(listaId)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe la lista con id " + listaId));

        if (!lista.getUsuario().getId().equals(usuarioId)) {
            throw new AccesoDenegadoException("Solo puedes cerrar tus propias listas");
        }
        if (lista.getEstado() == EstadoLista.CERRADA) {
            throw new ConflictoException("La lista " + listaId + " ya está cerrada");
        }

        // RN-06: lo comprado se suma a la despensa (si no estaba, se añade)
        for (LineaListaCompra linea : lineaRepository.findByListaIdAndCompradaTrue(listaId)) {
            Despensa despensa = despensaRepository
                    .findByUsuarioIdAndIngredienteId(usuarioId, linea.getIngrediente().getId())
                    .orElse(Despensa.builder()
                            .usuario(lista.getUsuario()).ingrediente(linea.getIngrediente())
                            .cantidad(BigDecimal.ZERO)
                            .build());
            despensa.setCantidad(despensa.getCantidad().add(linea.getCantidad()));
            despensaRepository.save(despensa);
        }

        lista.setEstado(EstadoLista.CERRADA);
        lista.setCerradaEn(LocalDateTime.now());
        listaCompraRepository.save(lista);

        log.info("Lista de la compra {} cerrada por el usuario {}", listaId, usuarioId);
        return listaCompraMapper.aResponseDto(lista, lineaRepository.findByListaId(listaId));
    }
}
