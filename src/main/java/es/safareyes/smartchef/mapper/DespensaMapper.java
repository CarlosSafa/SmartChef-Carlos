package es.safareyes.smartchef.mapper;

import es.safareyes.smartchef.dto.response.DespensaResponseDto;
import es.safareyes.smartchef.entity.Despensa;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface DespensaMapper {

    @Mapping(target = "usuarioId", source = "usuario.id")
    @Mapping(target = "ingredienteId", source = "ingrediente.id")
    @Mapping(target = "ingredienteNombre", source = "ingrediente.nombre")
    DespensaResponseDto aResponseDto(Despensa despensa);

    List<DespensaResponseDto> aResponseDtoList(List<Despensa> despensaItems);
}