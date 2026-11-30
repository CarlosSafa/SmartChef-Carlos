package es.safareyes.smartchef.service;

import es.safareyes.smartchef.dto.request.PasoRequestDto;
import es.safareyes.smartchef.dto.request.RecetaCreacionDto;
import es.safareyes.smartchef.dto.request.RecetaIngredienteRequestDto;
import es.safareyes.smartchef.exception.AccesoDenegadoException;
import es.safareyes.smartchef.exception.ReglaNegocioException;
import es.safareyes.smartchef.mapper.RecetaMapper;
import es.safareyes.smartchef.entity.Dificultad;
import es.safareyes.smartchef.entity.Receta;
import es.safareyes.smartchef.entity.Rol;
import es.safareyes.smartchef.entity.Usuario;
import es.safareyes.smartchef.repository.DespensaRepository;
import es.safareyes.smartchef.repository.IngredienteRepository;
import es.safareyes.smartchef.repository.RecetaRepository;
import es.safareyes.smartchef.repository.UsuarioRepository;
import es.safareyes.smartchef.service.impl.RecetaServiceImpl;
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
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.never;

// Reglas de negocio de las recetas (RN-01, RN-04, RN-09 y RN-10), sin base de datos: los repositorios son simuladores
@ExtendWith(MockitoExtension.class)
class RecetaServiceTest {

    @Mock private RecetaRepository recetaRepository;
    @Mock private IngredienteRepository ingredienteRepository;
    @Mock private UsuarioRepository usuarioRepository;
    @Mock private DespensaRepository despensaRepository;
    @Mock private RecetaMapper recetaMapper;

    @InjectMocks private RecetaServiceImpl recetaService;

    @Test
    @DisplayName("RN-01 · No crea la receta si los pasos tienen huecos (1, 3) y no guarda nada")
    void noCreaSiLosPasosTienenHuecos() {
        RecetaCreacionDto peticion = new RecetaCreacionDto(
                "Tortilla", "Prueba", Dificultad.FACIL, 25, 4,
                List.of(new RecetaIngredienteRequestDto(1, new BigDecimal("6"))),
                List.of(new PasoRequestDto(1, "Batir"), new PasoRequestDto(3, "Cuajar")));

        assertThatThrownBy(() -> recetaService.crear(2, peticion))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("sin huecos");

        then(recetaRepository).should(never()).save(any());
    }

    @Test
    @DisplayName("No crea la receta si un ingrediente está repetido y no guarda nada")
    void noCreaSiHayIngredientesRepetidos() {
        RecetaCreacionDto peticion = new RecetaCreacionDto(
                "Tortilla", "Prueba", Dificultad.FACIL, 25, 4,
                List.of(new RecetaIngredienteRequestDto(1, new BigDecimal("6")),
                        new RecetaIngredienteRequestDto(1, new BigDecimal("2"))),
                List.of(new PasoRequestDto(1, "Batir")));

        assertThatThrownBy(() -> recetaService.crear(2, peticion))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("repetido");

        then(recetaRepository).should(never()).save(any());
    }

    @Test
    @DisplayName("RN-10 · Un chef que no es el autor no puede retirar la receta (403) y no se guarda nada")
    void otroChefNoPuedeRetirar() {
        Usuario maria = Usuario.builder().id(2).rol(Rol.CHEF).build();
        Usuario pedro = Usuario.builder().id(3).rol(Rol.CHEF).build();
        Receta receta = Receta.builder().id(1).nombre("Tortilla").autor(maria).build();
        given(recetaRepository.findById(1)).willReturn(Optional.of(receta));
        given(usuarioRepository.findById(3)).willReturn(Optional.of(pedro));

        assertThatThrownBy(() -> recetaService.retirar(1, 3))
                .isInstanceOf(AccesoDenegadoException.class);

        assertThat(receta.getActiva()).isTrue();
        then(recetaRepository).should(never()).save(any());
    }

    @Test
    @DisplayName("RN-09 · Un ADMIN retira la receta de otro: no se borra, se guarda con activa = false")
    void adminRetiraLaReceta() {
        Usuario maria = Usuario.builder().id(2).rol(Rol.CHEF).build();
        Usuario admin = Usuario.builder().id(1).rol(Rol.ADMIN).build();
        Receta receta = Receta.builder().id(1).nombre("Tortilla").autor(maria).build();
        given(recetaRepository.findById(1)).willReturn(Optional.of(receta));
        given(usuarioRepository.findById(1)).willReturn(Optional.of(admin));

        recetaService.retirar(1, 1);

        assertThat(receta.getActiva()).isFalse();
        then(recetaRepository).should().save(receta);
        then(recetaRepository).should(never()).delete(any(Receta.class));
    }

    @Test
    @DisplayName("RN-04 · Si no manda ingredientes, busca con los de su despensa sin caducar")
    void sinListaBuscaConLaDespensa() {
        given(despensaRepository.findIngredientesSinCaducar(5)).willReturn(List.of(1, 2));

        recetaService.buscarPorIngredientes(5, List.of());

        then(recetaRepository).should().buscarPorIngredientes(List.of(1, 2));
    }
}
