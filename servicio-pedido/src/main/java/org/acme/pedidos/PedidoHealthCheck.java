package org.acme.pedidos;

import org.eclipse.microprofile.health.HealthCheck;
import org.eclipse.microprofile.health.HealthCheckResponse;
import org.eclipse.microprofile.health.Readiness;
@Readiness
public class PedidoHealthCheck implements HealthCheck{

    @Override
    public HealthCheckResponse call() {
        long cantidad = 6; // Acá se podría usar una instancia de repositorio y llamar a repository.count();
        return HealthCheckResponse.named("pedido-db")
        .up().withData("pedidos", cantidad)
        .build();
    }

}
