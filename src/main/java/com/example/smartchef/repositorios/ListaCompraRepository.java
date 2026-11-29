package com.example.smartchef.repositorios;

import com.example.smartchef.modelos.EstadoLista;
import com.example.smartchef.modelos.ListaCompra;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ListaCompraRepository extends JpaRepository<ListaCompra, Integer> {

    // 10. RN-05: la lista ABIERTA del usuario, si tiene (Q1, sugerida por el enunciado)
    Optional<ListaCompra> findByUsuarioIdAndEstado(Integer usuarioId, EstadoLista estado);
}
