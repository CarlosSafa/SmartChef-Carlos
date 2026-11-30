package es.safareyes.smartchef.service;

import es.safareyes.smartchef.dto.request.RegistroComidaRequestDto;
import es.safareyes.smartchef.dto.response.RegistroComidaResponseDto;
import es.safareyes.smartchef.dto.response.ResumenDiaDto;

import java.time.LocalDate;
import java.util.List;

public interface    RegistroService {

    RegistroComidaResponseDto registrar(Integer usuarioId, RegistroComidaRequestDto peticion);

    List<ResumenDiaDto> semana(Integer usuarioId, LocalDate fecha);
}
