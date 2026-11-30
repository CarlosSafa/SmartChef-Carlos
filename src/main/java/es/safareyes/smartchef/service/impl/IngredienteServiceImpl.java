package es.safareyes.smartchef.service.impl;

import es.safareyes.smartchef.dto.response.IngredienteResponseDto;
import es.safareyes.smartchef.mapper.IngredienteMapper;
import es.safareyes.smartchef.entity.Ingrediente;
import es.safareyes.smartchef.repository.IngredienteRepository;
import es.safareyes.smartchef.service.IngredienteService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class IngredienteServiceImpl implements IngredienteService {

    private final IngredienteRepository ingredienteRepository;
    private final IngredienteMapper ingredienteMapper;

    @Override
    public Page<IngredienteResponseDto> listar(String texto, Pageable pageable) {
        // Si no mandan texto llega "" y salen todos (todos los nombres contienen "")
        Page<Ingrediente> pagina = ingredienteRepository.findByNombreContainingIgnoreCase(texto, pageable);

        // map() de Page convierte el contenido sin perder el total ni la página (manual, apartado 11.2)
        return pagina.map(ingredienteMapper::aResponseDto);
    }
}
