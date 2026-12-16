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


