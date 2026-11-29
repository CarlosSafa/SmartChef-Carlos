package com.example.smartchef.modelos;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

// Un ingrediente de una lista de la compra (sin repetir en la misma lista: UNIQUE en la tabla)
@Entity
@Table(name = "lineas_lista_compra", schema = "smartchef")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LineaListaCompra {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_lista", nullable = false)
    private ListaCompra lista;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_ingrediente", nullable = false)
    private Ingrediente ingrediente;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal cantidad;

    @Column(nullable = false)
    @Builder.Default
    private Boolean comprada = false;
}
