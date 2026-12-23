package org.acme.inventario;

public record PedidoCreadoEvent(Long pedidoId, String sku, int cantidad) {}