package es.safareyes.smartchef.mapper;

import es.safareyes.smartchef.dto.response.RegistroComidaResponseDto;
import es.safareyes.smartchef.entity.RegistroComida;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface RegistroComidaMapper {

    @Mapping(target = "usuarioId", source = "usuario.id")
    @Mapping(target = "recetaId", source = "receta.id")
    @Mapping(target = "recetaNombre", source = "receta.nombre")
    @Mapping(target = "recetaActiva", source = "receta.activa")
    RegistroComidaResponseDto aResponseDto(RegistroComida registroComida);
}
