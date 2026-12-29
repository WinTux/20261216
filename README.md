# Comandos y pasos vistos a lo largo del proyecto

## Creando los proyectos

```bash
mvn io.quarkus.platform:quarkus-maven-plugin:4.0.2:create -DprojectGroupId=org.acme -DprojectArtifactId=servicio-inventario -Dextensions="rest-jackson,hibernate-orm-panache,jdbc-postgresql" -DjavaVersion=25
```
```bash
mvn io.quarkus.platform:quarkus-maven-plugin:4.0.2:create -DprojectGroupId=org.acme -DprojectArtifactId=servicio-pedido -Dextensions="rest-client-jackson,rest-jackson,jdbc-postgresql,hibernate-orm-panache,smallrye-fault-tolerance" -DjavaVersion=25
```
## Ejecutando con perfil de desarrollo
```bash
mvn quarkus:dev
```
Tras esto, Quarkus buscará si el servicio Docker está presente, de ser así levantará un contenedor con PostgreSQL.

# Comandos para probar los servicios

## Para microservicio Inventario

### Registro de productos
```bash
curl -i -X POST http://localhost:8085/api/v1/inventario \
  -H "Content-Type: application/json" \
  -d '{"sku":"PROD-001","nombre":"Teclado Mecánico","stock":50}'

```
```bash
curl -i -X POST http://localhost:8085/api/v1/inventario \
  -H "Content-Type: application/json" \
  -d '{"sku":"PROD-002","nombre": "Mouse Inalámbrico Logitech","stock":120}'

```
```bash
curl -i -X POST http://localhost:8085/api/v1/inventario \
  -H "Content-Type: application/json" \
  -d '{"sku":"PROD-003","nombre":"Monitor LED 24 pulgadas","stock":35}'

```

### Probando petición GET
```bash
curl -i http://localhost:8085/api/v1/inventario/PROD-002/disponible?cantidad=4
```
## Para microservicio Pedido

### Registro de pedidos
```bash
curl -i -X POST http://localhost:8086/api/v1/pedidos \
  -H "Content-Type: application/json" \
  -d '{
    "sku": "PROD-001",
    "cantidad": 2,
    "fechaCreacion": "2026-12-18T10:30:00"
  }'

```
```bash
curl -i -X POST http://localhost:8086/api/v1/pedidos \
  -H "Content-Type: application/json" \
  -d '{
    "sku": "PROD-002",
    "cantidad": 5,
    "fechaCreacion": "2026-12-18T11:45:00"
  }'

```
```bash
curl -i -X POST http://localhost:8086/api/v1/pedidos \
  -H "Content-Type: application/json" \
  -d '{
    "sku": "PROD-003",
    "cantidad": 1,
    "fechaCreacion": "2026-12-18T14:20:00"
  }'

```

# Para pruebas unitarias
Se agrega la dependencia de Mockito manualmente en el pom.xml
```xml
<!-- Source: https://mvnrepository.com/artifact/io.quarkus/quarkus-junit-mockito -->
        <dependency>
            <groupId>io.quarkus</groupId>
            <artifactId>quarkus-junit-mockito</artifactId>
            <version>4.0.2.1</version>
            <scope>test</scope>
        </dependency>
```
Se ejecutan los tests con
```bash
mvn quarkus:test
```
# Integración con Apache Kafka
## Creando el contenedor mediante docker compose
```bash
docker compose up -d
```
## Creando el contenedor mediante comando docker run
```bash
docker run -d --name kafka \
  -p 9092:9092 \
  -e KAFKA_NODE_ID=1 \
  -e KAFKA_PROCESS_ROLES=broker,controller \
  -e KAFKA_CONTROLLER_QUORUM_VOTERS=1@kafka:9093 \
  -e KAFKA_CONTROLLER_LISTENER_NAMES=CONTROLLER \
  -e KAFKA_LISTENERS=PLAINTEXT://:9092,CONTROLLER://:9093 \
  -e KAFKA_ADVERTISED_LISTENERS=PLAINTEXT://localhost:9092 \
  -e KAFKA_LISTENER_SECURITY_PROTOCOL_MAP=PLAINTEXT:PLAINTEXT,CONTROLLER:PLAINTEXT \
  -e KAFKA_INTER_BROKER_LISTENER_NAME=PLAINTEXT \
  -e KAFKA_OFFSETS_TOPIC_REPLICATION_FACTOR=1 \
  -e KAFKA_TRANSACTION_STATE_LOG_REPLICATION_FACTOR=1 \
  -e KAFKA_TRANSACTION_STATE_LOG_MIN_ISR=1 \
  -e KAFKA_GROUP_INITIAL_REBALANCE_DELAY_MS=0 \
  -e KAFKA_NUM_PARTITIONS=1 \
  apache/kafka:4.4.0
```
## Verificando los topics que existen
```bash
docker exec -it kafka /opt/kafka/bin/kafka-topics.sh --bootstrap-server localhost:9092 --list
```
## Para consumir los mensajes desde consola (durante las pruebas)
```bash
docker exec -it kafka /opt/kafka/bin/kafka-console-consumer.sh --bootstrap-server localhost:9092 --topic pedidos-creados --from-beginning
```
## Para ver la cantidad de particiones del topic
```bash
docker exec -it kafka /opt/kafka/bin/kafka-topics.sh --bootstrap-server localhost:9092 --describe --topic pedidos-creados
```

# Enfoque reactivo
Probando los end-points (de servicio-inventario)
```bash
curl -i http://localhost:8085/api/v1/inventario/PROD-002/disponible?cantidad=4
```
```bash
curl -i http://localhost:8085/api/v1/inventario/PROD-002/disponible-reactivo?cantidad=4
```
```bash
curl -i http://localhost:8085/api/v1/inventario/PROD-002/disponible-reactivo-nativo?cantidad=4
```
# Pruebas de concurrencia
## Primera prueba
```bash
ab -n 100 -c 10 "http://localhost:8085/api/v1/inventario/PROD-002/disponible-reactivo?cantidad=4"
```
## Segunda prueba: aumentando la concurrencia
```bash
ab -n 500 -c 10 "http://localhost:8085/api/v1/inventario/PROD-002/disponible-reactivo?cantidad=4"
```
```bash
ab -n 1000 -c 50 "http://localhost:8085/api/v1/inventario/PROD-002/disponible-reactivo?cantidad=4"
```
```bash
ab -n 2000 -c 100 "http://localhost:8085/api/v1/inventario/PROD-002/disponible-reactivo?cantidad=4"
```
## Tercera prueba: Observar Quarkus mientras recibe las solicitudes
Viendo rendimiento de CPU, Mem. RAM y los hilos de ejeucción mediante htop o btop.
## Cuarta prueba:
```bash
ab -n 500 -c 10 "http://localhost:8085/api/v1/inventario/PROD-002/disponible?cantidad=4"
```
```bash
ab -n 1000 -c 50 "http://localhost:8085/api/v1/inventario/PROD-002/disponible?cantidad=4"
```
```bash
ab -n 2000 -c 100 "http://localhost:8085/api/v1/inventario/PROD-002/disponible?cantidad=4"
```

# Para producción
Debes copiar el archivo .enc.ejemplo y renombvrarlo como .env agregando tus credenciales reales.

# Compilando en modo native
Creando la imagen
```bahs
docker build -f src/main/docker/Dockerfile.native -t inventario-native:v1 .
```

Levantando un contenedor
```bash
docker run -i --rm \
  --name inventario-native \
  --network inventario-network \
  -p 8085:8085 \
  -e QUARKUS_PROFILE=prod \
  -e DB_USER=usuario_racoon \
  -e DB_PASSWORD=Mapache+123 \
  -e DB_URL=jdbc:postgresql://postgres:5432/inventario \
  -e DB_URL_REACTIVE=postgresql://postgres:5432/inventario \
  -e KAFKA_BOOTSTRAP_SERVERS=kafka:9094 \
  inventario-native:v1
```
Donde se debe modificar el nombre de la red por el que aparece tras ejecutar `docker network ls` e identificar la red de los servicios (postgres y kafka).

# Health checks

Tras instalar la dependencia quarkus-smallrye-health, Quarkus ya agrega los endpoints siguientes
```bash
http://localhost:8086/q/health/live
http://localhost:8086/q/health/ready
```
