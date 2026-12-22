package org.acme.pedidos;

import org.acme.pedidos.PedidoEventPublisher.PedidoCreadoEvent;
import org.eclipse.microprofile.reactive.messaging.Channel;
import org.eclipse.microprofile.reactive.messaging.Emitter;

import io.quarkus.logging.Log;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

@ApplicationScoped
public class PedidoEventPublisher {
    @Inject
    @Channel("pedidos-out")
    Emitter<PedidoCreadoEvent> emitter;
    public void publicar(PedidoCreadoEvent evento){
        Log.infof("Publicando el mensaje %d-$s-$d al broker de Kafka.", evento.pedidoId, evento.sku, evento.cantidad);
        emitter.send(evento);
    }

    public record PedidoCreadoEvent(Long pedidoId, String sku, int cantidad) {}
}
