package org.acme.pedidos;

import java.time.LocalDateTime;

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
    @POST
    @Transactional
    public Response crearPedido(Pedido pedido) {
        pedido.fechaCreacion = LocalDateTime.now();
        pedido.persist();
        return Response.status(Response.Status.CREATED).entity(pedido).build();
    }

    @GET
    @Path("/contar/{sku}")
    public long contarPedidosPorSku(@PathParam("sku") String sku) {
        return Pedido.contarPorSku(sku);
    }
}
