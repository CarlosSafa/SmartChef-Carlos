package com.example.smartchef.repositorios;

import com.example.smartchef.modelos.Dificultad;
import com.example.smartchef.modelos.Receta;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

// Q7 (manual Parte I, 12.7): filtros opcionales del catálogo (endpoint 1).
// Cada filtro solo se añade si llega.
public class RecetaSpecifications {

    public static Specification<Receta> conFiltros(String nombre, List<Dificultad> dificultades, Integer tiempoMax,
                                                   boolean soloRapidas, List<Integer> recetasQuitadas) {
        return (root, query, cb) -> {
            List<Predicate> p = new ArrayList<>();
            p.add(cb.isTrue(root.get("activa")));                                   // RN-09
            if (nombre != null)
                p.add(cb.like(cb.lower(root.get("nombre")), "%" + nombre.toLowerCase() + "%"));
            if (dificultades != null)
                p.add(root.get("dificultad").in(dificultades));
            if (tiempoMax != null)
                p.add(cb.lessThanOrEqualTo(root.get("tiempo"), tiempoMax));
            if (soloRapidas)                                                         // RN-03: RAPIDO
                p.add(cb.lessThanOrEqualTo(root.get("tiempo"), 30));
            if (!recetasQuitadas.isEmpty())                                          // RN-03: el resto
                p.add(cb.not(root.get("id").in(recetasQuitadas)));
            return cb.and(p.toArray(new Predicate[0]));
        };
    }
}
