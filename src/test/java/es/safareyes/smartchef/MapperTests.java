package es.safareyes.smartchef;

import es.safareyes.smartchef.dto.response.ColeccionResponseDto;
import es.safareyes.smartchef.dto.response.IngredienteResponseDto;
import es.safareyes.smartchef.dto.response.RegistroComidaResponseDto;
import es.safareyes.smartchef.mapper.ColeccionMapper;
import es.safareyes.smartchef.mapper.IngredienteMapper;
import es.safareyes.smartchef.mapper.RegistroComidaMapper;
import es.safareyes.smartchef.entity.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class MapperTests {

    @Autowired
    private IngredienteMapper ingredienteMapper;

    @Autowired
    private ColeccionMapper coleccionMapper;

    @Autowired
    private RegistroComidaMapper registroComidaMapper;

    // Una receta retirada (RN-09)
    private final Receta retirada = Receta.builder()
            .id(11).nombre("Gazpacho").dificultad(Dificultad.FACIL).tiempo(15).raciones(4)
            .activa(false)
            .build();

    @Test
    @DisplayName("Probar conversión de la entidad Ingrediente a IngredienteResponseDto")
    void testIngredienteMapper() {
        Ingrediente ingrediente = Ingrediente.builder()
                .id(10)
                .nombre("Aceite de Oliva")
                .unidadMedida(UnidadMedida.MILILITROS)
                .categoria(Categoria.DESPENSA)
                .calorias(new BigDecimal("8.84"))
                .precio(new BigDecimal("0.0090"))
                .build();

        IngredienteResponseDto responseDto = ingredienteMapper.aResponseDto(ingrediente);

        assertNotNull(responseDto);
        assertEquals(10, responseDto.id());
        assertEquals("Aceite de Oliva", responseDto.nombre());
        assertEquals(UnidadMedida.MILILITROS, responseDto.unidadMedida());
        assertEquals(Categoria.DESPENSA, responseDto.categoria());
    }

    @Test
    @DisplayName("RN-09 · Una receta retirada sigue saliendo en la colección, marcada con activa = false")
    void recetaRetiradaEnColeccion() {
        Coleccion favoritas = Coleccion.builder().id(1).nombre("Favoritas").build();
        favoritas.getRecetas().add(retirada);

        ColeccionResponseDto dto = coleccionMapper.aResponseDto(favoritas);

        assertEquals(1, dto.recetas().size());
        assertEquals("Gazpacho", dto.recetas().get(0).nombre());
        assertFalse(dto.recetas().get(0).activa());
    }

    @Test
    @DisplayName("RN-09 · En el historial, un registro con una receta retirada la marca con recetaActiva = false")
    void recetaRetiradaEnHistorial() {
        RegistroComida registro = RegistroComida.builder()
                .id(1).receta(retirada).fecha(LocalDate.now()).momento(Momento.CENA)
                .build();

        RegistroComidaResponseDto dto = registroComidaMapper.aResponseDto(registro);

        assertEquals("Gazpacho", dto.recetaNombre());
        assertFalse(dto.recetaActiva());
    }
}
