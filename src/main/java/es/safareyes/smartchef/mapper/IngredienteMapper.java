package es.safareyes.smartchef.mapper;

import es.safareyes.smartchef.dto.response.IngredienteResponseDto;
import es.safareyes.smartchef.entity.Ingrediente;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface IngredienteMapper {

    IngredienteResponseDto aResponseDto(Ingrediente ingrediente);
}
