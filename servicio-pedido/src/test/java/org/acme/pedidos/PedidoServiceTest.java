package org.acme.pedidos;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;

import org.eclipse.microprofile.rest.client.inject.RestClient;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import io.quarkus.test.InjectMock;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;

@QuarkusTest
class PedidoServiceTest {
    @InjectMock
    @RestClient
    InventarioClient inventarioClient;

    @Inject
    PedidoService pedidoService;

    @Test
    void verificarDisponibilidad_usaFallback_cuandoClienteFalla(){
        Mockito.when(inventarioClient.consultarDisponibilidad(anyString(), anyInt()))
          .thenThrow(new RuntimeException("Inventario caído"));
        boolean resultado = pedidoService.verificarDisponibilidad("PROD-003", 2);
        assertFalse(resultado);
    }
}
