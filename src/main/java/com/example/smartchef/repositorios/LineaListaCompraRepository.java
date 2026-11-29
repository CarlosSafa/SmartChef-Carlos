package com.example.smartchef.repositorios;

import com.example.smartchef.modelos.LineaListaCompra;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface LineaListaCompraRepository extends JpaRepository<LineaListaCompra, Integer> {

    // 10 y 11. Todas las líneas de una lista (para la respuesta)
    List<LineaListaCompra> findByListaId(Integer listaId);

    // 10. RN-05: ¿este ingrediente ya está en la lista? Entonces se suma a esa línea
    Optional<LineaListaCompra> findByListaIdAndIngredienteId(Integer listaId, Integer ingredienteId);

    // 11. RN-06: solo las líneas compradas pasan a la despensa
    List<LineaListaCompra> findByListaIdAndCompradaTrue(Integer listaId);
}
