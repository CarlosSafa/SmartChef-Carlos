package com.example.smartchef.servicios;

import com.example.smartchef.dtos.request.ListaDesdeRecetaRequestDto;
import com.example.smartchef.mappers.ListaCompraMapper;
import com.example.smartchef.modelos.*;
import com.example.smartchef.repositorios.*;
import com.example.smartchef.servicios.impl.ListaCompraServiceImpl;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.times;

// Reglas de negocio de la lista de la compra (RN-05 y RN-06), sin base de datos
@ExtendWith(MockitoExtension.class)
class ListaCompraServiceTest {

    @Mock private ListaCompraRepository listaCompraRepository;
    @Mock private LineaListaCompraRepository lineaRepository;
    @Mock private RecetaRepository recetaRepository;
    @Mock private UsuarioRepository usuarioRepository;
    @Mock private DespensaRepository despensaRepository;
    @Mock private ListaCompraMapper listaCompraMapper;

    @InjectMocks private ListaCompraServiceImpl listaCompraService;

    private final Usuario julian = Usuario.builder().id(5).rol(Rol.USUARIO).build();
    private final Ingrediente huevo = Ingrediente.builder().id(1).nombre("Huevo").build();
    private final Ingrediente patata = Ingrediente.builder().id(2).nombre("Patata").build();

    @Test
    @DisplayName("RN-05 · Escala a las raciones, resta la despensa y suma a la línea que ya estaba en la lista abierta")
    void anadeSoloLoQueFalta() {
        // Tortilla para 4 raciones: 4 huevos y 400 g de patata
        Receta tortilla = Receta.builder().id(1).nombre("Tortilla").raciones(4).build();
        tortilla.getIngredientes().add(RecetaIngrediente.builder().ingrediente(huevo).cantidad(new BigDecimal("4")).build());
        tortilla.getIngredientes().add(RecetaIngrediente.builder().ingrediente(patata).cantidad(new BigDecimal("400")).build());

        // Ya tiene una lista abierta con 2 huevos
        ListaCompra lista = ListaCompra.builder().id(1).usuario(julian).build();
        LineaListaCompra lineaHuevo = LineaListaCompra.builder().lista(lista).ingrediente(huevo).cantidad(new BigDecimal("2")).build();

        given(usuarioRepository.findById(5)).willReturn(Optional.of(julian));
        given(recetaRepository.findById(1)).willReturn(Optional.of(tortilla));
        given(listaCompraRepository.findByUsuarioIdAndEstado(5, EstadoLista.ABIERTA)).willReturn(Optional.of(lista));
        given(despensaRepository.cantidadEnDespensa(5, 1)).willReturn(new BigDecimal("1"));   // tiene 1 huevo
        given(despensaRepository.cantidadEnDespensa(5, 2)).willReturn(new BigDecimal("500")); // y patatas de sobra
        given(lineaRepository.findByListaIdAndIngredienteId(1, 1)).willReturn(Optional.of(lineaHuevo));

        // Para 2 raciones: necesita 2 huevos, tiene 1 → falta 1. Patata: necesita 200 g, tiene 500 → no falta
        listaCompraService.anadirDesdeReceta(5, new ListaDesdeRecetaRequestDto(1, 2));

        assertThat(lineaHuevo.getCantidad()).isEqualByComparingTo("3"); // los 2 que había + 1
        then(lineaRepository).should(times(1)).save(any());             // la patata no se añade
        then(listaCompraRepository).should(times(0)).save(any());       // no se crea otra lista
    }

    @Test
    @DisplayName("RN-06 · Al cerrar, lo comprado se suma a la despensa y la lista queda CERRADA")
    void cerrarPasaLoCompradoALaDespensa() {
        ListaCompra lista = ListaCompra.builder().id(1).usuario(julian).build();
        LineaListaCompra comprada = LineaListaCompra.builder()
                .lista(lista).ingrediente(huevo).cantidad(new BigDecimal("6")).comprada(true).build();
        Despensa enCasa = Despensa.builder().usuario(julian).ingrediente(huevo).cantidad(new BigDecimal("2")).build();

        given(listaCompraRepository.findById(1)).willReturn(Optional.of(lista));
        given(lineaRepository.findByListaIdAndCompradaTrue(1)).willReturn(List.of(comprada));
        given(despensaRepository.findByUsuarioIdAndIngredienteId(5, 1)).willReturn(Optional.of(enCasa));

        listaCompraService.cerrar(1, 5);

        assertThat(enCasa.getCantidad()).isEqualByComparingTo("8"); // 2 que tenía + 6 comprados
        assertThat(lista.getEstado()).isEqualTo(EstadoLista.CERRADA);
        assertThat(lista.getCerradaEn()).isNotNull();
    }
}
