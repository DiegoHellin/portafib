# Explicación del Callback REST de Notificación de Firma

Cuando un documento es firmado a través de PortaFIB, el sistema puede notificar a una URL de callback predefinida mediante una petición REST. Esta notificación informa sobre el evento de firma completada y proporciona detalles de la misma.

## Estructura de la Petición REST

La petición de callback se realiza a través de una petición HTTP con las siguientes características:

*   **Método HTTP:** `POST`
*   **Cabeceras:**
    *   `Content-Type: application/json`
    *   `User-Agent`: Puede variar, pero a menudo identificará al servicio de firma (ej. `PortaFIB-Callback/1.0`).
*   **Cuerpo de la Petición:** Un objeto JSON que contiene la información del evento de firma.

## Ejemplo de un Cuerpo de Petición (Payload)

A continuación, se muestra un ejemplo del JSON que se enviaría a la URL de callback. Este ejemplo se basa en el archivo `ejemplo_callback_firma.json`.

```json
{
  "event_id": "evt_k1j2h3g4f5",
  "event_type": "signature_request.signed",
  "event_timestamp": "2023-11-21T18:45:00Z",
  "data": {
    "signature_request": {
      "id": "req_abc123xyz",
      "status": "completed",
      "document": {
        "id": "doc_456def",
        "name": "Acuerdo de Nivel de Servicio.pdf",
        "download_url": "https://api.serviciodefirma.com/v2/documents/doc_456def/download"
      }
    },
    "signer": {
      "id": "signer_789ghi",
      "name": "Ana García",
      "email": "ana.garcia@cliente.com"
    },
    "metadata": {
      "user_id": "u_112233",
      "order_id": "ORD-2023-987"
    }
  }
}
```

## Descripción de los Campos del JSON

### Campos Principales

*   `event_id` (string): Un identificador único para el evento. Útil para evitar el procesamiento duplicado de notificaciones.
*   `event_type` (string): El tipo de evento que ha ocurrido. En este caso, `signature_request.signed` indica que una petición de firma ha sido completada.
*   `event_timestamp` (string): La fecha y hora en formato ISO 8601 (UTC) en que ocurrió el evento.

### Objeto `data`

El objeto `data` contiene la información específica del evento.

#### `signature_request`

*   `id` (string): Identificador único de la petición de firma.
*   `status` (string): El estado actual de la petición. `completed` significa que el proceso de firma ha finalizado.
*   `document`: Un objeto que contiene los detalles del documento firmado.
    *   `id` (string): Identificador único del documento.
    *   `name` (string): El nombre del archivo del documento.
    *   `download_url` (string): Una URL desde la cual se puede descargar el documento firmado. **Nota:** Esta URL suele ser temporal y puede requerir autenticación.

#### `signer`

*   `id` (string): Identificador único del firmante.
*   `name` (string): Nombre del firmante.
*   `email` (string): Correo electrónico del firmante.

#### `metadata`

*   `metadata` (object): Un objeto que puede contener datos adicionales que se enviaron con la petición de firma original. Es útil para asociar la firma con objetos de negocio en tu aplicación.
    *   `user_id` (string): ID de usuario en tu sistema.
    *   `order_id` (string): ID de un pedido relacionado.

## Consideraciones de Seguridad para el Endpoint de Callback

Es crucial asegurar el endpoint que recibe estas notificaciones para garantizar la integridad y autenticidad de los datos.

1.  **Usar HTTPS:** El endpoint de callback debe utilizar siempre HTTPS para cifrar los datos en tránsito.
2.  **Verificación de la Petición:**
    *   **Firma de la Petición (Webhook Signing):** El servicio de firma puede incluir una cabecera `X-Signature` (o similar) que contenga una firma HMAC de la petición. Tu endpoint debería verificar esta firma utilizando un secreto compartido para asegurar que la petición proviene de una fuente confiable.
    *   **Validación de `event_id`:** Almacena los `event_id` de las notificaciones procesadas para evitar ataques de repetición.
    *   **Lista de IPs permitidas (Whitelisting):** Si es posible, restringe el acceso a tu endpoint de callback a las direcciones IP del servicio de firma.

## Flujo de Trabajo Típico al Recibir un Callback

1.  **Recepción:** Tu endpoint recibe la petición `POST`.
2.  **Verificación (Opcional pero Recomendado):** Verifica la firma de la petición si el servicio la proporciona.
3.  **Respuesta Inmediata:** Responde con un código de estado `200 OK` tan pronto como sea posible para indicar que has recibido la notificación. Esto evita que el servicio de firma reintente el envío.
4.  **Procesamiento Asíncrono:** Procesa la lógica de negocio (ej. actualizar el estado de un pedido, notificar a un usuario) en segundo plano para evitar timeouts.
