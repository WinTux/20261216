package org.acme.inventario;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Producto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    @Column(unique = true, nullable = false)
    public String sku;
    @Column(nullable = false)
    public String nombre;
    @Column(nullable = false)
    //@Min(value = 0, message = "El stock no puede ser negativo")
    public Integer stock;

    public Producto() {}
}