package org.acme.pedidos;

import java.time.LocalDateTime;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;

@Entity
public class Pedido extends PanacheEntity{
    @Column(nullable = false)
    public String sku;
    @Column(nullable = false)
    public Integer cantidad;
    @Column(nullable = false)
    public LocalDateTime fechaCreacion;

    public static long contarPorSku(String sku) {
        return count("sku", sku);
    }
}
