package es.safareyes.smartchef.mapper;

import es.safareyes.smartchef.dto.response.RecetaIngredienteResponseDto;
import es.safareyes.smartchef.entity.RecetaIngrediente;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface RecetaIngredienteMapper {

    @Mapping(target = "ingredienteId", source = "ingrediente.id")
    @Mapping(target = "nombreIngrediente", source = "ingrediente.nombre")
    @Mapping(target = "unidadMedida", source = "ingrediente.unidadMedida")
    RecetaIngredienteResponseDto aResponseDto(RecetaIngrediente recetaIngrediente);
}
