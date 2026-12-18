package org.acme.pedidos;

import org.eclipse.microprofile.faulttolerance.CircuitBreaker;
import org.eclipse.microprofile.faulttolerance.Fallback;
import org.eclipse.microprofile.rest.client.inject.RestClient;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

@ApplicationScoped
public class PedidoService {
    @Inject
    @RestClient
    InventarioClient inventarioClient;

    @CircuitBreaker(requestVolumeThreshold = 4, failureRatio = 0.75, delay = 5000)
    @Fallback(fallbackMethod = "verificarDisponibilidadFallback")
    public boolean verificarDisponibilidad(String sku, int cantidad) {
        InventarioClient.Disponibilidad disponibilidad = inventarioClient.consultarDisponibilidad(sku, cantidad);
        return disponibilidad.disponible();
    }

    public boolean verificarDisponibilidadFallback(String sku, int cantidad) {
        // Implement fallback logic here
        return false;
    }
}
