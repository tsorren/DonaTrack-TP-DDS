package grupo5.common.logging;

import io.opentelemetry.context.Context;
import java.util.Map;
import org.slf4j.MDC;
import org.springframework.core.task.TaskDecorator;
import org.springframework.stereotype.Component;

/**
 * TaskDecorator que propaga el contexto MDC (incluyendo traceId) desde el hilo invocante hacia el
 * hilo del pool asíncrono.
 *
 * <p>También propaga el contexto de OpenTelemetry: sin él, el appender OTLP manda a Loki los logs
 * del hilo asíncrono sin {@code trace_id}, aunque el MDC lo tenga (evidencia de O5, E7).
 */
@Component
public class MdcTaskDecorator implements TaskDecorator {

  @Override
  public Runnable decorate(Runnable tarea) {
    Map<String, String> contextMap = MDC.getCopyOfContextMap();
    Runnable runnable = Context.current().wrap(tarea);
    return () -> {
      try {
        if (contextMap != null) {
          MDC.setContextMap(contextMap);
        } else {
          MDC.clear();
        }
        runnable.run();
      } finally {
        MDC.clear();
      }
    };
  }
}
