package es.safareyes.smartchef.service;

import es.safareyes.smartchef.dto.request.DespensaRequestDto;
import es.safareyes.smartchef.dto.response.DespensaResponseDto;

import java.util.List;

public interface DespensaService {

    List<DespensaResponseDto> listar(Integer usuarioId);

    DespensaResponseDto guardar(Integer usuarioId, Integer ingredienteId, DespensaRequestDto peticion);
}
