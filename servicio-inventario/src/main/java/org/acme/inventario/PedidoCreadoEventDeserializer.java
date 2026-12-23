package org.acme.inventario;

import org.apache.kafka.common.serialization.Deserializer;

import com.fasterxml.jackson.databind.ObjectMapper;

import io.quarkus.logging.Log;

public class PedidoCreadoEventDeserializer implements Deserializer{
    private final ObjectMapper mapper = new ObjectMapper();
    @Override
    public PedidoCreadoEvent deserialize(String topic, byte[] dato) {
        if(dato == null | dato.length == 0){
            return null;
        }
        try{
            Log.infof("Se intenta mapear un byte[] a PedidoCreadoEvent: %s", dato);
            return mapper.readValue(dato, PedidoCreadoEvent.class);
        }catch(Exception e){
            Log.errorf("No se pudo mapear el arreglo de byte[] a PedidoCreadoEvent: %s", dato);
            throw new RuntimeException("Error al r¡deserializar PedidoCreadoEvent", e);
        }
    }

}
