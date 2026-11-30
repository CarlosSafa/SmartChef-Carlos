package es.safareyes.smartchef.service;

import es.safareyes.smartchef.dto.response.InformeRecetasPopularesDto;

import java.time.LocalDate;

public interface InformeService {

    InformeRecetasPopularesDto recetasPopulares(LocalDate desde, LocalDate hasta);
}
