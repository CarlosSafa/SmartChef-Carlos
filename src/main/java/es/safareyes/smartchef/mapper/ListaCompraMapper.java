package es.safareyes.smartchef.mapper;

import es.safareyes.smartchef.dto.response.LineaListaCompraResponseDto;
import es.safareyes.smartchef.dto.response.ListaCompraResponseDto;
import es.safareyes.smartchef.entity.LineaListaCompra;
import es.safareyes.smartchef.entity.ListaCompra;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ListaCompraMapper {

    @Mapping(target = "ingredienteId", source = "ingrediente.id")
    @Mapping(target = "ingredienteNombre", source = "ingrediente.nombre")
    @Mapping(target = "unidadMedida", source = "ingrediente.unidadMedida")
    LineaListaCompraResponseDto aLineaDto(LineaListaCompra linea);

    // Dos orígenes: los datos de la lista y sus líneas (las líneas las convierte con aLineaDto)
    @Mapping(target = "id", source = "lista.id")
    @Mapping(target = "usuarioId", source = "lista.usuario.id")
    @Mapping(target = "estado", source = "lista.estado")
    @Mapping(target = "creadaEn", source = "lista.creadaEn")
    @Mapping(target = "cerradaEn", source = "lista.cerradaEn")
    @Mapping(target = "lineas", source = "lineas")
    ListaCompraResponseDto aResponseDto(ListaCompra lista, List<LineaListaCompra> lineas);
}
