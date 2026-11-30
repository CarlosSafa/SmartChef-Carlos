package es.safareyes.smartchef.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;

// 15. Un día de la semana con sus calorías
public record ResumenDiaDto(
        LocalDate fecha,
        BigDecimal calorias
) {}
