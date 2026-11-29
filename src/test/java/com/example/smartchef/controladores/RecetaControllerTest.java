package com.example.smartchef.controladores;

import com.example.smartchef.dtos.response.RecetaDetalleResponseDto;
import com.example.smartchef.excepciones.AccesoDenegadoException;
import com.example.smartchef.excepciones.RecursoNoEncontradoException;
import com.example.smartchef.excepciones.ReglaNegocioException;
import com.example.smartchef.modelos.Dificultad;
import com.example.smartchef.repositorios.RecetaCoincidenciaView;
import com.example.smartchef.repositorios.RecetaTarjetaView;
import com.example.smartchef.servicios.RecetaService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.BDDMockito.willThrow;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Prueba los endpoints 1 a 5 y el 7 llamando a su URL, como hace Postman
@WebMvcTest(RecetaController.class)
class RecetaControllerTest {

    @Autowired private MockMvc mockMvc;
    @MockitoBean private RecetaService recetaService;

    private final RecetaDetalleResponseDto tortilla = new RecetaDetalleResponseDto(
            1, "Tortilla", "La de toda la vida", Dificultad.FACIL, 25, 4, true,
            new BigDecimal("0.63"), new BigDecimal("205.00"), List.of("RAPIDO", "ECONOMICO"), List.of(), List.of());

    private final String recetaJson = """
            {
              "nombre": "Tortilla", "descripcion": "La de toda la vida",
              "dificultad": "FACIL", "tiempo": 25, "raciones": 4,
              "ingredientes": [ { "ingredienteId": 1, "cantidad": 6 } ],
              "pasos": [ { "numero": 1, "descripcion": "Batir los huevos" } ]
            }
            """;

    @Test
    @DisplayName("Endpoint 1 · GET /api/v1/recetas?nombre=tort → 200 con la página de recetas")
    void endpoint1_catalogo() throws Exception {
        // Una tarjeta de receta de ejemplo (la proyección es una interfaz: aquí la rellenamos a mano)
        RecetaTarjetaView tarjeta = new RecetaTarjetaView() {
            public Integer getId() { return 1; }
            public String getNombre() { return "Tortilla"; }
            public Dificultad getDificultad() { return Dificultad.FACIL; }
            public Integer getTiempo() { return 25; }
            public Integer getRaciones() { return 4; }
        };
        given(recetaService.listar(any(), any(), any(), any(), any(), any())).willReturn(new PageImpl<>(List.of(tarjeta)));

        mockMvc.perform(get("/api/v1/recetas").param("nombre", "tort"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].nombre").value("Tortilla"));
    }

    @Test
    @DisplayName("Endpoint 2 · GET /api/v1/recetas/1 → 200 con coste y calorías por ración")
    void endpoint2_detalle() throws Exception {
        given(recetaService.buscarPorId(1)).willReturn(tortilla);

        mockMvc.perform(get("/api/v1/recetas/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.costePorRacion").value(0.63))
                .andExpect(jsonPath("$.caloriasPorRacion").value(205.00));
    }

    @Test
    @DisplayName("Endpoint 2 · GET /api/v1/recetas/99 → 404 si no existe")
    void endpoint2_noExiste() throws Exception {
        given(recetaService.buscarPorId(99)).willThrow(new RecursoNoEncontradoException("No existe la receta con id 99"));

        mockMvc.perform(get("/api/v1/recetas/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("No existe la receta con id 99"));
    }

    @Test
    @DisplayName("Endpoint 3 · POST /api/v1/recetas?usuarioId=2 → 201 con cabecera Location")
    void endpoint3_alta() throws Exception {
        given(recetaService.crear(eq(2), any())).willReturn(tortilla);

        mockMvc.perform(post("/api/v1/recetas").param("usuarioId", "2").contentType(MediaType.APPLICATION_JSON).content(recetaJson))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    @DisplayName("Endpoint 3 · POST /api/v1/recetas con pasos con hueco → 422")
    void endpoint3_pasosConHueco() throws Exception {
        given(recetaService.crear(eq(2), any())).willThrow(new ReglaNegocioException("Los pasos deben ir numerados 1, 2, 3... sin huecos"));

        mockMvc.perform(post("/api/v1/recetas").param("usuarioId", "2").contentType(MediaType.APPLICATION_JSON).content(recetaJson))
                .andExpect(status().is(422));
    }

    @Test
    @DisplayName("Endpoint 3 · POST /api/v1/recetas con 20 raciones → 400 indicando el campo")
    void endpoint3_racionesNoValidas() throws Exception {
        String json = recetaJson.replace("\"raciones\": 4", "\"raciones\": 20");

        mockMvc.perform(post("/api/v1/recetas").param("usuarioId", "2").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.raciones").exists());
    }

    private final String modificacionJson = """
            {
              "nombre": "Tortilla de patatas", "descripcion": "Con cebolla",
              "dificultad": "MEDIA", "tiempo": 35, "raciones": 4
            }
            """;

    @Test
    @DisplayName("Endpoint 4 · PUT /api/v1/recetas/1?usuarioId=2 (el autor) → 200 con la receta cambiada")
    void endpoint4_modificar() throws Exception {
        given(recetaService.modificar(eq(1), eq(2), any())).willReturn(tortilla);

        mockMvc.perform(put("/api/v1/recetas/1").param("usuarioId", "2").contentType(MediaType.APPLICATION_JSON).content(modificacionJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    @DisplayName("Endpoint 4 · PUT /api/v1/recetas/1?usuarioId=3 (otro chef) → 403")
    void endpoint4_noEsElAutor() throws Exception {
        given(recetaService.modificar(eq(1), eq(3), any()))
                .willThrow(new AccesoDenegadoException("Solo el autor de la receta o un administrador pueden cambiarla"));

        mockMvc.perform(put("/api/v1/recetas/1").param("usuarioId", "3").contentType(MediaType.APPLICATION_JSON).content(modificacionJson))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Endpoint 5 · DELETE /api/v1/recetas/1?usuarioId=2 (el autor) → 204")
    void endpoint5_retirar() throws Exception {
        mockMvc.perform(delete("/api/v1/recetas/1").param("usuarioId", "2"))
                .andExpect(status().isNoContent());

        then(recetaService).should().retirar(1, 2);
    }

    @Test
    @DisplayName("Endpoint 5 · DELETE /api/v1/recetas/1?usuarioId=3 (otro chef) → 403")
    void endpoint5_noEsElAutor() throws Exception {
        willThrow(new AccesoDenegadoException("Solo el autor de la receta o un administrador pueden cambiarla"))
                .given(recetaService).retirar(1, 3);

        mockMvc.perform(delete("/api/v1/recetas/1").param("usuarioId", "3"))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Endpoint 7 · POST /api/v1/recetas/buscar-por-ingredientes?usuarioId=5 → 200 con porcentaje y lo que falta")
    void endpoint7_buscarPorIngredientes() throws Exception {
        RecetaCoincidenciaView propuesta = new RecetaCoincidenciaView() {
            public Integer getId() { return 1; }
            public String getNombre() { return "Tortilla"; }
            public Integer getPorcentaje() { return 66; }
            public String getFaltan() { return "Cebolla"; }
        };
        given(recetaService.buscarPorIngredientes(eq(5), any())).willReturn(List.of(propuesta));

        mockMvc.perform(post("/api/v1/recetas/buscar-por-ingredientes").param("usuarioId", "5")
                        .contentType(MediaType.APPLICATION_JSON).content("{ \"ingredientes\": [] }"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].porcentaje").value(66))
                .andExpect(jsonPath("$[0].faltan").value("Cebolla"));
    }
}
