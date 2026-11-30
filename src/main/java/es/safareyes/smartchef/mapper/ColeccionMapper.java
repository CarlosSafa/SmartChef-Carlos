package es.safareyes.smartchef.mapper;

import es.safareyes.smartchef.dto.response.ColeccionResponseDto;
import es.safareyes.smartchef.entity.Coleccion;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring", uses = {RecetaMapper.class})
public interface ColeccionMapper {

    @Mapping(target = "usuarioId", source = "usuario.id")
    ColeccionResponseDto aResponseDto(Coleccion coleccion);

    List<ColeccionResponseDto> aResponseDtoList(List<Coleccion> colecciones);
}