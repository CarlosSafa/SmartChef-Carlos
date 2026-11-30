package es.safareyes.smartchef.mapper;

import es.safareyes.smartchef.dto.request.RecetaCreacionDto;
import es.safareyes.smartchef.dto.request.RecetaModificacionDto;
import es.safareyes.smartchef.dto.response.RecetaDetalleResponseDto;
import es.safareyes.smartchef.dto.response.RecetaTarjetaDto;
import es.safareyes.smartchef.entity.Receta;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.math.BigDecimal;
import java.util.List;

@Mapper(componentModel = "spring", uses = {PasoMapper.class, RecetaIngredienteMapper.class})
public interface RecetaMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "ingredientes", ignore = true)
    @Mapping(target = "autor", ignore = true)
    @Mapping(target = "activa", ignore = true)
    @Mapping(target = "creadoEn", ignore = true)
    @Mapping(target = "actualizadoEn", ignore = true)
    Receta aEntidad(RecetaCreacionDto dto);

    // Endpoint 4: cambia los datos de una receta que ya existe (manual 5.6, @MappingTarget)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "pasos", ignore = true)
    @Mapping(target = "ingredientes", ignore = true)
    @Mapping(target = "autor", ignore = true)
    @Mapping(target = "activa", ignore = true)
    @Mapping(target = "creadoEn", ignore = true)
    @Mapping(target = "actualizadoEn", ignore = true)
    void actualizar(@MappingTarget Receta destino, RecetaModificacionDto peticion);

    // Endpoints 1 y 12: la tarjeta de una receta (catálogo y colecciones)
    RecetaTarjetaDto aTarjeta(Receta receta);

    // Versión completa (endpoint 2): el coste y las calorías por ración los calcula el servicio.
    // Los ingredientes y los pasos los convierte MapStruct solo con los otros mappers (uses = ...)
    @Mapping(target = "costePorRacion", source = "costePorRacion")
    @Mapping(target = "caloriasPorRacion", source = "caloriasPorRacion")
    @Mapping(target = "preferencias", source = "preferencias")
    RecetaDetalleResponseDto aDetalleCompleto(Receta receta, BigDecimal costePorRacion, BigDecimal caloriasPorRacion,
                                              List<String> preferencias);
}
