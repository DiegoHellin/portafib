package es.caib.portafib.examples.callback;

import es.caib.portafib.callback.beans.v1.PortaFIBEvent;

import javax.ws.rs.Consumes;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Ejemplo de un receptor de callbacks REST para PortaFIB.
 *
 * Este endpoint escucha las notificaciones de eventos de PortaFIB,
 * registra la información del evento y devuelve la respuesta "OK"
 * que el sistema espera.
 */
@Path("/callback")
public class CallbackReceiver {

    private static final Logger log = LoggerFactory.getLogger(CallbackReceiver.class);

    /**
     * Procesa los eventos de PortaFIB enviados a través de POST.
     *
     * @param event El objeto PortaFIBEvent recibido en el cuerpo de la solicitud.
     * @return Una respuesta HTTP 200 con la entidad "OK" si el procesamiento es exitoso,
     *         o una respuesta de error si ocurre un problema.
     */
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public Response processEvent(PortaFIBEvent event) {
        try {
            // Log básico para confirmar la recepción del evento.
            // En una implementación real, aquí procesarías el evento
            // según tus necesidades (por ejemplo, actualizar una base de datos).
            log.info("Evento de PortaFIB recibido:");
            log.info("  - Tipo de Evento ID: {}", event.getEventTypeID());
            log.info("  - Fecha del Evento: {}", event.getEventDate());
            log.info("  - ID de Aplicación: {}", event.getApplicationID());
            log.info("  - ID de Entidad: {}", event.getEntityID());

            if (event.getActor() != null) {
                log.info("  - Actor:");
                log.info("    - ID: {}", event.getActor().getId());
                log.info("    - Nombre: {}", event.getActor().getName());
            }

            if (event.getSign() != null) {
                log.info("  - Firma:");
                log.info("    - ID: {}", event.getSign().getSignID());
                log.info("    - Estado: {}", event.getSign().getStatus());
            }

            // Devuelve la respuesta "OK" que PortaFIB espera.
            return Response.status(Response.Status.OK).entity("OK").build();

        } catch (Exception e) {
            // En caso de un error inesperado, registra el error y devuelve
            // una respuesta de error al servidor.
            log.error("Error al procesar el evento de PortaFIB", e);
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                           .entity("Error al procesar el evento: " + e.getMessage())
                           .build();
        }
    }
}
