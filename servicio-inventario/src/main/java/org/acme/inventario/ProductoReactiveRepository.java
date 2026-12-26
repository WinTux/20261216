package org.acme.inventario;

import io.quarkus.hibernate.reactive.panache.PanacheRepository;
import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class ProductoReactiveRepository implements PanacheRepository<Producto> {
    public Uni<Producto> findBySku(String sku) {
        return find("sku", sku).firstResult();
    }
    public Uni<Boolean> hayStock(String sku, Integer cantidad) {
        return findBySku(sku)
          .map(producto -> producto != null && producto.stock >= cantidad);
    }
}
