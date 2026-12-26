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

import org.acme.inventario.InventarioResource.Disponibilidad;

import io.quarkus.hibernate.reactive.panache.common.WithTransaction;
import io.quarkus.logging.Log;
import io.smallrye.common.annotation.Blocking;
import io.smallrye.mutiny.Uni;

@Path("/api/v1/inventario")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class InventarioResource {
    @Inject
    ProductoRepository repository;
    @Inject
    ProductoReactiveRepository reactiveRepository;
    @GET
    @Path("/{sku}/disponible")
    public Response disponible(@PathParam("sku") String sku, @QueryParam("cantidad") int cantidad) {
        Log.infof("Consulta de stock recibida para sku=%s, cantidad=%d.%n", sku, cantidad);
        boolean hay = repository.hayStock(sku, cantidad);
        if(hay){
            Log.debugf("Stock suficiente para sku=%s cantidad=%d%n", sku, cantidad);
        }
        else{
            Log.warnf("Stock insuficiente àra sku=%s cantidad=%d", sku, cantidad);
        }
        return Response.ok(new Disponibilidad(sku, cantidad, hay)).build();
    }
    @GET
    @Path("/{sku}/disponible-reactivo")
    @Blocking
    public Uni<Disponibilidad> disponibleReactivo(@PathParam("sku") String sku, @QueryParam("cantidad") int cantidad){
        return Uni.createFrom().item(() -> repository.hayStock(sku, cantidad))
          .map(hay -> new Disponibilidad(sku, cantidad, hay));
    }
    @GET
    @Path("/{sku}/disponible-reactivo-nativo")
    public Uni<Disponibilidad> disponibleReactivoNativo(@PathParam("sku") String sku, @QueryParam("cantidad") int cantidad){
        return reactiveRepository.hayStock(sku, cantidad)
          .map(hay -> new Disponibilidad(sku, cantidad, hay));
    }
    @POST
    @Transactional
    public Response crearProducto(Producto producto) {
        Log.infof("Registro de producto sku=%s nombre=%s stock=%d", producto.sku, producto.nombre, producto.stock);
        repository.persist(producto);
        return Response.status(Response.Status.CREATED).entity(producto).build();
    }
    @POST
    @Path("/r")
    @WithTransaction
    public Uni<Response> crearProductoReactivo(Producto producto) {
        Log.infof("Registro de producto en modo reactivo sku=%s nombre=%s stock=%d", producto.sku, producto.nombre, producto.stock);
        return reactiveRepository.persist(producto)
          .replaceWith(
            Response.status(Response.Status.CREATED)
              .entity(producto)
              .build()
          );
    }
    public record Disponibilidad(String sku, int cantidad, boolean disponible) {
    }
}
