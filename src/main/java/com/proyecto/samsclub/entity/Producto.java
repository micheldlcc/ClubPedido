package com.proyecto.samsclub.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "productos")
public class Producto {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "categoria_id")
    private Categoria categoria;
    @Column(nullable = false)
    private String nombre;
    @Column(nullable = false)
    private String marca;
    @Column(nullable = false)
    private String presentacion;
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal precio;
    @Column(nullable = false)
    private int existencia;

    public Long getId() { return id; }
    public Long getCategoriaId() { return categoria.getId(); }
    public String getNombre() { return nombre; }
    public String getMarca() { return marca; }
    public String getPresentacion() { return presentacion; }
    public BigDecimal getPrecio() { return precio; }
    public int getExistencia() { return existencia; }

    void descontar(int cantidad) { existencia -= cantidad; }
    void devolver(int cantidad) { existencia += cantidad; }
}
