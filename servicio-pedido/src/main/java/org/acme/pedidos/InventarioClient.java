package org.acme.pedidos;

import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;

@RegisterRestClient(configKey = "inventario-api")
@Path("/api/v1/inventario")
@Produces(MediaType.APPLICATION_JSON)
public interface InventarioClient {
    @GET
    @Path("/{sku}/disponible")
    Disponibilidad consultarDisponibilidad(@PathParam("sku") String sku, @QueryParam("cantidad") int cantidad);
    record Disponibilidad(String sku, int cantidad, boolean disponible) {
    }
}
