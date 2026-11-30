package es.safareyes.smartchef.service;

import es.safareyes.smartchef.dto.response.IngredienteResponseDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface IngredienteService {

    // Endpoint 6: catálogo de ingredientes paginado, con filtro opcional por texto
    Page<IngredienteResponseDto> listar(String texto, Pageable pageable);
}
