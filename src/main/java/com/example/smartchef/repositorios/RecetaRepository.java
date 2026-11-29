package com.example.smartchef.repositorios;

import com.example.smartchef.dtos.response.RecetaPopularDto;
import com.example.smartchef.modelos.Receta;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface RecetaRepository extends JpaRepository<Receta, Integer>, JpaSpecificationExecutor<Receta> {

    // 1 y 2. RN-02 / RN-03: ids de las recetas que NO cumplen una preferencia,
    // porque tienen algún ingrediente sin ella (Q2 JPQL con subconsulta)
    @Query("SELECT DISTINCT ri.receta.id FROM RecetaIngrediente ri WHERE ri.ingrediente.id NOT IN " +
            "(SELECT i.id FROM Ingrediente i JOIN i.preferencias p WHERE p.nombre = :preferencia)")
    List<Integer> findRecetasQueNoCumplen(@Param("preferencia") String preferencia);

    // 1. RN-03: ids de las recetas que cuestan más de 2,50 € por ración (Q2 JOIN + SUM + GROUP BY + HAVING)
    @Query("SELECT r.id FROM Receta r JOIN r.ingredientes ri JOIN ri.ingrediente i " +
            "GROUP BY r.id, r.raciones " +
            "HAVING SUM(ri.cantidad * i.precio) > 2.50 * r.raciones")
    List<Integer> findRecetasCaras();

    // 2. Detalle: carga la receta con sus ingredientes de una vez (Q8, evita N+1)
    @EntityGraph(attributePaths = {"ingredientes", "ingredientes.ingrediente"})
    Optional<Receta> findById(Integer id);

    // 2. RN-02: calorías totales de la receta = suma de cantidad x calorías de cada ingrediente (Q2 JOIN + SUM)
    @Query("SELECT SUM(ri.cantidad * i.calorias) FROM RecetaIngrediente ri JOIN ri.ingrediente i " +
            "WHERE ri.receta.id = :recetaId")
    BigDecimal sumarCalorias(@Param("recetaId") Integer recetaId);

    // 2. RN-02: coste total de la receta = suma de cantidad x precio de cada ingrediente (Q2 JOIN + SUM)
    @Query("SELECT SUM(ri.cantidad * i.precio) FROM RecetaIngrediente ri JOIN ri.ingrediente i " +
            "WHERE ri.receta.id = :recetaId")
    BigDecimal sumarCoste(@Param("recetaId") Integer recetaId);

    // 16. Informe: recetas más cocinadas entre dos fechas (Q2 JOIN + COUNT + GROUP BY, Q5 SELECT new DTO)
    // Las comidas libres (sin receta) no cuentan: el JOIN las deja fuera
    @Query("SELECT new com.example.smartchef.dtos.response.RecetaPopularDto(r.id, r.nombre, COUNT(rc)) " +
            "FROM RegistroComida rc JOIN rc.receta r " +
            "WHERE rc.fecha BETWEEN :desde AND :hasta " +
            "GROUP BY r.id, r.nombre " +
            "ORDER BY COUNT(rc) DESC")
    List<RecetaPopularDto> findRecetasMasCocinadas(@Param("desde") LocalDate desde,
                                                   @Param("hasta") LocalDate hasta);

    // 7. RN-04: recetas activas de las que tengo MÁS del 50 % de los ingredientes,
    // de mayor a menor porcentaje y con los que faltan (Q3 nativa: GROUP BY + HAVING)
    @Query(value = "SELECT r.id AS id, r.nombre AS nombre, " +
            "CAST(100 * SUM(CASE WHEN ri.id_ingrediente IN (:tengo) THEN 1 ELSE 0 END) / COUNT(*) AS INTEGER) AS porcentaje, " +
            "STRING_AGG(CASE WHEN ri.id_ingrediente NOT IN (:tengo) THEN i.nombre END, ', ') AS faltan " +
            "FROM smartchef.recetas r " +
            "JOIN smartchef.recetas_ingredientes ri ON ri.id_receta = r.id " +
            "JOIN smartchef.ingredientes i ON i.id = ri.id_ingrediente " +
            "WHERE r.activa = TRUE " +
            "GROUP BY r.id, r.nombre " +
            "HAVING SUM(CASE WHEN ri.id_ingrediente IN (:tengo) THEN 1 ELSE 0 END) * 2 > COUNT(*) " +
            "ORDER BY porcentaje DESC",
            nativeQuery = true)
    List<RecetaCoincidenciaView> buscarPorIngredientes(@Param("tengo") List<Integer> tengo);
}
