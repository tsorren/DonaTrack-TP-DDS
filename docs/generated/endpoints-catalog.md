# Catálogo Unificado de Endpoints REST — DonaTrack

> **Fuente Canónica:** Especificaciones OpenAPI 3.0 en [`docs/arquitectura/contratos/`](../arquitectura/contratos/)
> **Total de Endpoints:** 135

<!-- AUTO-GENERATED: DO NOT EDIT MANUALLY -->

## Microservicio: DonaTrack - Donaciones Service API (`openapi-donaciones.yaml`)

* **Versión:** `1.14.0`
* **Descripción:** >-
* **Servidor Local:** `http://localhost:8080`

| Método | Path | Operación | Request Body | Códigos de Respuesta |
|:---:|---|---|---|---|
| `GET` | `/donaciones-independientes` | `listarDonacionesIndependientes` | `-` | `200 (DonacionIndependienteResponseDTO), 400 (-)` |
| `GET` | `/donaciones-independientes/conteos` | `contarDonacionesDeEntidad` | `-` | `200 (ConteosDeEntidadDTO), 400 (-), 403 (-)` |
| `GET` | `/donaciones-independientes/{id}` | `obtenerDonacionIndependientePorId` | `-` | `200 (DonacionIndependienteResponseDTO), 404 (-)` |
| `PATCH` | `/donaciones-independientes/{id}/estado` | `cambiarEstadoDonacionIndependiente` | `CambioEstadoDonacionIndependienteRequestDTO` | `200 (DonacionIndependienteResponseDTO), 400 (-), 409 (-)` |
| `POST` | `/api/donaciones` | `registrarDonacion` | `DonacionInputDTO` | `201 (DonacionOutputDTO), 400 (-), 409 (-)` |
| `GET` | `/api/donaciones` | `listarDonaciones` | `-` | `200 (DonacionOutputDTO), 400 (-)` |
| `GET` | `/api/donaciones/resumen` | `obtenerResumenAdmin` | `-` | `200 (ResumenAdminDTO), 401 (-), 403 (-)` |
| `GET` | `/api/donaciones/resumen/evolucion` | `obtenerEvolucionAdmin` | `-` | `200 (EvolucionAdminDTO), 401 (-), 403 (-)` |
| `POST` | `/api/donaciones/fotos` | `solicitarSubidaFoto` | `SolicitudSubidaFotoInputDTO` | `200 (SubidaFotoOutputDTO), 400 (-)` |
| `GET` | `/api/donaciones/contadores` | `obtenerContadoresPublicos` | `-` | `200 (ContadoresPublicosDTO)` |
| `GET` | `/api/donaciones/destacadas` | `listarDestacadas` | `-` | `200 (DonacionDestacadaDTO), 400 (-)` |
| `GET` | `/api/donaciones/{id}` | `obtenerDonacionPorId` | `-` | `200 (DonacionOutputDTO), 404 (-)` |
| `POST` | `/api/necesidades` | `registrarNecesidad` | `NecesidadDTO` | `201 (NecesidadDTO), 400 (-), 409 (-)` |
| `GET` | `/api/necesidades` | `listarNecesidades` | `-` | `200 (NecesidadDTO), 400 (-)` |
| `GET` | `/api/necesidades/publicas` | `listarNecesidadesPublicas` | `-` | `200 (NecesidadPublicaDTO)` |
| `GET` | `/api/necesidades/{id}` | `obtenerNecesidadPorId` | `-` | `200 (NecesidadDTO), 404 (-)` |
| `PUT` | `/api/necesidades/{id}` | `actualizarNecesidad` | `NecesidadDTO` | `200 (NecesidadDTO), 400 (-), 404 (-), 409 (-)` |
| `DELETE` | `/api/necesidades/{id}` | `eliminarNecesidad` | `-` | `204 (-), 404 (-)` |
| `GET` | `/api/necesidades/{id}/periodos` | `listarPeriodosDeNecesidad` | `-` | `200 (PeriodoNecesidadDTO), 404 (-)` |
| `POST` | `/api/asignaciones/ejecuciones` | `ejecutarAsignacion` | `-` | `201 (PropuestaDTO)` |
| `GET` | `/api/asignaciones/ejecuciones` | `historialEjecucionesAsignacion` | `-` | `200 (-), 400 (-)` |
| `GET` | `/api/asignaciones/propuestas` | `listarPropuestasAsignacion` | `-` | `200 (PropuestaDTO), 400 (-)` |
| `GET` | `/api/asignaciones/propuestas/resumen` | `resumenPropuestasAsignacion` | `-` | `200 (ResumenPropuestasDTO)` |
| `GET` | `/api/asignaciones/donaciones` | `listarDonacionesEnPropuestas` | `-` | `200 (DonacionEnPropuestasDTO), 400 (-)` |
| `PUT` | `/api/asignaciones/propuestas/{id}/estado` | `actualizarEstadoPropuesta` | `-` | `200 (-), 400 (-), 409 (-)` |
| `POST` | `/api/entidades` | `registrarEntidadBeneficiaria` | `EntidadBeneficiariaInput` | `200 (-), 201 (-), 400 (-), 404 (-), 409 (-)` |
| `GET` | `/api/entidades` | `listarEntidadesBeneficiarias` | `-` | `200 (-), 400 (-)` |
| `GET` | `/api/entidades/publicas` | `listarEntidadesPublicas` | `-` | `200 (EntidadPublicaDTO), 400 (-)` |
| `GET` | `/api/entidades/{id}` | `obtenerEntidadPorId` | `-` | `200 (-), 404 (-)` |
| `PUT` | `/api/entidades/{id}` | `actualizarEntidad` | `-` | `200 (-), 400 (-), 404 (-), 409 (-)` |
| `DELETE` | `/api/entidades/{id}` | `eliminarEntidad` | `-` | `204 (-), 404 (-)` |
| `POST` | `/api/donantes` | `registrarDonante` | `-` | `200 (-), 201 (-), 404 (-), 409 (-)` |
| `GET` | `/api/donantes` | `listarDonantes` | `-` | `200 (DonanteOutputDTO), 400 (-)` |
| `GET` | `/api/donantes/{id}` | `obtenerDonantePorId` | `-` | `200 (-), 404 (-)` |
| `DELETE` | `/api/donantes/{id}` | `eliminarDonante` | `-` | `204 (-), 404 (-)` |
| `GET` | `/api/donantes/{id}/entidades` | `listarEntidadesParaDonante` | `-` | `200 (EntidadParaDonanteDTO), 400 (-), 401 (-), 403 (-), 404 (-)` |
| `PATCH` | `/api/donantes/{id}/preferencias` | `actualizarPreferenciasDonante` | `PreferenciasDonanteDTO` | `200 (-), 400 (-), 403 (-), 404 (-)` |
| `GET` | `/api/donantes/archivos` | `listarArchivosDonantes` | `-` | `200 (ArchivoDonantesResponse), 400 (-), 401 (-), 403 (-)` |
| `POST` | `/api/donantes/archivos` | `cargarArchivoDonantes` | `-` | `202 (ArchivoDonantesResponse), 400 (-), 413 (-), 415 (-)` |
| `GET` | `/api/donantes/archivos/{id}` | `obtenerArchivoDonantes` | `-` | `200 (ArchivoDonantesResponse), 404 (-)` |
| `GET` | `/api/donantes/archivos/{id}/filas-con-error` | `listarFilasConErrorDelArchivo` | `-` | `200 (FilaConErrorResponse), 400 (-), 404 (-)` |
| `GET` | `/api/actividad` | `listarActividad` | `-` | `200 (ActividadResponse), 400 (-), 401 (-), 403 (-)` |
| `POST` | `/api/actividad` | `anotarActividad` | `AnotacionActividad` | `201 (ActividadResponse), 400 (-), 401 (-), 403 (-)` |
| `GET` | `/api/categorias` | `listarCategorias` | `-` | `200 (-)` |
| `POST` | `/api/categorias` | `crearCategoria` | `-` | `201 (-)` |
| `GET` | `/api/categorias/{id}` | `obtenerCategoria` | `-` | `200 (-), 404 (-)` |
| `PUT` | `/api/categorias/{id}` | `actualizarCategoria` | `-` | `200 (-), 404 (-)` |
| `DELETE` | `/api/categorias/{id}` | `eliminarCategoria` | `-` | `200 (-), 404 (-), 409 (-)` |
| `GET` | `/api/subcategorias` | `listarSubcategorias` | `-` | `200 (-)` |
| `POST` | `/api/subcategorias` | `crearSubcategoria` | `-` | `201 (-)` |
| `GET` | `/api/subcategorias/{id}` | `obtenerSubcategoria` | `-` | `200 (-), 404 (-)` |
| `PUT` | `/api/subcategorias/{id}` | `actualizarSubcategoria` | `-` | `200 (-), 404 (-)` |
| `DELETE` | `/api/subcategorias/{id}` | `eliminarSubcategoria` | `-` | `200 (-), 404 (-), 409 (-)` |
| `POST` | `/api/subcategorias/{id}/aliases` | `agregarAliasSubcategoria` | `AliasSubcategoriaInputDTO` | `200 (SubcategoriaOutputDTO), 400 (-), 404 (-)` |
| `DELETE` | `/api/subcategorias/{id}/aliases/{alias}` | `quitarAliasSubcategoria` | `-` | `200 (SubcategoriaOutputDTO), 404 (-)` |
| `GET` | `/api/items-normalizados/pendientes` | `listarItemsNormalizadosPendientes` | `-` | `200 (ItemDonacionNormalizadoOutputDTO)` |
| `GET` | `/api/items-normalizados/{id}` | `obtenerItemNormalizadoPorId` | `-` | `200 (ItemDonacionNormalizadoOutputDTO), 404 (-)` |
| `PATCH` | `/api/items-normalizados/{id}` | `actualizarEstadoItemNormalizado` | `ItemDonacionNormalizadoPatchDTO` | `200 (ItemDonacionNormalizadoOutputDTO), 400 (-), 404 (-)` |
| `GET` | `/api/personas` | `listarPersonasDonaciones` | `-` | `200 (-), 400 (PersonaOutputDTO)` |
| `POST` | `/api/personas` | `crearPersonaDonaciones` | `PersonaInputDTO` | `201 (PersonaOutputDTO), 400 (-)` |
| `PUT` | `/api/personas/{id}` | `actualizarPersonaDonaciones` | `PersonaInputDTO` | `200 (PersonaOutputDTO), 400 (-), 404 (-), 409 (-)` |
| `DELETE` | `/api/personas/{id}` | `eliminarPersonaDonaciones` | `-` | `204 (-), 404 (-)` |
| `GET` | `/api/personas/{id}/legales` | `consultarLegales` | `-` | `200 (LegalesDTO), 403 (-), 404 (-)` |
| `PUT` | `/api/personas/{id}/legales` | `aceptarLegales` | `AceptarLegalesDTO` | `200 (LegalesDTO), 400 (-), 403 (-), 404 (-)` |
| `GET` | `/api/personas/{id}/solicitud-entidad` | `consultarSolicitudEntidad` | `-` | `200 (SolicitudEntidadDTO), 401 (-), 403 (-), 404 (-), 409 (-)` |
| `PUT` | `/api/personas/{id}/solicitud-entidad` | `corregirSolicitudEntidad` | `SolicitudEntidadDTO` | `200 (SolicitudEntidadDTO), 400 (-), 401 (-), 403 (-), 404 (-), 409 (-)` |
| `GET` | `/api/logistica/proveedores` | `listarProveedoresLogistica` | `-` | `200 (ProveedorLogisticaDTO), 401 (-)` |
| `PUT` | `/api/logistica/proveedor-preferido` | `cambiarProveedorLogisticaPreferido` | `PreferenciaProveedorRequestDTO` | `200 (ProveedorLogisticaDTO), 400 (-), 401 (-)` |

## Microservicio: DonaTrack - Incentivos Service API (`openapi-incentivos.yaml`)

* **Versión:** `1.1.0`
* **Descripción:** API REST para gamificación, misiones por Template Method, asignación de insignias y cómputo de ranking mensual de donantes.
* **Servidor Local:** `http://localhost:8082`

| Método | Path | Operación | Request Body | Códigos de Respuesta |
|:---:|---|---|---|---|
| `GET` | `/api/incentivos/ranking/ultimo` | `obtenerUltimoRanking` | `-` | `200 (RankingMensualDTO), 204 (-)` |
| `GET` | `/api/incentivos/ranking/historial` | `obtenerHistorialRankings` | `-` | `200 (RankingMensualDTO), 400 (-)` |
| `POST` | `/api/incentivos/ranking/calcular` | `calcularRanking` | `-` | `200 (RankingMensualDTO)` |
| `GET` | `/api/incentivos/ranking/posicion/{donanteId}` | `obtenerPosicionRanking` | `-` | `200 (-), 204 (-)` |
| `GET` | `/api/incentivos/ranking/{periodo}` | `obtenerRankingPorPeriodo` | `-` | `200 (RankingMensualDTO), 400 (-), 404 (-)` |
| `POST` | `/api/incentivos/donantes/{donanteId}` | `registrarDonanteIncentivos` | `RegistrarDonanteRequest` | `201 (DonanteRegistradoDTO), 400 (-)` |
| `DELETE` | `/api/incentivos/donantes/{donanteId}` | `darDeBajaDonanteIncentivos` | `-` | `204 (-), 404 (-)` |
| `PATCH` | `/api/incentivos/donantes/{donanteId}` | `modificarDonanteIncentivos` | `ModificarDonanteRequest` | `200 (-), 400 (-), 404 (-)` |
| `GET` | `/api/incentivos/donantes/{donanteId}` | `obtenerDonantePerfil` | `-` | `200 (DonantePerfilDTO), 404 (-)` |
| `GET` | `/api/incentivos/donantes/{donanteId}/ascensos` | `obtenerAscensosDonante` | `-` | `200 (CambioCategoriaDTO), 404 (-)` |
| `GET` | `/api/incentivos/donantes/{donanteId}/metricas` | `obtenerMetricasDonante` | `-` | `200 (-), 404 (-)` |
| `GET` | `/api/incentivos/admin/resumen` | `obtenerResumenSistema` | `-` | `200 (-)` |
| `GET` | `/api/incentivos/donantes/{donanteId}/misiones` | `obtenerMisionesDonante` | `-` | `200 (MisionDTO), 404 (-)` |
| `GET` | `/api/incentivos/donantes/{donanteId}/insignias` | `obtenerInsigniasDonante` | `-` | `200 (InsigniaDTO)` |
| `PUT` | `/api/incentivos/donantes/{donanteId}/insignias/{nombreInsignia}/visibilidad` | `configurarVisibilidadInsignia` | `-` | `200 (-)` |
| `POST` | `/api/incentivos/donaciones` | `procesarNuevaDonacion` | `NuevaDonacionRequest` | `200 (-)` |
| `POST` | `/api/incentivos/donaciones/exitosa` | `procesarDonacionExitosa` | `DonacionExitosaRequest` | `200 (-)` |
| `POST` | `/api/incentivos/evaluaciones-inactividad` | `ejecutarEvaluacionInactividad` | `-` | `200 (-)` |
| `POST` | `/api/incentivos/verificaciones-racha` | `ejecutarVerificacionRachas` | `-` | `200 (-)` |

## Microservicio: DonaTrack - Logística Service API (`openapi-logistica.yaml`)

* **Versión:** `1.13.0`
* **Descripción:** API REST para planificación de rutas de transporte, seguimiento por paradas planificadas, asignación de choferes, mapa público de donaciones entregadas y trazabilidad de entregas.
* **Servidor Local:** `http://localhost:8083`

| Método | Path | Operación | Request Body | Códigos de Respuesta |
|:---:|---|---|---|---|
| `POST` | `/api/entregas` | `crearEntrega` | `CrearEntregaRequestDTO` | `201 (EntregaResponseDTO), 400 (-), 409 (-)` |
| `GET` | `/api/entregas` | `listarEntregas` | `-` | `200 (EntregaResponseDTO)` |
| `GET` | `/api/entregas/mapa` | `listarMapaPublico` | `-` | `200 (EntregaMapaPublicoResponseDTO), 400 (-)` |
| `GET` | `/api/entregas/seguimiento/donaciones/{idDonacion}` | `obtenerSeguimientoPorDonacion` | `-` | `200 (SeguimientoEntregaResponseDTO), 404 (-)` |
| `GET` | `/api/entregas/seguimiento/beneficiarios/{idBeneficiaria}` | `listarSeguimientoPorBeneficiaria` | `-` | `200 (SeguimientoEntregaResponseDTO), 400 (-)` |
| `GET` | `/api/entregas/seguimiento/donantes/{donanteId}` | `listarSeguimientoPorDonante` | `-` | `200 (SeguimientoEntregaResponseDTO), 400 (-)` |
| `GET` | `/api/entregas/{id}` | `obtenerEntregaPorId` | `-` | `200 (EntregaResponseDTO), 404 (-)` |
| `PATCH` | `/api/entregas/{id}/estado` | `cambiarEstadoEntrega` | `CambioEstadoEntregaRequestDTO` | `200 (EntregaResponseDTO), 400 (-), 404 (-)` |
| `PATCH` | `/api/entregas/{id}/fotos` | `adjuntarFotoRecepcion` | `AdjuntarFotoRecepcionRequestDTO` | `200 (EntregaResponseDTO), 400 (-), 404 (-)` |
| `POST` | `/api/entregas/{id}/fotos` | `subirFotosRecepcion` | `-` | `201 (FotoRecepcionSubidaDTO), 400 (-), 404 (-), 409 (-), 413 (-), 415 (-)` |
| `GET` | `/api/entregas/{id}/fotos/{fotoId}` | `leerFotoRecepcion` | `-` | `302 (-), 404 (-)` |
| `GET` | `/api/entregas/{id}/fotos/{fotoId}/publica` | `leerFotoRecepcionPublica` | `-` | `302 (-), 404 (-)` |
| `GET` | `/api/entregas/{id}/historial` | `obtenerHistorialEntrega` | `-` | `200 (CambioEstadoEntregaResponseDTO), 404 (-)` |
| `GET` | `/api/rutas` | `listarRutas` | `-` | `200 (RutaResponseDTO)` |
| `GET` | `/api/rutas/{id}` | `obtenerRutaPorId` | `-` | `200 (RutaResponseDTO), 404 (-)` |
| `GET` | `/api/rutas/{id}/entregas` | `obtenerRutaConEntregas` | `-` | `200 (RutaConEntregasResponseDTO), 404 (-)` |
| `POST` | `/api/rutas/{id}/entregas` | `agregarEntregaRuta` | `AgregarEntregaRutaRequestDTO` | `201 (RutaResponseDTO), 400 (-), 404 (-)` |
| `PATCH` | `/api/rutas/{id}/estado` | `cambiarEstadoRuta` | `CambioEstadoRutaRequestDTO` | `200 (RutaResponseDTO), 400 (-), 404 (-)` |
| `POST` | `/api/camiones` | `registrarCamion` | `CamionRequestDTO` | `201 (CamionResponseDTO), 400 (-)` |
| `GET` | `/api/camiones` | `listarCamiones` | `-` | `200 (CamionResponseDTO)` |
| `GET` | `/api/camiones/{id}` | `obtenerCamionPorId` | `-` | `200 (CamionResponseDTO), 404 (-)` |
| `DELETE` | `/api/camiones/{id}` | `darDeBajaCamion` | `-` | `204 (-), 404 (-)` |
| `PATCH` | `/api/camiones/{id}/estado` | `cambiarEstadoCamion` | `CambioEstadoCamionRequestDTO` | `200 (CamionResponseDTO), 400 (-), 404 (-)` |
| `POST` | `/api/choferes` | `registrarChofer` | `ChoferRequestDTO` | `201 (ChoferResponseDTO), 400 (-)` |
| `GET` | `/api/choferes` | `listarChoferes` | `-` | `200 (ChoferResponseDTO)` |
| `GET` | `/api/choferes/{id}` | `obtenerChoferPorId` | `-` | `200 (ChoferResponseDTO), 404 (-)` |
| `DELETE` | `/api/choferes/{id}` | `darDeBajaChofer` | `-` | `204 (-), 404 (-)` |
| `PATCH` | `/api/choferes/{id}/estado` | `cambiarEstadoChofer` | `CambioEstadoChoferRequestDTO` | `200 (ChoferResponseDTO), 400 (-), 404 (-)` |
| `POST` | `/api/logistica/planificaciones/ejecuciones` | `iniciarPlanificacionManual` | `-` | `202 (-)` |
| `GET` | `/api/logistica/planificaciones/{id}` | `obtenerSolicitudPlanificacion` | `-` | `200 (SolicitudPlanificacionResponseDTO), 404 (-)` |
| `POST` | `/api/logistica/resultados` | `procesarCallbackPlanificacion` | `CallbackPlanificacionRequestDTO` | `200 (SolicitudPlanificacionResponseDTO)` |
| `POST` | `/api/logistica/callback/rutas` | `procesarCallbackRutasAlias` | `CallbackPlanificacionRequestDTO` | `200 (SolicitudPlanificacionResponseDTO)` |

## Microservicio: DonaTrack - Notificaciones Service API (`openapi-notificaciones.yaml`)

* **Versión:** `1.4.0`
* **Descripción:** API REST para despacho de alertas multicanal (Email, WhatsApp, SMS), sincronización idempotente de personas replicadas y gestión de historial de notificaciones.
* **Servidor Local:** `http://localhost:8081`

| Método | Path | Operación | Request Body | Códigos de Respuesta |
|:---:|---|---|---|---|
| `POST` | `/notificaciones` | `procesarEventoNotificable` | `EventoNotificableDTO` | `202 (-), 400 (-)` |
| `POST` | `/api/notificaciones/eventos` | `procesarEventoNotificableApi` | `EventoNotificableDTO` | `202 (-), 400 (-)` |
| `GET` | `/notificaciones/persona/{personaId}` | `obtenerNotificacionesPorPersona` | `-` | `200 (NotificacionDTO), 400 (ErrorResponse)` |
| `GET` | `/api/notificaciones/persona/{personaId}` | `obtenerNotificacionesPorPersonaApi` | `-` | `200 (NotificacionDTO), 400 (ErrorResponse)` |
| `GET` | `/api/notificaciones` | `obtenerNotificaciones` | `-` | `200 (NotificacionDTO), 400 (-)` |
| `GET` | `/api/notificaciones/{id}` | `obtenerNotificacionPorId` | `-` | `200 (NotificacionDTO), 404 (-)` |
| `GET` | `/api/notificaciones/persona/{personaId}/no-leidas/conteo` | `contarNoLeidas` | `-` | `200 (-)` |
| `PATCH` | `/api/notificaciones/{id}/leida` | `marcarLeida` | `-` | `200 (NotificacionDTO), 404 (-)` |
| `PATCH` | `/api/notificaciones/persona/{personaId}/marcar-todas-leidas` | `marcarTodasComoLeidas` | `-` | `204 (-)` |
| `PUT` | `/api/notificaciones/personas` | `sincronizarPersona` | `PersonaReplicaDTO` | `200 (-), 400 (-)` |
| `GET` | `/api/notificaciones/personas/{id}` | `obtenerPersona` | `-` | `200 (PersonaReplicaDTO), 404 (-)` |
| `DELETE` | `/api/notificaciones/personas/{id}` | `anonimizarPersona` | `-` | `204 (-)` |
| `POST` | `/api/contacto` | `recibirMensajeContacto` | `MensajeContactoInputDTO` | `200 (-), 201 (NumeroMensajeDTO), 400 (ErrorResponse), 429 (ErrorResponse)` |
| `GET` | `/api/contacto` | `listarMensajesContacto` | `-` | `200 (MensajeContactoDTO), 400 (-)` |
| `GET` | `/api/contacto/{numero}` | `obtenerMensajeContacto` | `-` | `200 (MensajeContactoDTO), 404 (-)` |
| `POST` | `/api/contacto/{numero}/respuesta` | `responderMensajeContacto` | `RespuestaContactoInputDTO` | `200 (MensajeContactoDTO), 400 (-), 404 (-)` |

---
*Generado mecánicamente por DonaTrack Knowledge Engine.*
