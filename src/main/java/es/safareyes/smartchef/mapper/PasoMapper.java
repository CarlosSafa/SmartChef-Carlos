package es.safareyes.smartchef.mapper;

import es.safareyes.smartchef.dto.request.PasoRequestDto;
import es.safareyes.smartchef.dto.response.PasoResponseDto;
import es.safareyes.smartchef.entity.Paso;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface PasoMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "receta", ignore = true)
    Paso aEntidad(PasoRequestDto dto);

    PasoResponseDto aResponseDto(Paso paso);

    List<PasoResponseDto> aResponseDtoList(List<Paso> pasos);
}