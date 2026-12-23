package org.acme.inventario;

import org.eclipse.microprofile.reactive.messaging.Incoming;

import io.quarkus.logging.Log;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

@ApplicationScoped
public class ActualizadorStock {
    @Inject
    ProductoRepository repository;

    @Incoming("pedidos-in")
    @Transactional
    public void actualizarStock(PedidoCreadoEvent event){
        Log.infof("Se consume un mensaje del broker de Kafka: %s-%s-%d", event.pedidoId(), event.sku(), event.cantidad());
        repository.findBySku(event.sku()).ifPresent(p -> {
            p.stock -= event.cantidad();
        });

    }
}
