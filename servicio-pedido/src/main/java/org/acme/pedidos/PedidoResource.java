package org.acme.pedidos;

import java.time.LocalDateTime;

import io.quarkus.logging.Log;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/api/v1/pedidos")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class PedidoResource {
    @Inject
    PedidoService pedidoService;
    @Inject
    PedidoEventPublisher eventPublisher;

    @POST
    @Transactional
    public Response crearPedido(Pedido pedido) {
        if(!pedidoService.verificarDisponibilidad(pedido.sku, pedido.cantidad)){
            return Response.status(Response.Status.CONFLICT)
            .entity("Stock insuficiente o servicio-inventario no disponible.").build();
        }
        pedido.fechaCreacion = LocalDateTime.now();
        pedido.persist();
        Log.infof("Pedido creado sku=%s cantidad=%d", pedido.sku, pedido.cantidad);
        eventPublisher.publicar(new PedidoEventPublisher.PedidoCreadoEvent(pedido.id,pedido.sku,pedido.cantidad));
        Log.debug("Se llamó a 'publicar' de PedidoEventPublisher");
        return Response.status(Response.Status.CREATED).entity(pedido).build();
    }

    @GET
    @Path("/contar/{sku}")
    public long contarPedidosPorSku(@PathParam("sku") String sku) {
        return Pedido.contarPorSku(sku);
    }
}
