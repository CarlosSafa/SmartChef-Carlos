package com.example.smartchef.repositorios;

import com.example.smartchef.modelos.Despensa;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface DespensaRepository extends JpaRepository<Despensa, Integer> {

    // 8. GET /api/v1/despensa: Mi despensa, con los próximos a caducar primero
    // (en PostgreSQL, al ordenar ASC los que no tienen caducidad salen al final)
    List<Despensa> findByUsuarioIdOrderByCaducidadAsc(Integer idUsuario);

    // 9. PUT /api/v1/despensa/{ingredienteId}: ¿ya tiene este ingrediente en su despensa?
    Optional<Despensa> findByUsuarioIdAndIngredienteId(Integer idUsuario, Integer idIngrediente);

    // 7. RN-04: ids de los ingredientes de mi despensa que no han caducado (los que no tienen caducidad cuentan)
    @Query("SELECT d.ingrediente.id FROM Despensa d " +
            "WHERE d.usuario.id = :usuarioId AND (d.caducidad IS NULL OR d.caducidad >= CURRENT_DATE)")
    List<Integer> findIngredientesSinCaducar(@Param("usuarioId") Integer usuarioId);

    // 10. RN-05: cuánto tengo de un ingrediente en la despensa (0 si no lo tengo)
    @Query("SELECT COALESCE(SUM(d.cantidad), 0) FROM Despensa d " +
            "WHERE d.usuario.id = :usuarioId AND d.ingrediente.id = :ingredienteId")
    BigDecimal cantidadEnDespensa(@Param("usuarioId") Integer usuarioId, @Param("ingredienteId") Integer ingredienteId);
}
