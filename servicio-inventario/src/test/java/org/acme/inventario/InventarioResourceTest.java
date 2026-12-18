package org.acme.inventario;

import org.junit.jupiter.api.Test;

import io.quarkus.test.InjectMock;
import io.quarkus.test.junit.QuarkusTest;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.is;
import org.mockito.Mockito;

@QuarkusTest
class InventarioResourceTest {
    @InjectMock
    ProductoRepository repository;
    @Test
    void disponible_devuelveTrue_cuandoHayStock(){
        Mockito.when(repository.hayStock(anyString(), anyInt())).thenReturn(true);

        given()
          .queryParam("cantidad", 4)
        .when()
          .get("/api/v1/inventario/PROD-002/disponible")
        .then()
           .statusCode(200)
           .body("disponible", is(true));
    }
}
