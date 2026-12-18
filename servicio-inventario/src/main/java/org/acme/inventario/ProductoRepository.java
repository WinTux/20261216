package org.acme.inventario;

import java.util.Optional;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
@ApplicationScoped
public class ProductoRepository implements PanacheRepository<Producto> {
    public Optional<Producto> findBySku(String sku) {
        return find("sku", sku).firstResultOptional();
    }
    public boolean hayStock(String sku, Integer cantidad) {
        Optional<Producto> productoOpt = findBySku(sku);
        return productoOpt.map(p -> p.stock >= cantidad)
                .orElse(false);
    }
}
