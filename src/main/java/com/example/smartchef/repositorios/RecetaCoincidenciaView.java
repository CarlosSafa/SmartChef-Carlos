package com.example.smartchef.repositorios;

// Proyección por interfaz (Q5) para el resultado de la consulta nativa del endpoint 7.
// Los nombres de los métodos coinciden con los alias de la consulta (AS id, AS nombre...).
public interface RecetaCoincidenciaView {

    Integer getId();

    String getNombre();

    // Porcentaje de los ingredientes de la receta que tengo (RN-04)
    Integer getPorcentaje();

    // Los que me faltan, separados por comas (null si no falta ninguno)
    String getFaltan();
}
