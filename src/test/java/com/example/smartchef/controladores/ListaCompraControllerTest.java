package com.example.smartchef.controladores;

import com.example.smartchef.dtos.response.ListaCompraResponseDto;
import com.example.smartchef.excepciones.AccesoDenegadoException;
import com.example.smartchef.excepciones.ConflictoException;
import com.example.smartchef.modelos.EstadoLista;
import com.example.smartchef.servicios.ListaCompraService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Prueba los endpoints 10 y 11 llamando a su URL, como hace Postman
@WebMvcTest(ListaCompraController.class)
class ListaCompraControllerTest {

    @Autowired private MockMvc mockMvc;
    @MockitoBean private ListaCompraService listaCompraService;

    private final ListaCompraResponseDto abierta = new ListaCompraResponseDto(
            1, 5, EstadoLista.ABIERTA, LocalDateTime.now(), null, List.of());

    @Test
    @DisplayName("Endpoint 10 · POST /api/v1/listas-compra/desde-receta?usuarioId=5 → 200 con la lista abierta")
    void endpoint10_anadirDesdeReceta() throws Exception {
        given(listaCompraService.anadirDesdeReceta(eq(5), any())).willReturn(abierta);

        mockMvc.perform(post("/api/v1/listas-compra/desde-receta").param("usuarioId", "5")
                        .contentType(MediaType.APPLICATION_JSON).content("{ \"recetaId\": 1, \"raciones\": 2 }"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("ABIERTA"));
    }

    @Test
    @DisplayName("Endpoint 10 · POST /api/v1/listas-compra/desde-receta con 20 raciones → 400 indicando el campo")
    void endpoint10_racionesNoValidas() throws Exception {
        mockMvc.perform(post("/api/v1/listas-compra/desde-receta").param("usuarioId", "5")
                        .contentType(MediaType.APPLICATION_JSON).content("{ \"recetaId\": 1, \"raciones\": 20 }"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.raciones").exists());
    }

    @Test
    @DisplayName("Endpoint 11 · PATCH /api/v1/listas-compra/1/cerrar?usuarioId=5 → 200 con la lista CERRADA")
    void endpoint11_cerrar() throws Exception {
        ListaCompraResponseDto cerrada = new ListaCompraResponseDto(
                1, 5, EstadoLista.CERRADA, LocalDateTime.now(), LocalDateTime.now(), List.of());
        given(listaCompraService.cerrar(1, 5)).willReturn(cerrada);

        mockMvc.perform(patch("/api/v1/listas-compra/1/cerrar").param("usuarioId", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("CERRADA"));
    }

    @Test
    @DisplayName("Endpoint 11 · PATCH /api/v1/listas-compra/3/cerrar?usuarioId=5 (lista de otra persona) → 403")
    void endpoint11_listaDeOtro() throws Exception {
        given(listaCompraService.cerrar(3, 5)).willThrow(new AccesoDenegadoException("Solo puedes cerrar tus propias listas"));

        mockMvc.perform(patch("/api/v1/listas-compra/3/cerrar").param("usuarioId", "5"))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Endpoint 11 · PATCH /api/v1/listas-compra/2/cerrar?usuarioId=5 (ya cerrada) → 409")
    void endpoint11_yaCerrada() throws Exception {
        given(listaCompraService.cerrar(2, 5)).willThrow(new ConflictoException("La lista 2 ya está cerrada"));

        mockMvc.perform(patch("/api/v1/listas-compra/2/cerrar").param("usuarioId", "5"))
                .andExpect(status().isConflict());
    }
}
