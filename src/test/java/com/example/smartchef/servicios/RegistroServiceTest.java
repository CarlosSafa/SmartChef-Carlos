package com.example.smartchef.servicios;

import com.example.smartchef.dtos.request.RegistroComidaRequestDto;
import com.example.smartchef.dtos.response.ResumenDiaDto;
import com.example.smartchef.excepciones.ConflictoException;
import com.example.smartchef.excepciones.ReglaNegocioException;
import com.example.smartchef.mappers.RegistroComidaMapper;
import com.example.smartchef.modelos.Momento;
import com.example.smartchef.modelos.Receta;
import com.example.smartchef.modelos.RecetaIngrediente;
import com.example.smartchef.modelos.Ingrediente;
import com.example.smartchef.modelos.Despensa;
import com.example.smartchef.modelos.Usuario;
import com.example.smartchef.repositorios.DespensaRepository;
import com.example.smartchef.repositorios.RecetaRepository;
import com.example.smartchef.repositorios.RegistroComidaRepository;
import com.example.smartchef.repositorios.UsuarioRepository;
import com.example.smartchef.servicios.impl.RegistroServiceImpl;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.never;

// Regla RN-07 del registro de comidas, sin base de datos
@ExtendWith(MockitoExtension.class)
class RegistroServiceTest {

    @Mock private RegistroComidaRepository registroComidaRepository;
    @Mock private UsuarioRepository usuarioRepository;
    @Mock private RecetaRepository recetaRepository;
    @Mock private DespensaRepository despensaRepository;
    @Mock private RegistroComidaMapper registroComidaMapper;

    @InjectMocks private RegistroServiceImpl registroService;

    @Test
    @DisplayName("RN-07 · No registra dos cenas el mismo día (409) y no guarda nada")
    void noRegistraDosVecesElMismoMomento() {
        Usuario usuario = new Usuario();
        usuario.setId(5);
        Receta receta = new Receta();
        receta.setId(3);
        LocalDate hoy = LocalDate.now();

        given(usuarioRepository.findById(5)).willReturn(Optional.of(usuario));
        given(recetaRepository.findById(3)).willReturn(Optional.of(receta));
        given(registroComidaRepository.existsByUsuarioIdAndFechaAndMomento(5, hoy, Momento.CENA)).willReturn(true);

        assertThatThrownBy(() -> registroService.registrar(5, new RegistroComidaRequestDto(3, null, hoy, Momento.CENA, null)))
                .isInstanceOf(ConflictoException.class);

        then(registroComidaRepository).should(never()).save(any());
    }

    @Test
    @DisplayName("Sin receta y sin descripción → 422 y no guarda nada")
    void noRegistraSinRecetaNiDescripcion() {
        Usuario usuario = new Usuario();
        usuario.setId(5);
        given(usuarioRepository.findById(5)).willReturn(Optional.of(usuario));

        assertThatThrownBy(() -> registroService.registrar(5, new RegistroComidaRequestDto(null, " ", LocalDate.now(), Momento.COMIDA, null)))
                .isInstanceOf(ReglaNegocioException.class);

        then(registroComidaRepository).should(never()).save(any());
    }

    @Test
    @DisplayName("Endpoint 15 · Pide los días de lunes a domingo de la semana de la fecha")
    void semanaDeLunesADomingo() {
        LocalDate jueves = LocalDate.of(2026, 11, 26);
        LocalDate lunes = LocalDate.of(2026, 11, 23);
        LocalDate domingo = LocalDate.of(2026, 11, 29);
        List<ResumenDiaDto> dias = List.of(new ResumenDiaDto(LocalDate.of(2026, 11, 25), new BigDecimal("500.00")));

        given(usuarioRepository.existsById(5)).willReturn(true);
        given(registroComidaRepository.calcularLunes(jueves)).willReturn(lunes);
        given(registroComidaRepository.findCaloriasPorDia(5, lunes, domingo)).willReturn(dias);

        assertThat(registroService.semana(5, jueves)).isEqualTo(dias);
    }

    @Test
    @DisplayName("RN-07 · Con descontarDespensa resta una ración; si un ingrediente se acaba, se quita de la despensa")
    void descuentaLaDespensa() {
        Usuario usuario = new Usuario();
        usuario.setId(5);
        Ingrediente huevo = Ingrediente.builder().id(1).nombre("Huevo").build();
        Ingrediente patata = Ingrediente.builder().id(2).nombre("Patata").build();

        // Tortilla para 4 raciones: 4 huevos y 400 g de patata → una ración usa 1 huevo y 100 g
        Receta tortilla = Receta.builder().id(1).nombre("Tortilla").raciones(4).build();
        tortilla.getIngredientes().add(RecetaIngrediente.builder().ingrediente(huevo).cantidad(new BigDecimal("4")).build());
        tortilla.getIngredientes().add(RecetaIngrediente.builder().ingrediente(patata).cantidad(new BigDecimal("400")).build());

        Despensa huevosEnCasa = Despensa.builder().ingrediente(huevo).cantidad(new BigDecimal("6")).build();
        Despensa patatasEnCasa = Despensa.builder().ingrediente(patata).cantidad(new BigDecimal("50")).build();

        given(usuarioRepository.findById(5)).willReturn(Optional.of(usuario));
        given(recetaRepository.findById(1)).willReturn(Optional.of(tortilla));
        given(despensaRepository.findByUsuarioIdAndIngredienteId(5, 1)).willReturn(Optional.of(huevosEnCasa));
        given(despensaRepository.findByUsuarioIdAndIngredienteId(5, 2)).willReturn(Optional.of(patatasEnCasa));

        registroService.registrar(5, new RegistroComidaRequestDto(1, null, LocalDate.now(), Momento.COMIDA, true));

        assertThat(huevosEnCasa.getCantidad()).isEqualByComparingTo("5"); // 6 - 1
        then(despensaRepository).should().delete(patatasEnCasa);           // 50 - 100 no baja de 0: se quita
    }
}
