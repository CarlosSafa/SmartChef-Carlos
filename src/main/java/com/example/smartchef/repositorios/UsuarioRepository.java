package com.example.smartchef.repositorios;

import com.example.smartchef.modelos.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {

    // 1. RN-03: nombres de las preferencias guardadas en el perfil del usuario (Q2 JPQL con JOIN)
    // Si usuarioId es null no encuentra ningún usuario y devuelve una lista vacía
    @Query("SELECT p.nombre FROM Usuario u JOIN u.preferencias p WHERE u.id = :usuarioId")
    List<String> findNombresPreferencias(@Param("usuarioId") Integer usuarioId);
}
