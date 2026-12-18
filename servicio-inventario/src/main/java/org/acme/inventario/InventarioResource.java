package org.acme.inventario;

import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/api/v1/inventario")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class InventarioResource {
    @Inject
    ProductoRepository repository;
    @GET
    @Path("/{sku}/disponible")
    public Response disponible(@PathParam("sku") String sku, @QueryParam("cantidad") int cantidad) {
        boolean hay = repository.hayStock(sku, cantidad);
        return Response.ok(new Disponibilidad(sku, cantidad, hay)).build();
    }
    @POST
    @Transactional
    public Response crearProducto(Producto producto) {
        repository.persist(producto);
        return Response.status(Response.Status.CREATED).entity(producto).build();
    }

    public record Disponibilidad(String sku, int cantidad, boolean disponible) {
    }
}
