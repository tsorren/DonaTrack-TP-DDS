package grupo5.donaciones.config;

import grupo5.donaciones.dto.comunicaciones.EventoDonacionAsignadaV1;
import grupo5.donaciones.dto.comunicaciones.EventoDonacionEnCaminoV1;
import grupo5.donaciones.dto.comunicaciones.EventoDonacionEntregaFallidaV1;
import grupo5.donaciones.dto.comunicaciones.EventoDonacionRecibidaV1;
import grupo5.donaciones.dto.comunicaciones.EventoDonacionSegmentadaV1;
import grupo5.donaciones.dto.comunicaciones.EventoDonacionVencidaV1;
import grupo5.donaciones.dto.comunicaciones.EventoDonanteDadoDeBajaV1;
import grupo5.donaciones.dto.comunicaciones.EventoDonanteRegistradoV1;
import grupo5.donaciones.dto.comunicaciones.EventoEntregaCancelada;
import grupo5.donaciones.dto.comunicaciones.EventoEntregaCanceladaV1;
import grupo5.donaciones.dto.comunicaciones.EventoEntregaEnPuerta;
import grupo5.donaciones.dto.comunicaciones.EventoEntregaExitosa;
import grupo5.donaciones.dto.comunicaciones.EventoEntregaFallida;
import grupo5.donaciones.dto.comunicaciones.EventoEntregaSolicitadaV1;
import grupo5.donaciones.dto.comunicaciones.EventoImportacionTerminadaV1;
import grupo5.donaciones.dto.comunicaciones.EventoPersonaSincronizadaV1;
import grupo5.donaciones.dto.comunicaciones.EventoRutaAsignada;
import grupo5.donaciones.dto.comunicaciones.EventoRutaIniciada;
import java.util.HashMap;
import java.util.Map;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.DefaultClassMapper;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tools.jackson.databind.json.JsonMapper;

@Configuration
public class RabbitMQConfig {

  // Exchanges
  public static final String EXCHANGE_LOGISTICA = "logistica.exchange";
  public static final String EXCHANGE_DONACIONES = "donaciones.exchange";

  // Colas suscriptoras desde logistica-service
  public static final String QUEUE_RUTA_ASIGNADA = "donaciones.ruta.asignada";
  public static final String QUEUE_RUTA_INICIADA = "donaciones.ruta.iniciada";
  public static final String QUEUE_ENTREGA_EXITOSA = "donaciones.entrega.exitosa";
  public static final String QUEUE_ENTREGA_FALLIDA = "donaciones.entrega.fallida";
  public static final String QUEUE_ENTREGA_CANCELADA = "donaciones.entrega.cancelada";
  public static final String QUEUE_ENTREGA_EN_PUERTA = "donaciones.entrega.en-puerta";

  // Concurrencia de los oyentes de esas seis colas: un consumidor por réplica. Entre réplicas, cada
  // cola tiene un solo consumidor activo (x-single-active-consumer) y los demás quedan de reserva,
  // así los eventos de una cola se procesan en el orden en que llegaron (ADR de Swarm, E7-S01d-2).
  public static final String CONCURRENCIA_CONSUMIDOR_UNICO = "1";

  // Routing Keys emitidas hacia donaciones.exchange
  public static final String ROUTING_KEY_DONACION_SEGMENTADA = "donacion.segmentada.v1";
  public static final String ROUTING_KEY_DONACION_ASIGNADA = "donacion.asignada.v1";
  public static final String ROUTING_KEY_DONACION_EN_CAMINO = "donacion.en-camino.v1";
  public static final String ROUTING_KEY_DONACION_RECIBIDA = "donacion.recibida.v1";
  public static final String ROUTING_KEY_DONACION_ENTREGA_FALLIDA = "donacion.entrega-fallida.v1";
  public static final String ROUTING_KEY_DONACION_VENCIDA = "donacion.vencida.v1";
  public static final String ROUTING_KEY_DONANTE_REGISTRADO = "donante.registrado.v1";
  public static final String ROUTING_KEY_DONANTE_DADO_DE_BAJA = "donante.dado-de-baja.v1";
  public static final String ROUTING_KEY_PERSONA_SINCRONIZADA = "persona.sincronizada.v1";
  public static final String ROUTING_KEY_IMPORTACION_TERMINADA = "importacion.terminada.v1";

  // Comando dirigido a un proveedor de logística: entrega.solicitada.<proveedorId>.v1. El alias de
  // tipo es fijo y no depende del proveedor, para que el mapeo clase -> __TypeId__ no sea ambiguo.
  public static final String TYPE_ID_ENTREGA_SOLICITADA = "entrega.solicitada.v1";

  // HB-19: segundo comando del broker, entrega.cancelada.<proveedorId>.v1, con su alias fijo
  public static final String TYPE_ID_ENTREGA_CANCELADA = "entrega.cancelada.v1";

  // Identidad de quien publica un evento de vuelta en logistica.exchange: el id del proveedor y
  // un token propio de ese proveedor (donatrack.logistica.proveedor.<id>.token-vuelta).
  public static final String HEADER_PROVEEDOR_ID = "X-Proveedor-Id";
  public static final String HEADER_PROVEEDOR_TOKEN = "X-Proveedor-Token";

  public static String routingKeyEntregaSolicitada(String proveedorId) {
    return "entrega.solicitada." + proveedorId + ".v1";
  }

  public static String routingKeyEntregaCancelada(String proveedorId) {
    return "entrega.cancelada." + proveedorId + ".v1";
  }

  // --- Exchanges ---
  @Bean
  public TopicExchange logisticaExchange() {
    return new TopicExchange(EXCHANGE_LOGISTICA, true, false);
  }

  @Bean
  public TopicExchange donacionesExchange() {
    return new TopicExchange(EXCHANGE_DONACIONES, true, false);
  }

  // --- Colas ---
  // Agregar o quitar el argumento a una cola que ya existe en el broker da PRECONDITION_FAILED: el
  // despliegue la borra antes (docs/arquitectura/eventos-amqp.md, "Consumidor único activo").
  private static Queue colaConConsumidorUnico(String nombre) {
    return QueueBuilder.durable(nombre).singleActiveConsumer().build();
  }

  @Bean
  public Queue queueRutaAsignada() {
    return colaConConsumidorUnico(QUEUE_RUTA_ASIGNADA);
  }

  @Bean
  public Queue queueRutaIniciada() {
    return colaConConsumidorUnico(QUEUE_RUTA_INICIADA);
  }

  @Bean
  public Queue queueEntregaExitosa() {
    return colaConConsumidorUnico(QUEUE_ENTREGA_EXITOSA);
  }

  @Bean
  public Queue queueEntregaFallida() {
    return colaConConsumidorUnico(QUEUE_ENTREGA_FALLIDA);
  }

  // --- Bindings ---
  @Bean
  public Binding bindingRutaAsignada(Queue queueRutaAsignada, TopicExchange logisticaExchange) {
    return BindingBuilder.bind(queueRutaAsignada).to(logisticaExchange).with("ruta.asignada");
  }

  @Bean
  public Binding bindingRutaIniciada(Queue queueRutaIniciada, TopicExchange logisticaExchange) {
    return BindingBuilder.bind(queueRutaIniciada).to(logisticaExchange).with("ruta.iniciada");
  }

  @Bean
  public Binding bindingEntregaExitosa(Queue queueEntregaExitosa, TopicExchange logisticaExchange) {
    return BindingBuilder.bind(queueEntregaExitosa).to(logisticaExchange).with("entrega.exitosa");
  }

  @Bean
  public Binding bindingEntregaFallida(Queue queueEntregaFallida, TopicExchange logisticaExchange) {
    return BindingBuilder.bind(queueEntregaFallida).to(logisticaExchange).with("entrega.fallida");
  }

  @Bean
  public Queue queueEntregaCancelada() {
    return colaConConsumidorUnico(QUEUE_ENTREGA_CANCELADA);
  }

  @Bean
  public Binding bindingEntregaCancelada(
      Queue queueEntregaCancelada, TopicExchange logisticaExchange) {
    return BindingBuilder.bind(queueEntregaCancelada)
        .to(logisticaExchange)
        .with("entrega.cancelada");
  }

  @Bean
  public Queue queueEntregaEnPuerta() {
    return colaConConsumidorUnico(QUEUE_ENTREGA_EN_PUERTA);
  }

  @Bean
  public Binding bindingEntregaEnPuerta(
      Queue queueEntregaEnPuerta, TopicExchange logisticaExchange) {
    return BindingBuilder.bind(queueEntregaEnPuerta)
        .to(logisticaExchange)
        .with("entrega.en-puerta");
  }

  // --- Serialización JSON y Templates ---
  @Bean
  public DefaultClassMapper classMapper() {
    DefaultClassMapper classMapper = new DefaultClassMapper();
    classMapper.setTrustedPackages("*");
    Map<String, Class<?>> idClassMapping = new HashMap<>();
    idClassMapping.put(ROUTING_KEY_DONACION_SEGMENTADA, EventoDonacionSegmentadaV1.class);
    idClassMapping.put(ROUTING_KEY_DONACION_ASIGNADA, EventoDonacionAsignadaV1.class);
    idClassMapping.put(ROUTING_KEY_DONACION_EN_CAMINO, EventoDonacionEnCaminoV1.class);
    idClassMapping.put(ROUTING_KEY_DONACION_RECIBIDA, EventoDonacionRecibidaV1.class);
    idClassMapping.put(ROUTING_KEY_DONACION_ENTREGA_FALLIDA, EventoDonacionEntregaFallidaV1.class);
    idClassMapping.put(ROUTING_KEY_DONACION_VENCIDA, EventoDonacionVencidaV1.class);
    idClassMapping.put(ROUTING_KEY_DONANTE_REGISTRADO, EventoDonanteRegistradoV1.class);
    idClassMapping.put(ROUTING_KEY_DONANTE_DADO_DE_BAJA, EventoDonanteDadoDeBajaV1.class);
    idClassMapping.put(ROUTING_KEY_PERSONA_SINCRONIZADA, EventoPersonaSincronizadaV1.class);
    idClassMapping.put(ROUTING_KEY_IMPORTACION_TERMINADA, EventoImportacionTerminadaV1.class);
    idClassMapping.put(TYPE_ID_ENTREGA_SOLICITADA, EventoEntregaSolicitadaV1.class);
    idClassMapping.put(TYPE_ID_ENTREGA_CANCELADA, EventoEntregaCanceladaV1.class);
    idClassMapping.put("ruta.asignada", EventoRutaAsignada.class);
    idClassMapping.put("ruta.iniciada", EventoRutaIniciada.class);
    idClassMapping.put("entrega.exitosa", EventoEntregaExitosa.class);
    idClassMapping.put("entrega.fallida", EventoEntregaFallida.class);
    idClassMapping.put("entrega.cancelada", EventoEntregaCancelada.class);
    idClassMapping.put("entrega.en-puerta", EventoEntregaEnPuerta.class);
    classMapper.setIdClassMapping(idClassMapping);
    return classMapper;
  }

  @Bean
  public JacksonJsonMessageConverter messageConverter(DefaultClassMapper classMapper) {
    JsonMapper mapper = JsonMapper.builder().build();
    JacksonJsonMessageConverter converter = new JacksonJsonMessageConverter(mapper);
    converter.setClassMapper(classMapper);
    return converter;
  }

  @Bean
  public RabbitTemplate rabbitTemplate(
      ConnectionFactory connectionFactory, JacksonJsonMessageConverter messageConverter) {
    RabbitTemplate template = new RabbitTemplate(connectionFactory);
    template.setMessageConverter(messageConverter);
    return template;
  }

  @Bean
  public SimpleRabbitListenerContainerFactory rabbitListenerContainerFactory(
      ConnectionFactory connectionFactory, JacksonJsonMessageConverter messageConverter) {
    SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();
    factory.setConnectionFactory(connectionFactory);
    factory.setMessageConverter(messageConverter);
    // Cada mensaje abre un span que adopta su X-Trace-Id (XTraceIdPropagator de common-lib):
    // así los logs del listener llegan a Loki con trace_id y el tramo se ve en Tempo.
    factory.setObservationEnabled(true);
    return factory;
  }
}
