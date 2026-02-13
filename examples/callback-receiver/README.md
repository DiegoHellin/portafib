# Ejemplo de Receptor de Callback REST para PortaFIB

Este proyecto de ejemplo demuestra cómo implementar un endpoint de callback REST para recibir notificaciones de eventos de PortaFIB.

## Descripción

El código en este directorio proporciona un servicio JAX-RS simple que puede:

1.  Recibir notificaciones `POST` de PortaFIB en formato `application/json`.
2.  Deserializar el cuerpo de la solicitud JSON en un objeto `PortaFIBEvent`.
3.  Registrar la información del evento recibido.
4.  Devolver la respuesta `OK` que PortaFIB espera para confirmar la recepción exitosa.

## Cómo Compilar y Desplegar

Este proyecto está configurado como un proyecto de Maven, lo que facilita su compilación y empaquetado.

### Prerrequisitos

-   Java 8 o superior.
-   Apache Maven.
-   Un servidor de aplicaciones que soporte JAX-RS (como WildFly, Payara, o Apache TomEE).

### Compilación

Para compilar el proyecto y crear un archivo `.war`, ejecuta el siguiente comando desde el directorio `examples/callback-receiver`:

```bash
mvn clean package
```

Esto generará un archivo `callback-receiver.war` en el directorio `target/`.

### Despliegue

Despliega el archivo `callback-receiver.war` en tu servidor de aplicaciones. El método de despliegue puede variar dependiendo del servidor que utilices (por ejemplo, copiándolo al directorio `deployments` en WildFly).

Una vez desplegado, el endpoint de callback estará disponible en una URL como la siguiente:

```
http://tu-servidor:puerto/callback-receiver/api/callback
```

**Nota:** La ruta exacta puede variar dependiendo de la configuración de tu servidor. Es posible que necesites un archivo `web.xml` o una clase de configuración `javax.ws.rs.core.Application` para activar JAX-RS y definir la ruta base de la API (por ejemplo, `/api`).

## Configuración en PortaFIB

Después de desplegar tu endpoint, necesitas configurar la URL del callback en PortaFIB para la aplicación que debe enviar las notificaciones. Asegúrate de que la URL que configures apunte a la ubicación donde tu servicio está desplegado.

## Punto Clave

El aspecto más importante de este ejemplo es la respuesta que devuelve el método `processEvent`:

```java
return Response.status(Response.Status.OK).entity("OK").build();
```

Esta línea asegura que tu servicio devuelva un código de estado HTTP `200 OK` y, crucialmente, que el cuerpo de la respuesta sea **exactamente** la cadena de texto `OK`. Esta es la respuesta que `portafib` espera, y devolver cualquier otra cosa causará el error que has estado experimentando.
