-- DonaTrack: estructura de las bases de PostgreSQL, sin datos.
-- Sale de aplicar las migraciones de cada servicio sobre un PostgreSQL 16 vacío (2026-12-12).
-- Se carga con: psql -U postgres -f estructura.sql
--
-- PostgreSQL database dump
--

\restrict cotOV49VdQObYbTjr6wdsrLd9bUQMs4y4RnjLJMnF9ooYEsT0jzRtTK0I2pZJW7

-- Dumped from database version 16.16
-- Dumped by pg_dump version 16.16

SET statement_timeout = 0;
SET lock_timeout = 0;
SET idle_in_transaction_session_timeout = 0;
SET client_encoding = 'UTF8';
SET standard_conforming_strings = on;
SELECT pg_catalog.set_config('search_path', '', false);
SET check_function_bodies = false;
SET xmloption = content;
SET client_min_messages = warning;
SET row_security = off;

--
-- Name: donaciones; Type: DATABASE; Schema: -; Owner: -
--

CREATE DATABASE donaciones WITH TEMPLATE = template0 ENCODING = 'UTF8' LOCALE_PROVIDER = libc LOCALE = 'en_US.utf8';


\unrestrict cotOV49VdQObYbTjr6wdsrLd9bUQMs4y4RnjLJMnF9ooYEsT0jzRtTK0I2pZJW7
\connect donaciones
\restrict cotOV49VdQObYbTjr6wdsrLd9bUQMs4y4RnjLJMnF9ooYEsT0jzRtTK0I2pZJW7

SET statement_timeout = 0;
SET lock_timeout = 0;
SET idle_in_transaction_session_timeout = 0;
SET client_encoding = 'UTF8';
SET standard_conforming_strings = on;
SELECT pg_catalog.set_config('search_path', '', false);
SET check_function_bodies = false;
SET xmloption = content;
SET client_min_messages = warning;
SET row_security = off;

--
-- Name: donaciones; Type: SCHEMA; Schema: -; Owner: -
--

CREATE SCHEMA donaciones;


--
-- Name: unaccent; Type: EXTENSION; Schema: -; Owner: -
--

CREATE EXTENSION IF NOT EXISTS unaccent WITH SCHEMA donaciones;


--
-- Name: EXTENSION unaccent; Type: COMMENT; Schema: -; Owner: -
--

COMMENT ON EXTENSION unaccent IS 'text search dictionary that removes accents';


SET default_tablespace = '';

SET default_table_access_method = heap;

--
-- Name: aceptacion_legales; Type: TABLE; Schema: donaciones; Owner: -
--

CREATE TABLE donaciones.aceptacion_legales (
    id uuid NOT NULL,
    persona_id uuid NOT NULL,
    version integer NOT NULL,
    aceptada_en timestamp without time zone NOT NULL
);


--
-- Name: actividad_administracion; Type: TABLE; Schema: donaciones; Owner: -
--

CREATE TABLE donaciones.actividad_administracion (
    id uuid NOT NULL,
    ocurrio_en timestamp without time zone NOT NULL,
    autor text NOT NULL,
    accion character varying(40) NOT NULL,
    objeto_id text,
    detalle character varying(200),
    CONSTRAINT actividad_administracion_accion_check CHECK (((accion)::text = ANY ((ARRAY['PROPUESTA_APROBADA'::character varying, 'PROPUESTA_DESCARTADA'::character varying, 'ASIGNACION_CORRIDA'::character varying, 'DONACION_REGISTRADA'::character varying, 'DONACION_VENCIDA'::character varying, 'DONANTE_REGISTRADO'::character varying, 'IMPORTACION_SUBIDA'::character varying, 'ORGANIZACION_APROBADA'::character varying, 'ORGANIZACION_REGISTRADA'::character varying, 'ADMINISTRADOR_DADO_DE_ALTA'::character varying, 'CONTRASENA_PROVISORIA_NUEVA'::character varying, 'CAMION_AGREGADO'::character varying, 'CAMION_DESHABILITADO'::character varying, 'CAMION_HABILITADO'::character varying])::text[])))
);


--
-- Name: alias; Type: TABLE; Schema: donaciones; Owner: -
--

CREATE TABLE donaciones.alias (
    id uuid NOT NULL,
    id_subcategoria uuid NOT NULL,
    alias text NOT NULL
);


--
-- Name: archivo; Type: TABLE; Schema: donaciones; Owner: -
--

CREATE TABLE donaciones.archivo (
    id uuid NOT NULL,
    path text NOT NULL,
    estado_archivo character varying(30) NOT NULL,
    total_filas integer,
    creadas integer DEFAULT 0 NOT NULL,
    actualizadas integer DEFAULT 0 NOT NULL,
    con_error integer DEFAULT 0 NOT NULL,
    ultimos text,
    nombre_original character varying(255),
    subido_en timestamp without time zone,
    CONSTRAINT archivo_estado_archivo_check CHECK (((estado_archivo)::text = ANY ((ARRAY['PENDIENTE'::character varying, 'PROCESANDO'::character varying, 'PROCESADO'::character varying, 'PROCESADO_CON_ERRORES'::character varying, 'ERROR'::character varying])::text[])))
);


--
-- Name: archivo_fila_error; Type: TABLE; Schema: donaciones; Owner: -
--

CREATE TABLE donaciones.archivo_fila_error (
    id bigint NOT NULL,
    id_archivo uuid NOT NULL,
    linea integer NOT NULL,
    motivo character varying(40) NOT NULL,
    codigo character varying(20),
    CONSTRAINT archivo_fila_error_motivo_check CHECK (((motivo)::text = ANY ((ARRAY['FORMATO_INVALIDO'::character varying, 'DATOS_INVALIDOS'::character varying, 'DONANTE_DADO_DE_BAJA'::character varying, 'PERSONA_DUPLICADA_EN_CONFLICTO'::character varying, 'ERROR_INESPERADO'::character varying])::text[])))
);


--
-- Name: archivo_fila_error_id_seq; Type: SEQUENCE; Schema: donaciones; Owner: -
--

CREATE SEQUENCE donaciones.archivo_fila_error_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: archivo_fila_error_id_seq; Type: SEQUENCE OWNED BY; Schema: donaciones; Owner: -
--

ALTER SEQUENCE donaciones.archivo_fila_error_id_seq OWNED BY donaciones.archivo_fila_error.id;


--
-- Name: cambio_estado_donacion; Type: TABLE; Schema: donaciones; Owner: -
--

CREATE TABLE donaciones.cambio_estado_donacion (
    id uuid NOT NULL,
    id_donacion uuid NOT NULL,
    estado_anterior character varying(20),
    estado_nuevo character varying(20) NOT NULL,
    "timestamp" timestamp without time zone NOT NULL,
    CONSTRAINT cambio_estado_donacion_estado_anterior_check CHECK (((estado_anterior)::text = ANY ((ARRAY['CARGADA'::character varying, 'NORMALIZADA'::character varying, 'SEGMENTADA'::character varying])::text[]))),
    CONSTRAINT cambio_estado_donacion_estado_nuevo_check CHECK (((estado_nuevo)::text = ANY ((ARRAY['CARGADA'::character varying, 'NORMALIZADA'::character varying, 'SEGMENTADA'::character varying])::text[])))
);


--
-- Name: cambio_estado_donacion_independiente; Type: TABLE; Schema: donaciones; Owner: -
--

CREATE TABLE donaciones.cambio_estado_donacion_independiente (
    id uuid NOT NULL,
    id_donacion_independiente uuid NOT NULL,
    id_estado_anterior uuid,
    id_estado_nuevo uuid NOT NULL,
    "timestamp" timestamp without time zone NOT NULL,
    actor text,
    justificacion text
);


--
-- Name: categoria; Type: TABLE; Schema: donaciones; Owner: -
--

CREATE TABLE donaciones.categoria (
    id uuid NOT NULL,
    nombre text NOT NULL,
    con_uso boolean NOT NULL,
    con_vencimiento boolean NOT NULL,
    tipo_unidad character varying(20) NOT NULL,
    CONSTRAINT categoria_tipo_unidad_check CHECK (((tipo_unidad)::text = ANY ((ARRAY['UNIDADES'::character varying, 'KILOGRAMO'::character varying, 'LITROS'::character varying, 'METRO'::character varying, 'METRO_CUADRADO'::character varying, 'METRO_CUBICO'::character varying])::text[])))
);


--
-- Name: correo; Type: TABLE; Schema: donaciones; Owner: -
--

CREATE TABLE donaciones.correo (
    id uuid NOT NULL,
    direccion_correo text
);


--
-- Name: deposito; Type: TABLE; Schema: donaciones; Owner: -
--

CREATE TABLE donaciones.deposito (
    id uuid NOT NULL,
    id_direccion uuid NOT NULL,
    nombre text NOT NULL
);


--
-- Name: direccion; Type: TABLE; Schema: donaciones; Owner: -
--

CREATE TABLE donaciones.direccion (
    id uuid NOT NULL,
    calle text NOT NULL,
    altura integer NOT NULL,
    piso integer,
    departamento text,
    codigo_postal text NOT NULL,
    localidad text NOT NULL,
    provincia text NOT NULL,
    pais text NOT NULL
);


--
-- Name: donacion; Type: TABLE; Schema: donaciones; Owner: -
--

CREATE TABLE donaciones.donacion (
    id uuid NOT NULL,
    id_donante uuid NOT NULL,
    descripcion text NOT NULL,
    fecha timestamp without time zone NOT NULL,
    estado_donacion character varying(20) NOT NULL,
    id_deposito_donde_esta uuid,
    nombre_oculto boolean DEFAULT false NOT NULL,
    CONSTRAINT donacion_estado_donacion_check CHECK (((estado_donacion)::text = ANY ((ARRAY['CARGADA'::character varying, 'NORMALIZADA'::character varying, 'SEGMENTADA'::character varying])::text[])))
);


--
-- Name: donacion_independiente; Type: TABLE; Schema: donaciones; Owner: -
--

CREATE TABLE donaciones.donacion_independiente (
    id uuid NOT NULL,
    id_donacion uuid NOT NULL,
    estado_actual character varying(25) NOT NULL,
    id_necesidad uuid,
    fecha_registro timestamp without time zone NOT NULL,
    id_beneficiario_asignado uuid,
    id_periodo uuid,
    version bigint DEFAULT 0 NOT NULL,
    cantidad_no_recibida integer,
    fecha_entrega timestamp without time zone,
    cancelacion_pedida boolean DEFAULT false NOT NULL,
    CONSTRAINT ck_donacion_cantidad_no_recibida CHECK (((cantidad_no_recibida IS NULL) OR (cantidad_no_recibida > 0))),
    CONSTRAINT ck_donacion_independiente_periodo_con_necesidad CHECK (((id_periodo IS NULL) OR (id_necesidad IS NOT NULL))),
    CONSTRAINT donacion_independiente_estado_actual_check CHECK (((estado_actual)::text = ANY ((ARRAY['EN_DEPOSITO'::character varying, 'ASIGNACION_REALIZADA'::character varying, 'LISTA_PARA_ENTREGAR'::character varying, 'EN_TRASLADO'::character varying, 'EN_PUERTA'::character varying, 'ENTREGADA'::character varying, 'ENTREGA_FALLIDA'::character varying, 'VENCIDA'::character varying])::text[])))
);


--
-- Name: donante; Type: TABLE; Schema: donaciones; Owner: -
--

CREATE TABLE donaciones.donante (
    id uuid NOT NULL,
    activo boolean DEFAULT true NOT NULL,
    mostrar_nombre boolean DEFAULT true NOT NULL,
    fecha_alta timestamp without time zone DEFAULT now() NOT NULL
);


--
-- Name: entidad_beneficiaria; Type: TABLE; Schema: donaciones; Owner: -
--

CREATE TABLE donaciones.entidad_beneficiaria (
    id uuid NOT NULL,
    activo boolean DEFAULT true NOT NULL
);


--
-- Name: estado_donacion_independiente; Type: TABLE; Schema: donaciones; Owner: -
--

CREATE TABLE donaciones.estado_donacion_independiente (
    id uuid NOT NULL,
    id_donacion_independiente uuid NOT NULL,
    tipo character varying(25) NOT NULL,
    patente_camion text,
    replanificable_hasta timestamp without time zone,
    CONSTRAINT estado_donacion_independiente_tipo_check CHECK (((tipo)::text = ANY ((ARRAY['EN_DEPOSITO'::character varying, 'ASIGNACION_REALIZADA'::character varying, 'LISTA_PARA_ENTREGAR'::character varying, 'EN_TRASLADO'::character varying, 'EN_PUERTA'::character varying, 'ENTREGADA'::character varying, 'ENTREGA_FALLIDA'::character varying, 'VENCIDA'::character varying])::text[])))
);


--
-- Name: evento_consumido; Type: TABLE; Schema: donaciones; Owner: -
--

CREATE TABLE donaciones.evento_consumido (
    id uuid NOT NULL,
    event_type text NOT NULL,
    queue_name text,
    business_id uuid,
    id_donacion_independiente uuid,
    fecha_procesamiento timestamp without time zone NOT NULL
);


--
-- Name: foto_recepcion_donacion_independiente; Type: TABLE; Schema: donaciones; Owner: -
--

CREATE TABLE donaciones.foto_recepcion_donacion_independiente (
    id_donacion_independiente uuid NOT NULL,
    orden integer NOT NULL,
    url text NOT NULL
);


--
-- Name: humana; Type: TABLE; Schema: donaciones; Owner: -
--

CREATE TABLE donaciones.humana (
    id uuid NOT NULL,
    nombre text NOT NULL,
    apellido text NOT NULL,
    genero character varying(20),
    representante_de uuid,
    fecha_nacimiento date,
    CONSTRAINT humana_genero_check CHECK (((genero)::text = ANY ((ARRAY['PREFIERO_NO_DECIR'::character varying, 'HOMBRE'::character varying, 'MUJER'::character varying, 'NO_BINARIO'::character varying])::text[])))
);


--
-- Name: item_donacion; Type: TABLE; Schema: donaciones; Owner: -
--

CREATE TABLE donaciones.item_donacion (
    id uuid NOT NULL,
    id_donacion uuid NOT NULL,
    descripcion text NOT NULL,
    foto_url text,
    fecha_vencimiento date,
    estado character varying(20),
    peso_unitario numeric(12,3) NOT NULL,
    volumen_unitario numeric(12,3) NOT NULL,
    cantidad bigint NOT NULL,
    CONSTRAINT item_donacion_estado_check CHECK (((estado)::text = ANY ((ARRAY['NUEVO'::character varying, 'USADO'::character varying, 'DESGASTADO'::character varying])::text[]))),
    CONSTRAINT item_donacion_peso_unitario_check CHECK ((peso_unitario > (0)::numeric)),
    CONSTRAINT item_donacion_volumen_unitario_check CHECK ((volumen_unitario > (0)::numeric))
);


--
-- Name: item_donacion_independiente; Type: TABLE; Schema: donaciones; Owner: -
--

CREATE TABLE donaciones.item_donacion_independiente (
    id uuid NOT NULL,
    id_donacion_independiente uuid NOT NULL,
    id_item_normalizado uuid NOT NULL,
    cantidad bigint NOT NULL,
    bien_descripcion text NOT NULL,
    orden integer DEFAULT 0 NOT NULL,
    CONSTRAINT ck_item_donacion_independiente_orden CHECK ((orden >= 0)),
    CONSTRAINT item_donacion_independiente_cantidad_check CHECK ((cantidad > 0))
);


--
-- Name: item_donacion_normalizado; Type: TABLE; Schema: donaciones; Owner: -
--

CREATE TABLE donaciones.item_donacion_normalizado (
    id uuid NOT NULL,
    id_donacion uuid NOT NULL,
    cantidad bigint NOT NULL,
    segmentado boolean DEFAULT false NOT NULL,
    bien_nombre text,
    bien_descripcion text NOT NULL,
    foto_url text,
    fecha_vencimiento date,
    estado character varying(20),
    peso_unitario numeric(12,3) NOT NULL,
    volumen_unitario numeric(12,3) NOT NULL,
    id_subcategoria uuid NOT NULL,
    confianza_normalizacion double precision NOT NULL,
    estado_normalizacion character varying(20) NOT NULL,
    CONSTRAINT item_donacion_normalizado_estado_check CHECK (((estado)::text = ANY ((ARRAY['NUEVO'::character varying, 'USADO'::character varying, 'DESGASTADO'::character varying])::text[]))),
    CONSTRAINT item_donacion_normalizado_estado_normalizacion_check CHECK (((estado_normalizacion)::text = ANY ((ARRAY['PENDIENTE_REVISION'::character varying, 'ACEPTADO'::character varying, 'RECHAZADO'::character varying])::text[]))),
    CONSTRAINT item_donacion_normalizado_peso_unitario_check CHECK ((peso_unitario > (0)::numeric)),
    CONSTRAINT item_donacion_normalizado_volumen_unitario_check CHECK ((volumen_unitario > (0)::numeric))
);


--
-- Name: juridica; Type: TABLE; Schema: donaciones; Owner: -
--

CREATE TABLE donaciones.juridica (
    id uuid NOT NULL,
    razon_social text NOT NULL,
    tipo_juridico character varying(20) NOT NULL,
    rubro text NOT NULL,
    CONSTRAINT juridica_tipo_juridico_check CHECK (((tipo_juridico)::text = ANY ((ARRAY['GUBERNAMENTAL'::character varying, 'ONG'::character varying, 'EMPRESA'::character varying, 'INSTITUCION'::character varying])::text[])))
);


--
-- Name: medio_de_contacto; Type: TABLE; Schema: donaciones; Owner: -
--

CREATE TABLE donaciones.medio_de_contacto (
    id uuid NOT NULL,
    id_persona uuid NOT NULL,
    es_predeterminado boolean DEFAULT false NOT NULL
);


--
-- Name: necesidad; Type: TABLE; Schema: donaciones; Owner: -
--

CREATE TABLE donaciones.necesidad (
    id uuid NOT NULL,
    tipo_necesidad character varying(20) NOT NULL,
    subcategoria_id uuid NOT NULL,
    entidad_beneficiaria_id uuid NOT NULL,
    cantidad_necesitada bigint NOT NULL,
    descripcion character varying(500) NOT NULL,
    fecha_inicio timestamp without time zone NOT NULL,
    activa boolean DEFAULT true NOT NULL,
    periodo character varying(20),
    version bigint DEFAULT 0 NOT NULL,
    fecha_limite date,
    cantidad_anterior bigint,
    fecha_ultimo_cambio date,
    CONSTRAINT necesidad_cantidad_anterior_check CHECK (((cantidad_anterior IS NULL) OR (cantidad_anterior > 0)))
);


--
-- Name: outbox_logistica; Type: TABLE; Schema: donaciones; Owner: -
--

CREATE TABLE donaciones.outbox_logistica (
    id uuid NOT NULL,
    id_solicitud_entrega uuid NOT NULL,
    proveedor_id text NOT NULL,
    payload jsonb NOT NULL,
    trace_id text,
    proximo_intento timestamp without time zone NOT NULL,
    estado character varying(20) NOT NULL,
    intentos integer NOT NULL,
    max_intentos integer NOT NULL,
    tipo character varying(20) DEFAULT 'SOLICITUD'::character varying NOT NULL,
    CONSTRAINT outbox_logistica_estado_check CHECK (((estado)::text = ANY ((ARRAY['PENDIENTE'::character varying, 'PUBLICADO'::character varying, 'FALLIDO'::character varying])::text[]))),
    CONSTRAINT outbox_logistica_intentos_check CHECK ((intentos >= 0)),
    CONSTRAINT outbox_logistica_max_intentos_check CHECK ((max_intentos >= 1)),
    CONSTRAINT outbox_logistica_tipo_check CHECK (((tipo)::text = ANY ((ARRAY['SOLICITUD'::character varying, 'CANCELACION'::character varying])::text[])))
);


--
-- Name: periodo_necesidad; Type: TABLE; Schema: donaciones; Owner: -
--

CREATE TABLE donaciones.periodo_necesidad (
    id uuid NOT NULL,
    necesidad_id uuid NOT NULL,
    fecha_inicio timestamp without time zone NOT NULL,
    fecha_fin timestamp without time zone NOT NULL,
    cantidad_objetivo bigint NOT NULL
);


--
-- Name: persona; Type: TABLE; Schema: donaciones; Owner: -
--

CREATE TABLE donaciones.persona (
    id uuid NOT NULL,
    tipo_persona character varying(10) NOT NULL,
    id_direccion uuid,
    tipo_documento character varying(15),
    nro_documento text,
    CONSTRAINT persona_tipo_documento_check CHECK (((tipo_documento)::text = ANY ((ARRAY['DNI'::character varying, 'PASAPORTE'::character varying, 'LIBRETA'::character varying, 'CUIT'::character varying])::text[]))),
    CONSTRAINT persona_tipo_persona_check CHECK (((tipo_persona)::text = ANY ((ARRAY['HUMANA'::character varying, 'JURIDICA'::character varying])::text[])))
);


--
-- Name: posible_fragmentacion; Type: TABLE; Schema: donaciones; Owner: -
--

CREATE TABLE donaciones.posible_fragmentacion (
    id uuid NOT NULL,
    id_propuesta uuid NOT NULL,
    id_donacion_independiente uuid NOT NULL,
    cantidad integer NOT NULL,
    CONSTRAINT posible_fragmentacion_cantidad_check CHECK ((cantidad > 0))
);


--
-- Name: propuesta; Type: TABLE; Schema: donaciones; Owner: -
--

CREATE TABLE donaciones.propuesta (
    id uuid NOT NULL,
    id_necesidad_que_satisface uuid NOT NULL,
    estado character varying(20) NOT NULL,
    fecha_creacion timestamp without time zone NOT NULL,
    decidida_por text,
    fecha_decision timestamp without time zone,
    motivo_descarte text,
    CONSTRAINT propuesta_estado_check CHECK (((estado)::text = ANY ((ARRAY['PENDIENTE'::character varying, 'APROBADA'::character varying, 'DESCARTADA'::character varying])::text[])))
);


--
-- Name: shedlock; Type: TABLE; Schema: donaciones; Owner: -
--

CREATE TABLE donaciones.shedlock (
    name character varying(64) NOT NULL,
    lock_until timestamp without time zone NOT NULL,
    locked_at timestamp without time zone NOT NULL,
    locked_by character varying(255) NOT NULL
);


--
-- Name: solicitud_entrega; Type: TABLE; Schema: donaciones; Owner: -
--

CREATE TABLE donaciones.solicitud_entrega (
    id uuid NOT NULL,
    id_donacion_independiente uuid NOT NULL,
    proveedor_actual text,
    estado character varying(20) NOT NULL,
    ronda integer NOT NULL,
    fecha_creacion timestamp without time zone NOT NULL,
    proveedores_descartados text[] DEFAULT '{}'::text[] NOT NULL,
    CONSTRAINT solicitud_entrega_estado_check CHECK (((estado)::text = ANY ((ARRAY['PENDIENTE'::character varying, 'ENVIADA'::character varying, 'FALLIDA'::character varying, 'CANCELADA'::character varying])::text[]))),
    CONSTRAINT solicitud_entrega_ronda_check CHECK ((ronda >= 1))
);


--
-- Name: subcategoria; Type: TABLE; Schema: donaciones; Owner: -
--

CREATE TABLE donaciones.subcategoria (
    id uuid NOT NULL,
    id_categoria uuid NOT NULL,
    nombre text NOT NULL,
    unidad character varying(20),
    CONSTRAINT subcategoria_unidad_check CHECK (((unidad IS NULL) OR ((unidad)::text = ANY ((ARRAY['UNIDADES'::character varying, 'KILOGRAMO'::character varying, 'LITROS'::character varying, 'METRO'::character varying, 'METRO_CUADRADO'::character varying, 'METRO_CUBICO'::character varying])::text[]))))
);


--
-- Name: sugerencia_propuesta; Type: TABLE; Schema: donaciones; Owner: -
--

CREATE TABLE donaciones.sugerencia_propuesta (
    id_propuesta uuid NOT NULL,
    algoritmo character varying(30) NOT NULL,
    puesto integer NOT NULL,
    de_cuantas integer NOT NULL,
    eligio_las_donaciones boolean NOT NULL,
    CONSTRAINT ck_sugerencia_propuesta_puesto CHECK ((de_cuantas >= puesto)),
    CONSTRAINT sugerencia_propuesta_algoritmo_check CHECK (((algoritmo)::text = ANY ((ARRAY['COMPATIBILIDAD_SEMANTICA'::character varying, 'PRIORIDAD_SUBATENDIDOS'::character varying])::text[]))),
    CONSTRAINT sugerencia_propuesta_puesto_check CHECK ((puesto >= 1))
);


--
-- Name: telefono; Type: TABLE; Schema: donaciones; Owner: -
--

CREATE TABLE donaciones.telefono (
    id uuid NOT NULL,
    caracteristica text,
    codigo_area text,
    numero text,
    tipo_telefono character varying(10) DEFAULT 'ESTANDAR'::character varying NOT NULL,
    CONSTRAINT telefono_tipo_telefono_check CHECK (((tipo_telefono)::text = ANY ((ARRAY['WHATSAPP'::character varying, 'ESTANDAR'::character varying])::text[])))
);


--
-- Name: archivo_fila_error id; Type: DEFAULT; Schema: donaciones; Owner: -
--

ALTER TABLE ONLY donaciones.archivo_fila_error ALTER COLUMN id SET DEFAULT nextval('donaciones.archivo_fila_error_id_seq'::regclass);


--
-- Name: aceptacion_legales aceptacion_legales_pkey; Type: CONSTRAINT; Schema: donaciones; Owner: -
--

ALTER TABLE ONLY donaciones.aceptacion_legales
    ADD CONSTRAINT aceptacion_legales_pkey PRIMARY KEY (id);


--
-- Name: actividad_administracion actividad_administracion_pkey; Type: CONSTRAINT; Schema: donaciones; Owner: -
--

ALTER TABLE ONLY donaciones.actividad_administracion
    ADD CONSTRAINT actividad_administracion_pkey PRIMARY KEY (id);


--
-- Name: alias alias_pkey; Type: CONSTRAINT; Schema: donaciones; Owner: -
--

ALTER TABLE ONLY donaciones.alias
    ADD CONSTRAINT alias_pkey PRIMARY KEY (id);


--
-- Name: archivo_fila_error archivo_fila_error_pkey; Type: CONSTRAINT; Schema: donaciones; Owner: -
--

ALTER TABLE ONLY donaciones.archivo_fila_error
    ADD CONSTRAINT archivo_fila_error_pkey PRIMARY KEY (id);


--
-- Name: archivo archivo_pkey; Type: CONSTRAINT; Schema: donaciones; Owner: -
--

ALTER TABLE ONLY donaciones.archivo
    ADD CONSTRAINT archivo_pkey PRIMARY KEY (id);


--
-- Name: cambio_estado_donacion_independiente cambio_estado_donacion_independiente_pkey; Type: CONSTRAINT; Schema: donaciones; Owner: -
--

ALTER TABLE ONLY donaciones.cambio_estado_donacion_independiente
    ADD CONSTRAINT cambio_estado_donacion_independiente_pkey PRIMARY KEY (id);


--
-- Name: cambio_estado_donacion cambio_estado_donacion_pkey; Type: CONSTRAINT; Schema: donaciones; Owner: -
--

ALTER TABLE ONLY donaciones.cambio_estado_donacion
    ADD CONSTRAINT cambio_estado_donacion_pkey PRIMARY KEY (id);


--
-- Name: categoria categoria_pkey; Type: CONSTRAINT; Schema: donaciones; Owner: -
--

ALTER TABLE ONLY donaciones.categoria
    ADD CONSTRAINT categoria_pkey PRIMARY KEY (id);


--
-- Name: correo correo_pkey; Type: CONSTRAINT; Schema: donaciones; Owner: -
--

ALTER TABLE ONLY donaciones.correo
    ADD CONSTRAINT correo_pkey PRIMARY KEY (id);


--
-- Name: deposito deposito_pkey; Type: CONSTRAINT; Schema: donaciones; Owner: -
--

ALTER TABLE ONLY donaciones.deposito
    ADD CONSTRAINT deposito_pkey PRIMARY KEY (id);


--
-- Name: direccion direccion_pkey; Type: CONSTRAINT; Schema: donaciones; Owner: -
--

ALTER TABLE ONLY donaciones.direccion
    ADD CONSTRAINT direccion_pkey PRIMARY KEY (id);


--
-- Name: donacion_independiente donacion_independiente_pkey; Type: CONSTRAINT; Schema: donaciones; Owner: -
--

ALTER TABLE ONLY donaciones.donacion_independiente
    ADD CONSTRAINT donacion_independiente_pkey PRIMARY KEY (id);


--
-- Name: donacion donacion_pkey; Type: CONSTRAINT; Schema: donaciones; Owner: -
--

ALTER TABLE ONLY donaciones.donacion
    ADD CONSTRAINT donacion_pkey PRIMARY KEY (id);


--
-- Name: donante donante_pkey; Type: CONSTRAINT; Schema: donaciones; Owner: -
--

ALTER TABLE ONLY donaciones.donante
    ADD CONSTRAINT donante_pkey PRIMARY KEY (id);


--
-- Name: entidad_beneficiaria entidad_beneficiaria_pkey; Type: CONSTRAINT; Schema: donaciones; Owner: -
--

ALTER TABLE ONLY donaciones.entidad_beneficiaria
    ADD CONSTRAINT entidad_beneficiaria_pkey PRIMARY KEY (id);


--
-- Name: estado_donacion_independiente estado_donacion_independiente_pkey; Type: CONSTRAINT; Schema: donaciones; Owner: -
--

ALTER TABLE ONLY donaciones.estado_donacion_independiente
    ADD CONSTRAINT estado_donacion_independiente_pkey PRIMARY KEY (id);


--
-- Name: evento_consumido evento_consumido_pkey; Type: CONSTRAINT; Schema: donaciones; Owner: -
--

ALTER TABLE ONLY donaciones.evento_consumido
    ADD CONSTRAINT evento_consumido_pkey PRIMARY KEY (id);


--
-- Name: foto_recepcion_donacion_independiente foto_recepcion_donacion_independiente_pkey; Type: CONSTRAINT; Schema: donaciones; Owner: -
--

ALTER TABLE ONLY donaciones.foto_recepcion_donacion_independiente
    ADD CONSTRAINT foto_recepcion_donacion_independiente_pkey PRIMARY KEY (id_donacion_independiente, orden);


--
-- Name: humana humana_pkey; Type: CONSTRAINT; Schema: donaciones; Owner: -
--

ALTER TABLE ONLY donaciones.humana
    ADD CONSTRAINT humana_pkey PRIMARY KEY (id);


--
-- Name: item_donacion_independiente item_donacion_independiente_pkey; Type: CONSTRAINT; Schema: donaciones; Owner: -
--

ALTER TABLE ONLY donaciones.item_donacion_independiente
    ADD CONSTRAINT item_donacion_independiente_pkey PRIMARY KEY (id);


--
-- Name: item_donacion_normalizado item_donacion_normalizado_pkey; Type: CONSTRAINT; Schema: donaciones; Owner: -
--

ALTER TABLE ONLY donaciones.item_donacion_normalizado
    ADD CONSTRAINT item_donacion_normalizado_pkey PRIMARY KEY (id);


--
-- Name: item_donacion item_donacion_pkey; Type: CONSTRAINT; Schema: donaciones; Owner: -
--

ALTER TABLE ONLY donaciones.item_donacion
    ADD CONSTRAINT item_donacion_pkey PRIMARY KEY (id);


--
-- Name: juridica juridica_pkey; Type: CONSTRAINT; Schema: donaciones; Owner: -
--

ALTER TABLE ONLY donaciones.juridica
    ADD CONSTRAINT juridica_pkey PRIMARY KEY (id);


--
-- Name: medio_de_contacto medio_de_contacto_pkey; Type: CONSTRAINT; Schema: donaciones; Owner: -
--

ALTER TABLE ONLY donaciones.medio_de_contacto
    ADD CONSTRAINT medio_de_contacto_pkey PRIMARY KEY (id);


--
-- Name: necesidad necesidad_pkey; Type: CONSTRAINT; Schema: donaciones; Owner: -
--

ALTER TABLE ONLY donaciones.necesidad
    ADD CONSTRAINT necesidad_pkey PRIMARY KEY (id);


--
-- Name: outbox_logistica outbox_logistica_pkey; Type: CONSTRAINT; Schema: donaciones; Owner: -
--

ALTER TABLE ONLY donaciones.outbox_logistica
    ADD CONSTRAINT outbox_logistica_pkey PRIMARY KEY (id);


--
-- Name: periodo_necesidad periodo_necesidad_pkey; Type: CONSTRAINT; Schema: donaciones; Owner: -
--

ALTER TABLE ONLY donaciones.periodo_necesidad
    ADD CONSTRAINT periodo_necesidad_pkey PRIMARY KEY (id);


--
-- Name: persona persona_pkey; Type: CONSTRAINT; Schema: donaciones; Owner: -
--

ALTER TABLE ONLY donaciones.persona
    ADD CONSTRAINT persona_pkey PRIMARY KEY (id);


--
-- Name: posible_fragmentacion posible_fragmentacion_pkey; Type: CONSTRAINT; Schema: donaciones; Owner: -
--

ALTER TABLE ONLY donaciones.posible_fragmentacion
    ADD CONSTRAINT posible_fragmentacion_pkey PRIMARY KEY (id);


--
-- Name: propuesta propuesta_pkey; Type: CONSTRAINT; Schema: donaciones; Owner: -
--

ALTER TABLE ONLY donaciones.propuesta
    ADD CONSTRAINT propuesta_pkey PRIMARY KEY (id);


--
-- Name: shedlock shedlock_pkey; Type: CONSTRAINT; Schema: donaciones; Owner: -
--

ALTER TABLE ONLY donaciones.shedlock
    ADD CONSTRAINT shedlock_pkey PRIMARY KEY (name);


--
-- Name: solicitud_entrega solicitud_entrega_pkey; Type: CONSTRAINT; Schema: donaciones; Owner: -
--

ALTER TABLE ONLY donaciones.solicitud_entrega
    ADD CONSTRAINT solicitud_entrega_pkey PRIMARY KEY (id);


--
-- Name: subcategoria subcategoria_pkey; Type: CONSTRAINT; Schema: donaciones; Owner: -
--

ALTER TABLE ONLY donaciones.subcategoria
    ADD CONSTRAINT subcategoria_pkey PRIMARY KEY (id);


--
-- Name: sugerencia_propuesta sugerencia_propuesta_pkey; Type: CONSTRAINT; Schema: donaciones; Owner: -
--

ALTER TABLE ONLY donaciones.sugerencia_propuesta
    ADD CONSTRAINT sugerencia_propuesta_pkey PRIMARY KEY (id_propuesta, algoritmo);


--
-- Name: telefono telefono_pkey; Type: CONSTRAINT; Schema: donaciones; Owner: -
--

ALTER TABLE ONLY donaciones.telefono
    ADD CONSTRAINT telefono_pkey PRIMARY KEY (id);


--
-- Name: aceptacion_legales uq_aceptacion_legales_persona_version; Type: CONSTRAINT; Schema: donaciones; Owner: -
--

ALTER TABLE ONLY donaciones.aceptacion_legales
    ADD CONSTRAINT uq_aceptacion_legales_persona_version UNIQUE (persona_id, version);


--
-- Name: alias uq_alias_subcategoria; Type: CONSTRAINT; Schema: donaciones; Owner: -
--

ALTER TABLE ONLY donaciones.alias
    ADD CONSTRAINT uq_alias_subcategoria UNIQUE (id_subcategoria, alias);


--
-- Name: deposito uq_deposito; Type: CONSTRAINT; Schema: donaciones; Owner: -
--

ALTER TABLE ONLY donaciones.deposito
    ADD CONSTRAINT uq_deposito UNIQUE (nombre, id_direccion);


--
-- Name: direccion uq_direccion; Type: CONSTRAINT; Schema: donaciones; Owner: -
--

ALTER TABLE ONLY donaciones.direccion
    ADD CONSTRAINT uq_direccion UNIQUE NULLS NOT DISTINCT (calle, altura, piso, departamento, codigo_postal, localidad, provincia, pais);


--
-- Name: evento_consumido uq_evento_consumido; Type: CONSTRAINT; Schema: donaciones; Owner: -
--

ALTER TABLE ONLY donaciones.evento_consumido
    ADD CONSTRAINT uq_evento_consumido UNIQUE NULLS NOT DISTINCT (event_type, business_id, id_donacion_independiente);


--
-- Name: item_donacion_independiente uq_item_donacion_independiente_orden; Type: CONSTRAINT; Schema: donaciones; Owner: -
--

ALTER TABLE ONLY donaciones.item_donacion_independiente
    ADD CONSTRAINT uq_item_donacion_independiente_orden UNIQUE (id_donacion_independiente, orden) DEFERRABLE INITIALLY DEFERRED;


--
-- Name: idx_archivo_fila_error_archivo_linea; Type: INDEX; Schema: donaciones; Owner: -
--

CREATE INDEX idx_archivo_fila_error_archivo_linea ON donaciones.archivo_fila_error USING btree (id_archivo, linea);


--
-- Name: idx_cambio_estado_donacion_donacion; Type: INDEX; Schema: donaciones; Owner: -
--

CREATE INDEX idx_cambio_estado_donacion_donacion ON donaciones.cambio_estado_donacion USING btree (id_donacion);


--
-- Name: idx_cambio_estado_donacion_independiente_donacion; Type: INDEX; Schema: donaciones; Owner: -
--

CREATE INDEX idx_cambio_estado_donacion_independiente_donacion ON donaciones.cambio_estado_donacion_independiente USING btree (id_donacion_independiente);


--
-- Name: idx_donacion_donante; Type: INDEX; Schema: donaciones; Owner: -
--

CREATE INDEX idx_donacion_donante ON donaciones.donacion USING btree (id_donante);


--
-- Name: idx_donacion_independiente_beneficiario; Type: INDEX; Schema: donaciones; Owner: -
--

CREATE INDEX idx_donacion_independiente_beneficiario ON donaciones.donacion_independiente USING btree (id_beneficiario_asignado);


--
-- Name: idx_donacion_independiente_destino; Type: INDEX; Schema: donaciones; Owner: -
--

CREATE INDEX idx_donacion_independiente_destino ON donaciones.donacion_independiente USING btree (id_necesidad, id_periodo);


--
-- Name: idx_donacion_independiente_donacion; Type: INDEX; Schema: donaciones; Owner: -
--

CREATE INDEX idx_donacion_independiente_donacion ON donaciones.donacion_independiente USING btree (id_donacion);


--
-- Name: idx_donacion_independiente_estado; Type: INDEX; Schema: donaciones; Owner: -
--

CREATE INDEX idx_donacion_independiente_estado ON donaciones.donacion_independiente USING btree (estado_actual);


--
-- Name: idx_donacion_independiente_fecha_entrega; Type: INDEX; Schema: donaciones; Owner: -
--

CREATE INDEX idx_donacion_independiente_fecha_entrega ON donaciones.donacion_independiente USING btree (fecha_entrega DESC) WHERE (fecha_entrega IS NOT NULL);


--
-- Name: idx_estado_donacion_independiente_donacion; Type: INDEX; Schema: donaciones; Owner: -
--

CREATE INDEX idx_estado_donacion_independiente_donacion ON donaciones.estado_donacion_independiente USING btree (id_donacion_independiente);


--
-- Name: idx_humana_representante_de; Type: INDEX; Schema: donaciones; Owner: -
--

CREATE INDEX idx_humana_representante_de ON donaciones.humana USING btree (representante_de);


--
-- Name: idx_item_donacion_donacion; Type: INDEX; Schema: donaciones; Owner: -
--

CREATE INDEX idx_item_donacion_donacion ON donaciones.item_donacion USING btree (id_donacion);


--
-- Name: idx_item_donacion_independiente_donacion; Type: INDEX; Schema: donaciones; Owner: -
--

CREATE INDEX idx_item_donacion_independiente_donacion ON donaciones.item_donacion_independiente USING btree (id_donacion_independiente);


--
-- Name: idx_item_donacion_independiente_normalizado; Type: INDEX; Schema: donaciones; Owner: -
--

CREATE INDEX idx_item_donacion_independiente_normalizado ON donaciones.item_donacion_independiente USING btree (id_item_normalizado);


--
-- Name: idx_item_normalizado_donacion; Type: INDEX; Schema: donaciones; Owner: -
--

CREATE INDEX idx_item_normalizado_donacion ON donaciones.item_donacion_normalizado USING btree (id_donacion);


--
-- Name: idx_item_normalizado_subcategoria; Type: INDEX; Schema: donaciones; Owner: -
--

CREATE INDEX idx_item_normalizado_subcategoria ON donaciones.item_donacion_normalizado USING btree (id_subcategoria);


--
-- Name: idx_medio_de_contacto_persona; Type: INDEX; Schema: donaciones; Owner: -
--

CREATE INDEX idx_medio_de_contacto_persona ON donaciones.medio_de_contacto USING btree (id_persona);


--
-- Name: idx_necesidad_activa; Type: INDEX; Schema: donaciones; Owner: -
--

CREATE INDEX idx_necesidad_activa ON donaciones.necesidad USING btree (activa);


--
-- Name: idx_necesidad_entidad_beneficiaria; Type: INDEX; Schema: donaciones; Owner: -
--

CREATE INDEX idx_necesidad_entidad_beneficiaria ON donaciones.necesidad USING btree (entidad_beneficiaria_id);


--
-- Name: idx_necesidad_subcategoria; Type: INDEX; Schema: donaciones; Owner: -
--

CREATE INDEX idx_necesidad_subcategoria ON donaciones.necesidad USING btree (subcategoria_id);


--
-- Name: idx_outbox_logistica_pendientes; Type: INDEX; Schema: donaciones; Owner: -
--

CREATE INDEX idx_outbox_logistica_pendientes ON donaciones.outbox_logistica USING btree (proximo_intento) WHERE ((estado)::text = 'PENDIENTE'::text);


--
-- Name: idx_outbox_logistica_solicitud; Type: INDEX; Schema: donaciones; Owner: -
--

CREATE INDEX idx_outbox_logistica_solicitud ON donaciones.outbox_logistica USING btree (id_solicitud_entrega);


--
-- Name: idx_periodo_necesidad_parent; Type: INDEX; Schema: donaciones; Owner: -
--

CREATE INDEX idx_periodo_necesidad_parent ON donaciones.periodo_necesidad USING btree (necesidad_id);


--
-- Name: idx_persona_direccion; Type: INDEX; Schema: donaciones; Owner: -
--

CREATE INDEX idx_persona_direccion ON donaciones.persona USING btree (id_direccion);


--
-- Name: idx_posible_fragmentacion_donacion; Type: INDEX; Schema: donaciones; Owner: -
--

CREATE INDEX idx_posible_fragmentacion_donacion ON donaciones.posible_fragmentacion USING btree (id_donacion_independiente);


--
-- Name: idx_posible_fragmentacion_propuesta; Type: INDEX; Schema: donaciones; Owner: -
--

CREATE INDEX idx_posible_fragmentacion_propuesta ON donaciones.posible_fragmentacion USING btree (id_propuesta);


--
-- Name: idx_propuesta_estado_fecha; Type: INDEX; Schema: donaciones; Owner: -
--

CREATE INDEX idx_propuesta_estado_fecha ON donaciones.propuesta USING btree (estado, fecha_creacion DESC);


--
-- Name: idx_propuesta_necesidad; Type: INDEX; Schema: donaciones; Owner: -
--

CREATE INDEX idx_propuesta_necesidad ON donaciones.propuesta USING btree (id_necesidad_que_satisface);


--
-- Name: idx_solicitud_entrega_donacion; Type: INDEX; Schema: donaciones; Owner: -
--

CREATE INDEX idx_solicitud_entrega_donacion ON donaciones.solicitud_entrega USING btree (id_donacion_independiente);


--
-- Name: idx_subcategoria_categoria; Type: INDEX; Schema: donaciones; Owner: -
--

CREATE INDEX idx_subcategoria_categoria ON donaciones.subcategoria USING btree (id_categoria);


--
-- Name: idx_sugerencia_propuesta_algoritmo; Type: INDEX; Schema: donaciones; Owner: -
--

CREATE INDEX idx_sugerencia_propuesta_algoritmo ON donaciones.sugerencia_propuesta USING btree (algoritmo, puesto);


--
-- Name: ix_actividad_accion; Type: INDEX; Schema: donaciones; Owner: -
--

CREATE INDEX ix_actividad_accion ON donaciones.actividad_administracion USING btree (accion, ocurrio_en DESC);


--
-- Name: ix_actividad_autor; Type: INDEX; Schema: donaciones; Owner: -
--

CREATE INDEX ix_actividad_autor ON donaciones.actividad_administracion USING btree (autor, ocurrio_en DESC);


--
-- Name: ix_actividad_ocurrio_en; Type: INDEX; Schema: donaciones; Owner: -
--

CREATE INDEX ix_actividad_ocurrio_en ON donaciones.actividad_administracion USING btree (ocurrio_en DESC, id);


--
-- Name: ix_archivo_subido_en; Type: INDEX; Schema: donaciones; Owner: -
--

CREATE INDEX ix_archivo_subido_en ON donaciones.archivo USING btree (subido_en DESC NULLS LAST, id);


--
-- Name: ix_cambio_estado_di_timestamp; Type: INDEX; Schema: donaciones; Owner: -
--

CREATE INDEX ix_cambio_estado_di_timestamp ON donaciones.cambio_estado_donacion_independiente USING btree ("timestamp");


--
-- Name: ix_correo_direccion_normalizada; Type: INDEX; Schema: donaciones; Owner: -
--

CREATE INDEX ix_correo_direccion_normalizada ON donaciones.correo USING btree (lower(btrim(direccion_correo)));


--
-- Name: ix_donacion_fecha; Type: INDEX; Schema: donaciones; Owner: -
--

CREATE INDEX ix_donacion_fecha ON donaciones.donacion USING btree (fecha DESC, id);


--
-- Name: ix_donacion_independiente_fecha; Type: INDEX; Schema: donaciones; Owner: -
--

CREATE INDEX ix_donacion_independiente_fecha ON donaciones.donacion_independiente USING btree (fecha_registro DESC, id);


--
-- Name: ix_donante_fecha_alta; Type: INDEX; Schema: donaciones; Owner: -
--

CREATE INDEX ix_donante_fecha_alta ON donaciones.donante USING btree (fecha_alta DESC, id);


--
-- Name: ix_item_normalizado_vencimiento; Type: INDEX; Schema: donaciones; Owner: -
--

CREATE INDEX ix_item_normalizado_vencimiento ON donaciones.item_donacion_normalizado USING btree (fecha_vencimiento) WHERE (fecha_vencimiento IS NOT NULL);


--
-- Name: ix_juridica_tipo; Type: INDEX; Schema: donaciones; Owner: -
--

CREATE INDEX ix_juridica_tipo ON donaciones.juridica USING btree (tipo_juridico);


--
-- Name: ix_persona_nro_documento; Type: INDEX; Schema: donaciones; Owner: -
--

CREATE INDEX ix_persona_nro_documento ON donaciones.persona USING btree (nro_documento);


--
-- Name: ix_propuesta_estado_fecha_decision; Type: INDEX; Schema: donaciones; Owner: -
--

CREATE INDEX ix_propuesta_estado_fecha_decision ON donaciones.propuesta USING btree (estado, fecha_decision);


--
-- Name: uq_persona_documento; Type: INDEX; Schema: donaciones; Owner: -
--

CREATE UNIQUE INDEX uq_persona_documento ON donaciones.persona USING btree (tipo_documento, nro_documento) NULLS NOT DISTINCT WHERE (nro_documento IS NOT NULL);


--
-- Name: uq_solicitud_entrega_activa; Type: INDEX; Schema: donaciones; Owner: -
--

CREATE UNIQUE INDEX uq_solicitud_entrega_activa ON donaciones.solicitud_entrega USING btree (id_donacion_independiente) WHERE ((estado)::text <> ALL ((ARRAY['FALLIDA'::character varying, 'CANCELADA'::character varying])::text[]));


--
-- Name: aceptacion_legales aceptacion_legales_persona_id_fkey; Type: FK CONSTRAINT; Schema: donaciones; Owner: -
--

ALTER TABLE ONLY donaciones.aceptacion_legales
    ADD CONSTRAINT aceptacion_legales_persona_id_fkey FOREIGN KEY (persona_id) REFERENCES donaciones.persona(id) ON DELETE RESTRICT;


--
-- Name: alias alias_id_subcategoria_fkey; Type: FK CONSTRAINT; Schema: donaciones; Owner: -
--

ALTER TABLE ONLY donaciones.alias
    ADD CONSTRAINT alias_id_subcategoria_fkey FOREIGN KEY (id_subcategoria) REFERENCES donaciones.subcategoria(id) ON DELETE CASCADE;


--
-- Name: archivo_fila_error archivo_fila_error_id_archivo_fkey; Type: FK CONSTRAINT; Schema: donaciones; Owner: -
--

ALTER TABLE ONLY donaciones.archivo_fila_error
    ADD CONSTRAINT archivo_fila_error_id_archivo_fkey FOREIGN KEY (id_archivo) REFERENCES donaciones.archivo(id) ON DELETE CASCADE;


--
-- Name: cambio_estado_donacion cambio_estado_donacion_id_donacion_fkey; Type: FK CONSTRAINT; Schema: donaciones; Owner: -
--

ALTER TABLE ONLY donaciones.cambio_estado_donacion
    ADD CONSTRAINT cambio_estado_donacion_id_donacion_fkey FOREIGN KEY (id_donacion) REFERENCES donaciones.donacion(id) ON DELETE CASCADE;


--
-- Name: cambio_estado_donacion_independiente cambio_estado_donacion_independi_id_donacion_independiente_fkey; Type: FK CONSTRAINT; Schema: donaciones; Owner: -
--

ALTER TABLE ONLY donaciones.cambio_estado_donacion_independiente
    ADD CONSTRAINT cambio_estado_donacion_independi_id_donacion_independiente_fkey FOREIGN KEY (id_donacion_independiente) REFERENCES donaciones.donacion_independiente(id) ON DELETE CASCADE;


--
-- Name: cambio_estado_donacion_independiente cambio_estado_donacion_independiente_id_estado_anterior_fkey; Type: FK CONSTRAINT; Schema: donaciones; Owner: -
--

ALTER TABLE ONLY donaciones.cambio_estado_donacion_independiente
    ADD CONSTRAINT cambio_estado_donacion_independiente_id_estado_anterior_fkey FOREIGN KEY (id_estado_anterior) REFERENCES donaciones.estado_donacion_independiente(id) DEFERRABLE INITIALLY DEFERRED;


--
-- Name: cambio_estado_donacion_independiente cambio_estado_donacion_independiente_id_estado_nuevo_fkey; Type: FK CONSTRAINT; Schema: donaciones; Owner: -
--

ALTER TABLE ONLY donaciones.cambio_estado_donacion_independiente
    ADD CONSTRAINT cambio_estado_donacion_independiente_id_estado_nuevo_fkey FOREIGN KEY (id_estado_nuevo) REFERENCES donaciones.estado_donacion_independiente(id) DEFERRABLE INITIALLY DEFERRED;


--
-- Name: correo correo_id_fkey; Type: FK CONSTRAINT; Schema: donaciones; Owner: -
--

ALTER TABLE ONLY donaciones.correo
    ADD CONSTRAINT correo_id_fkey FOREIGN KEY (id) REFERENCES donaciones.medio_de_contacto(id) ON DELETE CASCADE;


--
-- Name: deposito deposito_id_direccion_fkey; Type: FK CONSTRAINT; Schema: donaciones; Owner: -
--

ALTER TABLE ONLY donaciones.deposito
    ADD CONSTRAINT deposito_id_direccion_fkey FOREIGN KEY (id_direccion) REFERENCES donaciones.direccion(id) ON DELETE RESTRICT;


--
-- Name: donacion donacion_id_deposito_donde_esta_fkey; Type: FK CONSTRAINT; Schema: donaciones; Owner: -
--

ALTER TABLE ONLY donaciones.donacion
    ADD CONSTRAINT donacion_id_deposito_donde_esta_fkey FOREIGN KEY (id_deposito_donde_esta) REFERENCES donaciones.deposito(id) ON DELETE RESTRICT;


--
-- Name: donacion donacion_id_donante_fkey; Type: FK CONSTRAINT; Schema: donaciones; Owner: -
--

ALTER TABLE ONLY donaciones.donacion
    ADD CONSTRAINT donacion_id_donante_fkey FOREIGN KEY (id_donante) REFERENCES donaciones.donante(id) ON DELETE RESTRICT;


--
-- Name: donacion_independiente donacion_independiente_id_beneficiario_asignado_fkey; Type: FK CONSTRAINT; Schema: donaciones; Owner: -
--

ALTER TABLE ONLY donaciones.donacion_independiente
    ADD CONSTRAINT donacion_independiente_id_beneficiario_asignado_fkey FOREIGN KEY (id_beneficiario_asignado) REFERENCES donaciones.entidad_beneficiaria(id) ON DELETE RESTRICT;


--
-- Name: donacion_independiente donacion_independiente_id_donacion_fkey; Type: FK CONSTRAINT; Schema: donaciones; Owner: -
--

ALTER TABLE ONLY donaciones.donacion_independiente
    ADD CONSTRAINT donacion_independiente_id_donacion_fkey FOREIGN KEY (id_donacion) REFERENCES donaciones.donacion(id) ON DELETE RESTRICT;


--
-- Name: donacion_independiente donacion_independiente_id_necesidad_fkey; Type: FK CONSTRAINT; Schema: donaciones; Owner: -
--

ALTER TABLE ONLY donaciones.donacion_independiente
    ADD CONSTRAINT donacion_independiente_id_necesidad_fkey FOREIGN KEY (id_necesidad) REFERENCES donaciones.necesidad(id) ON DELETE RESTRICT;


--
-- Name: donacion_independiente donacion_independiente_id_periodo_fkey; Type: FK CONSTRAINT; Schema: donaciones; Owner: -
--

ALTER TABLE ONLY donaciones.donacion_independiente
    ADD CONSTRAINT donacion_independiente_id_periodo_fkey FOREIGN KEY (id_periodo) REFERENCES donaciones.periodo_necesidad(id) ON DELETE RESTRICT;


--
-- Name: donante donante_id_fkey; Type: FK CONSTRAINT; Schema: donaciones; Owner: -
--

ALTER TABLE ONLY donaciones.donante
    ADD CONSTRAINT donante_id_fkey FOREIGN KEY (id) REFERENCES donaciones.persona(id) ON DELETE RESTRICT;


--
-- Name: entidad_beneficiaria entidad_beneficiaria_id_fkey; Type: FK CONSTRAINT; Schema: donaciones; Owner: -
--

ALTER TABLE ONLY donaciones.entidad_beneficiaria
    ADD CONSTRAINT entidad_beneficiaria_id_fkey FOREIGN KEY (id) REFERENCES donaciones.juridica(id) ON DELETE RESTRICT;


--
-- Name: estado_donacion_independiente estado_donacion_independiente_id_donacion_independiente_fkey; Type: FK CONSTRAINT; Schema: donaciones; Owner: -
--

ALTER TABLE ONLY donaciones.estado_donacion_independiente
    ADD CONSTRAINT estado_donacion_independiente_id_donacion_independiente_fkey FOREIGN KEY (id_donacion_independiente) REFERENCES donaciones.donacion_independiente(id) ON DELETE CASCADE;


--
-- Name: evento_consumido evento_consumido_id_donacion_independiente_fkey; Type: FK CONSTRAINT; Schema: donaciones; Owner: -
--

ALTER TABLE ONLY donaciones.evento_consumido
    ADD CONSTRAINT evento_consumido_id_donacion_independiente_fkey FOREIGN KEY (id_donacion_independiente) REFERENCES donaciones.donacion_independiente(id) ON DELETE RESTRICT;


--
-- Name: necesidad fk_necesidad_entidad_beneficiaria; Type: FK CONSTRAINT; Schema: donaciones; Owner: -
--

ALTER TABLE ONLY donaciones.necesidad
    ADD CONSTRAINT fk_necesidad_entidad_beneficiaria FOREIGN KEY (entidad_beneficiaria_id) REFERENCES donaciones.entidad_beneficiaria(id) ON DELETE RESTRICT;


--
-- Name: necesidad fk_necesidad_subcategoria; Type: FK CONSTRAINT; Schema: donaciones; Owner: -
--

ALTER TABLE ONLY donaciones.necesidad
    ADD CONSTRAINT fk_necesidad_subcategoria FOREIGN KEY (subcategoria_id) REFERENCES donaciones.subcategoria(id) ON DELETE RESTRICT;


--
-- Name: foto_recepcion_donacion_independiente foto_recepcion_donacion_independ_id_donacion_independiente_fkey; Type: FK CONSTRAINT; Schema: donaciones; Owner: -
--

ALTER TABLE ONLY donaciones.foto_recepcion_donacion_independiente
    ADD CONSTRAINT foto_recepcion_donacion_independ_id_donacion_independiente_fkey FOREIGN KEY (id_donacion_independiente) REFERENCES donaciones.donacion_independiente(id) ON DELETE CASCADE;


--
-- Name: humana humana_id_fkey; Type: FK CONSTRAINT; Schema: donaciones; Owner: -
--

ALTER TABLE ONLY donaciones.humana
    ADD CONSTRAINT humana_id_fkey FOREIGN KEY (id) REFERENCES donaciones.persona(id) ON DELETE CASCADE;


--
-- Name: humana humana_representante_de_fkey; Type: FK CONSTRAINT; Schema: donaciones; Owner: -
--

ALTER TABLE ONLY donaciones.humana
    ADD CONSTRAINT humana_representante_de_fkey FOREIGN KEY (representante_de) REFERENCES donaciones.juridica(id) ON DELETE SET NULL;


--
-- Name: item_donacion item_donacion_id_donacion_fkey; Type: FK CONSTRAINT; Schema: donaciones; Owner: -
--

ALTER TABLE ONLY donaciones.item_donacion
    ADD CONSTRAINT item_donacion_id_donacion_fkey FOREIGN KEY (id_donacion) REFERENCES donaciones.donacion(id) ON DELETE CASCADE;


--
-- Name: item_donacion_independiente item_donacion_independiente_id_donacion_independiente_fkey; Type: FK CONSTRAINT; Schema: donaciones; Owner: -
--

ALTER TABLE ONLY donaciones.item_donacion_independiente
    ADD CONSTRAINT item_donacion_independiente_id_donacion_independiente_fkey FOREIGN KEY (id_donacion_independiente) REFERENCES donaciones.donacion_independiente(id) ON DELETE CASCADE;


--
-- Name: item_donacion_independiente item_donacion_independiente_id_item_normalizado_fkey; Type: FK CONSTRAINT; Schema: donaciones; Owner: -
--

ALTER TABLE ONLY donaciones.item_donacion_independiente
    ADD CONSTRAINT item_donacion_independiente_id_item_normalizado_fkey FOREIGN KEY (id_item_normalizado) REFERENCES donaciones.item_donacion_normalizado(id) ON DELETE RESTRICT;


--
-- Name: item_donacion_normalizado item_donacion_normalizado_id_donacion_fkey; Type: FK CONSTRAINT; Schema: donaciones; Owner: -
--

ALTER TABLE ONLY donaciones.item_donacion_normalizado
    ADD CONSTRAINT item_donacion_normalizado_id_donacion_fkey FOREIGN KEY (id_donacion) REFERENCES donaciones.donacion(id) ON DELETE RESTRICT;


--
-- Name: item_donacion_normalizado item_donacion_normalizado_id_subcategoria_fkey; Type: FK CONSTRAINT; Schema: donaciones; Owner: -
--

ALTER TABLE ONLY donaciones.item_donacion_normalizado
    ADD CONSTRAINT item_donacion_normalizado_id_subcategoria_fkey FOREIGN KEY (id_subcategoria) REFERENCES donaciones.subcategoria(id) ON DELETE RESTRICT;


--
-- Name: juridica juridica_id_fkey; Type: FK CONSTRAINT; Schema: donaciones; Owner: -
--

ALTER TABLE ONLY donaciones.juridica
    ADD CONSTRAINT juridica_id_fkey FOREIGN KEY (id) REFERENCES donaciones.persona(id) ON DELETE CASCADE;


--
-- Name: medio_de_contacto medio_de_contacto_id_persona_fkey; Type: FK CONSTRAINT; Schema: donaciones; Owner: -
--

ALTER TABLE ONLY donaciones.medio_de_contacto
    ADD CONSTRAINT medio_de_contacto_id_persona_fkey FOREIGN KEY (id_persona) REFERENCES donaciones.persona(id) ON DELETE CASCADE;


--
-- Name: outbox_logistica outbox_logistica_id_solicitud_entrega_fkey; Type: FK CONSTRAINT; Schema: donaciones; Owner: -
--

ALTER TABLE ONLY donaciones.outbox_logistica
    ADD CONSTRAINT outbox_logistica_id_solicitud_entrega_fkey FOREIGN KEY (id_solicitud_entrega) REFERENCES donaciones.solicitud_entrega(id) ON DELETE CASCADE;


--
-- Name: periodo_necesidad periodo_necesidad_necesidad_id_fkey; Type: FK CONSTRAINT; Schema: donaciones; Owner: -
--

ALTER TABLE ONLY donaciones.periodo_necesidad
    ADD CONSTRAINT periodo_necesidad_necesidad_id_fkey FOREIGN KEY (necesidad_id) REFERENCES donaciones.necesidad(id) ON DELETE CASCADE;


--
-- Name: persona persona_id_direccion_fkey; Type: FK CONSTRAINT; Schema: donaciones; Owner: -
--

ALTER TABLE ONLY donaciones.persona
    ADD CONSTRAINT persona_id_direccion_fkey FOREIGN KEY (id_direccion) REFERENCES donaciones.direccion(id);


--
-- Name: posible_fragmentacion posible_fragmentacion_id_donacion_independiente_fkey; Type: FK CONSTRAINT; Schema: donaciones; Owner: -
--

ALTER TABLE ONLY donaciones.posible_fragmentacion
    ADD CONSTRAINT posible_fragmentacion_id_donacion_independiente_fkey FOREIGN KEY (id_donacion_independiente) REFERENCES donaciones.donacion_independiente(id) ON DELETE RESTRICT;


--
-- Name: posible_fragmentacion posible_fragmentacion_id_propuesta_fkey; Type: FK CONSTRAINT; Schema: donaciones; Owner: -
--

ALTER TABLE ONLY donaciones.posible_fragmentacion
    ADD CONSTRAINT posible_fragmentacion_id_propuesta_fkey FOREIGN KEY (id_propuesta) REFERENCES donaciones.propuesta(id) ON DELETE CASCADE;


--
-- Name: propuesta propuesta_id_necesidad_que_satisface_fkey; Type: FK CONSTRAINT; Schema: donaciones; Owner: -
--

ALTER TABLE ONLY donaciones.propuesta
    ADD CONSTRAINT propuesta_id_necesidad_que_satisface_fkey FOREIGN KEY (id_necesidad_que_satisface) REFERENCES donaciones.necesidad(id) ON DELETE RESTRICT;


--
-- Name: solicitud_entrega solicitud_entrega_id_donacion_independiente_fkey; Type: FK CONSTRAINT; Schema: donaciones; Owner: -
--

ALTER TABLE ONLY donaciones.solicitud_entrega
    ADD CONSTRAINT solicitud_entrega_id_donacion_independiente_fkey FOREIGN KEY (id_donacion_independiente) REFERENCES donaciones.donacion_independiente(id) ON DELETE RESTRICT;


--
-- Name: subcategoria subcategoria_id_categoria_fkey; Type: FK CONSTRAINT; Schema: donaciones; Owner: -
--

ALTER TABLE ONLY donaciones.subcategoria
    ADD CONSTRAINT subcategoria_id_categoria_fkey FOREIGN KEY (id_categoria) REFERENCES donaciones.categoria(id);


--
-- Name: sugerencia_propuesta sugerencia_propuesta_id_propuesta_fkey; Type: FK CONSTRAINT; Schema: donaciones; Owner: -
--

ALTER TABLE ONLY donaciones.sugerencia_propuesta
    ADD CONSTRAINT sugerencia_propuesta_id_propuesta_fkey FOREIGN KEY (id_propuesta) REFERENCES donaciones.propuesta(id) ON DELETE CASCADE;


--
-- Name: telefono telefono_id_fkey; Type: FK CONSTRAINT; Schema: donaciones; Owner: -
--

ALTER TABLE ONLY donaciones.telefono
    ADD CONSTRAINT telefono_id_fkey FOREIGN KEY (id) REFERENCES donaciones.medio_de_contacto(id) ON DELETE CASCADE;


--
-- PostgreSQL database dump complete
--

\unrestrict cotOV49VdQObYbTjr6wdsrLd9bUQMs4y4RnjLJMnF9ooYEsT0jzRtTK0I2pZJW7

--
-- PostgreSQL database dump
--

\restrict 1setA2h4edqro9zFCS0C7LAmwCUlg2X44SZz9roGthlmpsgDa8N3PXbk2yq7Kot

-- Dumped from database version 16.16
-- Dumped by pg_dump version 16.16

SET statement_timeout = 0;
SET lock_timeout = 0;
SET idle_in_transaction_session_timeout = 0;
SET client_encoding = 'UTF8';
SET standard_conforming_strings = on;
SELECT pg_catalog.set_config('search_path', '', false);
SET check_function_bodies = false;
SET xmloption = content;
SET client_min_messages = warning;
SET row_security = off;

--
-- Name: incentivos; Type: DATABASE; Schema: -; Owner: -
--

CREATE DATABASE incentivos WITH TEMPLATE = template0 ENCODING = 'UTF8' LOCALE_PROVIDER = libc LOCALE = 'en_US.utf8';


\unrestrict 1setA2h4edqro9zFCS0C7LAmwCUlg2X44SZz9roGthlmpsgDa8N3PXbk2yq7Kot
\connect incentivos
\restrict 1setA2h4edqro9zFCS0C7LAmwCUlg2X44SZz9roGthlmpsgDa8N3PXbk2yq7Kot

SET statement_timeout = 0;
SET lock_timeout = 0;
SET idle_in_transaction_session_timeout = 0;
SET client_encoding = 'UTF8';
SET standard_conforming_strings = on;
SELECT pg_catalog.set_config('search_path', '', false);
SET check_function_bodies = false;
SET xmloption = content;
SET client_min_messages = warning;
SET row_security = off;

--
-- Name: incentivos; Type: SCHEMA; Schema: -; Owner: -
--

CREATE SCHEMA incentivos;


SET default_tablespace = '';

SET default_table_access_method = heap;

--
-- Name: donante_donaciones_por_periodo; Type: TABLE; Schema: incentivos; Owner: -
--

CREATE TABLE incentivos.donante_donaciones_por_periodo (
    donante_id uuid NOT NULL,
    periodo character varying(7) NOT NULL,
    cantidad bigint NOT NULL
);


--
-- Name: donante_historial_categoria; Type: TABLE; Schema: incentivos; Owner: -
--

CREATE TABLE incentivos.donante_historial_categoria (
    donante_id uuid NOT NULL,
    orden integer NOT NULL,
    categoria_anterior character varying(20) NOT NULL,
    categoria_nueva character varying(20) NOT NULL,
    fecha date NOT NULL
);


--
-- Name: donante_incentivos; Type: TABLE; Schema: incentivos; Owner: -
--

CREATE TABLE incentivos.donante_incentivos (
    id uuid NOT NULL,
    persona_id uuid NOT NULL,
    nombre character varying(255),
    categoria character varying(20) NOT NULL,
    fecha_registro date NOT NULL,
    total_donaciones_historicas integer DEFAULT 0 NOT NULL,
    total_donaciones_exitosas integer DEFAULT 0 NOT NULL,
    ultima_donacion date,
    version bigint DEFAULT 0 NOT NULL
);


--
-- Name: donante_insignia_ganada; Type: TABLE; Schema: incentivos; Owner: -
--

CREATE TABLE incentivos.donante_insignia_ganada (
    donante_id uuid NOT NULL,
    orden integer NOT NULL,
    nombre character varying(255) NOT NULL,
    descripcion text,
    imagen_url text,
    visible boolean DEFAULT true NOT NULL,
    fecha_obtenida date
);


--
-- Name: donante_organizacion_ayudada; Type: TABLE; Schema: incentivos; Owner: -
--

CREATE TABLE incentivos.donante_organizacion_ayudada (
    donante_id uuid NOT NULL,
    organizacion_id uuid NOT NULL
);


--
-- Name: evento_procesado; Type: TABLE; Schema: incentivos; Owner: -
--

CREATE TABLE incentivos.evento_procesado (
    event_id uuid NOT NULL,
    fecha_procesamiento timestamp without time zone NOT NULL
);


--
-- Name: mision; Type: TABLE; Schema: incentivos; Owner: -
--

CREATE TABLE incentivos.mision (
    id uuid NOT NULL,
    donante_id uuid NOT NULL,
    tipo_mision character varying(20) NOT NULL,
    numero_mision integer,
    nombre character varying(255) NOT NULL,
    descripcion text,
    categoria character varying(20) NOT NULL,
    objetivo integer NOT NULL,
    progreso_actual integer DEFAULT 0 NOT NULL,
    completada boolean DEFAULT false NOT NULL,
    fecha_completada date,
    insignia_nombre character varying(255),
    insignia_descripcion text,
    insignia_imagen_url text,
    fecha_ultimo_donacion date,
    ultimo_mes_donado character varying(7)
);


--
-- Name: mision_categorias_donadas; Type: TABLE; Schema: incentivos; Owner: -
--

CREATE TABLE incentivos.mision_categorias_donadas (
    mision_id uuid NOT NULL,
    categoria character varying(255) NOT NULL
);


--
-- Name: outbox_incentivos; Type: TABLE; Schema: incentivos; Owner: -
--

CREATE TABLE incentivos.outbox_incentivos (
    id uuid NOT NULL,
    routing_key text NOT NULL,
    payload jsonb NOT NULL,
    fecha_creacion timestamp without time zone NOT NULL,
    proximo_intento timestamp without time zone NOT NULL,
    estado character varying(20) NOT NULL,
    intentos integer NOT NULL,
    max_intentos integer NOT NULL,
    CONSTRAINT outbox_incentivos_estado_check CHECK (((estado)::text = ANY ((ARRAY['PENDIENTE'::character varying, 'PUBLICADO'::character varying, 'FALLIDO'::character varying])::text[]))),
    CONSTRAINT outbox_incentivos_intentos_check CHECK ((intentos >= 0)),
    CONSTRAINT outbox_incentivos_max_intentos_check CHECK ((max_intentos >= 1))
);


--
-- Name: ranking_mensual; Type: TABLE; Schema: incentivos; Owner: -
--

CREATE TABLE incentivos.ranking_mensual (
    id uuid NOT NULL,
    periodo character varying(7) NOT NULL,
    calculado_en timestamp with time zone
);


--
-- Name: ranking_mensual_entrada; Type: TABLE; Schema: incentivos; Owner: -
--

CREATE TABLE incentivos.ranking_mensual_entrada (
    ranking_id uuid NOT NULL,
    posicion integer NOT NULL,
    donante_id uuid NOT NULL,
    nombre_donante character varying(255),
    misiones_completadas bigint NOT NULL
);


--
-- Name: shedlock; Type: TABLE; Schema: incentivos; Owner: -
--

CREATE TABLE incentivos.shedlock (
    name character varying(64) NOT NULL,
    lock_until timestamp without time zone NOT NULL,
    locked_at timestamp without time zone NOT NULL,
    locked_by character varying(255) NOT NULL
);


--
-- Name: donante_donaciones_por_periodo donante_donaciones_por_periodo_pkey; Type: CONSTRAINT; Schema: incentivos; Owner: -
--

ALTER TABLE ONLY incentivos.donante_donaciones_por_periodo
    ADD CONSTRAINT donante_donaciones_por_periodo_pkey PRIMARY KEY (donante_id, periodo);


--
-- Name: donante_historial_categoria donante_historial_categoria_pkey; Type: CONSTRAINT; Schema: incentivos; Owner: -
--

ALTER TABLE ONLY incentivos.donante_historial_categoria
    ADD CONSTRAINT donante_historial_categoria_pkey PRIMARY KEY (donante_id, orden);


--
-- Name: donante_incentivos donante_incentivos_pkey; Type: CONSTRAINT; Schema: incentivos; Owner: -
--

ALTER TABLE ONLY incentivos.donante_incentivos
    ADD CONSTRAINT donante_incentivos_pkey PRIMARY KEY (id);


--
-- Name: donante_insignia_ganada donante_insignia_ganada_pkey; Type: CONSTRAINT; Schema: incentivos; Owner: -
--

ALTER TABLE ONLY incentivos.donante_insignia_ganada
    ADD CONSTRAINT donante_insignia_ganada_pkey PRIMARY KEY (donante_id, orden);


--
-- Name: donante_organizacion_ayudada donante_organizacion_ayudada_pkey; Type: CONSTRAINT; Schema: incentivos; Owner: -
--

ALTER TABLE ONLY incentivos.donante_organizacion_ayudada
    ADD CONSTRAINT donante_organizacion_ayudada_pkey PRIMARY KEY (donante_id, organizacion_id);


--
-- Name: evento_procesado evento_procesado_pkey; Type: CONSTRAINT; Schema: incentivos; Owner: -
--

ALTER TABLE ONLY incentivos.evento_procesado
    ADD CONSTRAINT evento_procesado_pkey PRIMARY KEY (event_id);


--
-- Name: mision_categorias_donadas mision_categorias_donadas_pkey; Type: CONSTRAINT; Schema: incentivos; Owner: -
--

ALTER TABLE ONLY incentivos.mision_categorias_donadas
    ADD CONSTRAINT mision_categorias_donadas_pkey PRIMARY KEY (mision_id, categoria);


--
-- Name: mision mision_pkey; Type: CONSTRAINT; Schema: incentivos; Owner: -
--

ALTER TABLE ONLY incentivos.mision
    ADD CONSTRAINT mision_pkey PRIMARY KEY (id);


--
-- Name: outbox_incentivos outbox_incentivos_pkey; Type: CONSTRAINT; Schema: incentivos; Owner: -
--

ALTER TABLE ONLY incentivos.outbox_incentivos
    ADD CONSTRAINT outbox_incentivos_pkey PRIMARY KEY (id);


--
-- Name: ranking_mensual_entrada ranking_mensual_entrada_pkey; Type: CONSTRAINT; Schema: incentivos; Owner: -
--

ALTER TABLE ONLY incentivos.ranking_mensual_entrada
    ADD CONSTRAINT ranking_mensual_entrada_pkey PRIMARY KEY (ranking_id, posicion);


--
-- Name: ranking_mensual ranking_mensual_pkey; Type: CONSTRAINT; Schema: incentivos; Owner: -
--

ALTER TABLE ONLY incentivos.ranking_mensual
    ADD CONSTRAINT ranking_mensual_pkey PRIMARY KEY (id);


--
-- Name: shedlock shedlock_pkey; Type: CONSTRAINT; Schema: incentivos; Owner: -
--

ALTER TABLE ONLY incentivos.shedlock
    ADD CONSTRAINT shedlock_pkey PRIMARY KEY (name);


--
-- Name: donante_insignia_ganada uq_donante_insignia_ganada_nombre; Type: CONSTRAINT; Schema: incentivos; Owner: -
--

ALTER TABLE ONLY incentivos.donante_insignia_ganada
    ADD CONSTRAINT uq_donante_insignia_ganada_nombre UNIQUE (donante_id, nombre);


--
-- Name: ranking_mensual uq_ranking_mensual_periodo; Type: CONSTRAINT; Schema: incentivos; Owner: -
--

ALTER TABLE ONLY incentivos.ranking_mensual
    ADD CONSTRAINT uq_ranking_mensual_periodo UNIQUE (periodo);


--
-- Name: idx_donante_incentivos_persona_id; Type: INDEX; Schema: incentivos; Owner: -
--

CREATE UNIQUE INDEX idx_donante_incentivos_persona_id ON incentivos.donante_incentivos USING btree (persona_id);


--
-- Name: idx_mision_donante_id; Type: INDEX; Schema: incentivos; Owner: -
--

CREATE INDEX idx_mision_donante_id ON incentivos.mision USING btree (donante_id);


--
-- Name: idx_outbox_incentivos_pendientes; Type: INDEX; Schema: incentivos; Owner: -
--

CREATE INDEX idx_outbox_incentivos_pendientes ON incentivos.outbox_incentivos USING btree (proximo_intento) WHERE ((estado)::text = 'PENDIENTE'::text);


--
-- Name: donante_donaciones_por_periodo donante_donaciones_por_periodo_donante_id_fkey; Type: FK CONSTRAINT; Schema: incentivos; Owner: -
--

ALTER TABLE ONLY incentivos.donante_donaciones_por_periodo
    ADD CONSTRAINT donante_donaciones_por_periodo_donante_id_fkey FOREIGN KEY (donante_id) REFERENCES incentivos.donante_incentivos(id) ON DELETE CASCADE;


--
-- Name: donante_historial_categoria donante_historial_categoria_donante_id_fkey; Type: FK CONSTRAINT; Schema: incentivos; Owner: -
--

ALTER TABLE ONLY incentivos.donante_historial_categoria
    ADD CONSTRAINT donante_historial_categoria_donante_id_fkey FOREIGN KEY (donante_id) REFERENCES incentivos.donante_incentivos(id) ON DELETE CASCADE;


--
-- Name: donante_insignia_ganada donante_insignia_ganada_donante_id_fkey; Type: FK CONSTRAINT; Schema: incentivos; Owner: -
--

ALTER TABLE ONLY incentivos.donante_insignia_ganada
    ADD CONSTRAINT donante_insignia_ganada_donante_id_fkey FOREIGN KEY (donante_id) REFERENCES incentivos.donante_incentivos(id) ON DELETE CASCADE;


--
-- Name: donante_organizacion_ayudada donante_organizacion_ayudada_donante_id_fkey; Type: FK CONSTRAINT; Schema: incentivos; Owner: -
--

ALTER TABLE ONLY incentivos.donante_organizacion_ayudada
    ADD CONSTRAINT donante_organizacion_ayudada_donante_id_fkey FOREIGN KEY (donante_id) REFERENCES incentivos.donante_incentivos(id) ON DELETE CASCADE;


--
-- Name: mision_categorias_donadas mision_categorias_donadas_mision_id_fkey; Type: FK CONSTRAINT; Schema: incentivos; Owner: -
--

ALTER TABLE ONLY incentivos.mision_categorias_donadas
    ADD CONSTRAINT mision_categorias_donadas_mision_id_fkey FOREIGN KEY (mision_id) REFERENCES incentivos.mision(id) ON DELETE CASCADE;


--
-- Name: mision mision_donante_id_fkey; Type: FK CONSTRAINT; Schema: incentivos; Owner: -
--

ALTER TABLE ONLY incentivos.mision
    ADD CONSTRAINT mision_donante_id_fkey FOREIGN KEY (donante_id) REFERENCES incentivos.donante_incentivos(id) ON DELETE CASCADE;


--
-- Name: ranking_mensual_entrada ranking_mensual_entrada_ranking_id_fkey; Type: FK CONSTRAINT; Schema: incentivos; Owner: -
--

ALTER TABLE ONLY incentivos.ranking_mensual_entrada
    ADD CONSTRAINT ranking_mensual_entrada_ranking_id_fkey FOREIGN KEY (ranking_id) REFERENCES incentivos.ranking_mensual(id) ON DELETE CASCADE;


--
-- PostgreSQL database dump complete
--

\unrestrict 1setA2h4edqro9zFCS0C7LAmwCUlg2X44SZz9roGthlmpsgDa8N3PXbk2yq7Kot

--
-- PostgreSQL database dump
--

\restrict gJ31ZWTbz79FcVUPwh3CIZ7d8cPOOF4K1teqqs5l8hm93TjoVqUeASoZH6bMlYN

-- Dumped from database version 16.16
-- Dumped by pg_dump version 16.16

SET statement_timeout = 0;
SET lock_timeout = 0;
SET idle_in_transaction_session_timeout = 0;
SET client_encoding = 'UTF8';
SET standard_conforming_strings = on;
SELECT pg_catalog.set_config('search_path', '', false);
SET check_function_bodies = false;
SET xmloption = content;
SET client_min_messages = warning;
SET row_security = off;

--
-- Name: notificaciones; Type: DATABASE; Schema: -; Owner: -
--

CREATE DATABASE notificaciones WITH TEMPLATE = template0 ENCODING = 'UTF8' LOCALE_PROVIDER = libc LOCALE = 'en_US.utf8';


\unrestrict gJ31ZWTbz79FcVUPwh3CIZ7d8cPOOF4K1teqqs5l8hm93TjoVqUeASoZH6bMlYN
\connect notificaciones
\restrict gJ31ZWTbz79FcVUPwh3CIZ7d8cPOOF4K1teqqs5l8hm93TjoVqUeASoZH6bMlYN

SET statement_timeout = 0;
SET lock_timeout = 0;
SET idle_in_transaction_session_timeout = 0;
SET client_encoding = 'UTF8';
SET standard_conforming_strings = on;
SELECT pg_catalog.set_config('search_path', '', false);
SET check_function_bodies = false;
SET xmloption = content;
SET client_min_messages = warning;
SET row_security = off;

--
-- Name: notificaciones; Type: SCHEMA; Schema: -; Owner: -
--

CREATE SCHEMA notificaciones;


SET default_tablespace = '';

SET default_table_access_method = heap;

--
-- Name: evento_procesado; Type: TABLE; Schema: notificaciones; Owner: -
--

CREATE TABLE notificaciones.evento_procesado (
    event_id uuid NOT NULL,
    fecha_procesamiento timestamp without time zone NOT NULL
);


--
-- Name: medio_de_contacto; Type: TABLE; Schema: notificaciones; Owner: -
--

CREATE TABLE notificaciones.medio_de_contacto (
    id uuid NOT NULL,
    persona_id uuid NOT NULL,
    tipo_medio character varying(20) NOT NULL,
    es_predeterminado boolean DEFAULT false NOT NULL,
    direccion_correo character varying(150),
    tipo_telefono character varying(20),
    caracteristica character varying(10),
    codigo_area character varying(10),
    numero character varying(20)
);


--
-- Name: mensaje_contacto; Type: TABLE; Schema: notificaciones; Owner: -
--

CREATE TABLE notificaciones.mensaje_contacto (
    numero bigint NOT NULL,
    clave_envio uuid NOT NULL,
    tema character varying(20) NOT NULL,
    texto text NOT NULL,
    codigo_error character varying(64),
    correo character varying(254) NOT NULL,
    ip_origen character varying(45),
    estado character varying(20) NOT NULL,
    recibido_en timestamp without time zone NOT NULL,
    respuesta text,
    respondido_en timestamp without time zone
);


--
-- Name: mensaje_contacto_numero_seq; Type: SEQUENCE; Schema: notificaciones; Owner: -
--

ALTER TABLE notificaciones.mensaje_contacto ALTER COLUMN numero ADD GENERATED BY DEFAULT AS IDENTITY (
    SEQUENCE NAME notificaciones.mensaje_contacto_numero_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);


--
-- Name: notificacion; Type: TABLE; Schema: notificaciones; Owner: -
--

CREATE TABLE notificaciones.notificacion (
    id uuid NOT NULL,
    persona_id uuid NOT NULL,
    mensaje text NOT NULL,
    fecha_creacion timestamp without time zone NOT NULL,
    estado_notificacion character varying(20) NOT NULL,
    leida boolean DEFAULT false NOT NULL,
    fecha_lectura timestamp without time zone,
    tipo_evento character varying(40),
    referencia_id uuid
);


--
-- Name: notificacion_historial_estado; Type: TABLE; Schema: notificaciones; Owner: -
--

CREATE TABLE notificaciones.notificacion_historial_estado (
    notificacion_id uuid NOT NULL,
    estado_anterior character varying(20),
    estado_nuevo character varying(20) NOT NULL,
    "timestamp" timestamp without time zone NOT NULL
);


--
-- Name: persona; Type: TABLE; Schema: notificaciones; Owner: -
--

CREATE TABLE notificaciones.persona (
    id uuid NOT NULL,
    denominacion character varying(150) NOT NULL,
    tipo_persona character varying(20) NOT NULL
);


--
-- Name: evento_procesado evento_procesado_pkey; Type: CONSTRAINT; Schema: notificaciones; Owner: -
--

ALTER TABLE ONLY notificaciones.evento_procesado
    ADD CONSTRAINT evento_procesado_pkey PRIMARY KEY (event_id);


--
-- Name: medio_de_contacto medio_de_contacto_pkey; Type: CONSTRAINT; Schema: notificaciones; Owner: -
--

ALTER TABLE ONLY notificaciones.medio_de_contacto
    ADD CONSTRAINT medio_de_contacto_pkey PRIMARY KEY (id);


--
-- Name: mensaje_contacto mensaje_contacto_pkey; Type: CONSTRAINT; Schema: notificaciones; Owner: -
--

ALTER TABLE ONLY notificaciones.mensaje_contacto
    ADD CONSTRAINT mensaje_contacto_pkey PRIMARY KEY (numero);


--
-- Name: notificacion notificacion_pkey; Type: CONSTRAINT; Schema: notificaciones; Owner: -
--

ALTER TABLE ONLY notificaciones.notificacion
    ADD CONSTRAINT notificacion_pkey PRIMARY KEY (id);


--
-- Name: persona persona_pkey; Type: CONSTRAINT; Schema: notificaciones; Owner: -
--

ALTER TABLE ONLY notificaciones.persona
    ADD CONSTRAINT persona_pkey PRIMARY KEY (id);


--
-- Name: mensaje_contacto uk_mensaje_contacto_clave_envio; Type: CONSTRAINT; Schema: notificaciones; Owner: -
--

ALTER TABLE ONLY notificaciones.mensaje_contacto
    ADD CONSTRAINT uk_mensaje_contacto_clave_envio UNIQUE (clave_envio);


--
-- Name: idx_medio_contacto_persona; Type: INDEX; Schema: notificaciones; Owner: -
--

CREATE INDEX idx_medio_contacto_persona ON notificaciones.medio_de_contacto USING btree (persona_id);


--
-- Name: idx_mensaje_contacto_correo_recibido; Type: INDEX; Schema: notificaciones; Owner: -
--

CREATE INDEX idx_mensaje_contacto_correo_recibido ON notificaciones.mensaje_contacto USING btree (correo, recibido_en);


--
-- Name: idx_mensaje_contacto_estado; Type: INDEX; Schema: notificaciones; Owner: -
--

CREATE INDEX idx_mensaje_contacto_estado ON notificaciones.mensaje_contacto USING btree (estado);


--
-- Name: idx_mensaje_contacto_ip_recibido; Type: INDEX; Schema: notificaciones; Owner: -
--

CREATE INDEX idx_mensaje_contacto_ip_recibido ON notificaciones.mensaje_contacto USING btree (ip_origen, recibido_en);


--
-- Name: idx_notificacion_estado; Type: INDEX; Schema: notificaciones; Owner: -
--

CREATE INDEX idx_notificacion_estado ON notificaciones.notificacion USING btree (estado_notificacion);


--
-- Name: idx_notificacion_historial_parent; Type: INDEX; Schema: notificaciones; Owner: -
--

CREATE INDEX idx_notificacion_historial_parent ON notificaciones.notificacion_historial_estado USING btree (notificacion_id);


--
-- Name: idx_notificacion_persona; Type: INDEX; Schema: notificaciones; Owner: -
--

CREATE INDEX idx_notificacion_persona ON notificaciones.notificacion USING btree (persona_id);


--
-- Name: idx_notificacion_persona_fecha; Type: INDEX; Schema: notificaciones; Owner: -
--

CREATE INDEX idx_notificacion_persona_fecha ON notificaciones.notificacion USING btree (persona_id, fecha_creacion DESC, id DESC);


--
-- Name: idx_notificacion_persona_leida; Type: INDEX; Schema: notificaciones; Owner: -
--

CREATE INDEX idx_notificacion_persona_leida ON notificaciones.notificacion USING btree (persona_id, leida);


--
-- Name: medio_de_contacto medio_de_contacto_persona_id_fkey; Type: FK CONSTRAINT; Schema: notificaciones; Owner: -
--

ALTER TABLE ONLY notificaciones.medio_de_contacto
    ADD CONSTRAINT medio_de_contacto_persona_id_fkey FOREIGN KEY (persona_id) REFERENCES notificaciones.persona(id) ON DELETE CASCADE;


--
-- Name: notificacion_historial_estado notificacion_historial_estado_notificacion_id_fkey; Type: FK CONSTRAINT; Schema: notificaciones; Owner: -
--

ALTER TABLE ONLY notificaciones.notificacion_historial_estado
    ADD CONSTRAINT notificacion_historial_estado_notificacion_id_fkey FOREIGN KEY (notificacion_id) REFERENCES notificaciones.notificacion(id) ON DELETE CASCADE;


--
-- PostgreSQL database dump complete
--

\unrestrict gJ31ZWTbz79FcVUPwh3CIZ7d8cPOOF4K1teqqs5l8hm93TjoVqUeASoZH6bMlYN

