package es.safareyes.smartchef.repository;

import es.safareyes.smartchef.entity.EstadoLista;
import es.safareyes.smartchef.entity.ListaCompra;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ListaCompraRepository extends JpaRepository<ListaCompra, Integer> {

    // 10. RN-05: la lista ABIERTA del usuario, si tiene (Q1, sugerida por el enunciado)
    Optional<ListaCompra> findByUsuarioIdAndEstado(Integer usuarioId, EstadoLista estado);
}
