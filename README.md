# API de Polizas y Riesgos

Solucion del Modulo 2 de la prueba tecnica: API REST en Spring Boot para gestion de polizas y riesgos, con reglas de negocio, seguridad por API key, persistencia H2, mock de integracion CORE y pruebas automatizadas.

## Arquitectura

La aplicacion esta organizada por capas:

- `controller`: contratos HTTP y codigos de respuesta.
- `service`: casos de uso, transacciones y reglas de negocio.
- `repository`: persistencia con Spring Data JPA.
- `entity`: modelo persistente de polizas y riesgos.
- `dto`: objetos de entrada y salida.
- `mapper`: conversion entre entidades y DTOs.
- `exception`: excepciones custom y `GlobalExceptionHandler`.
- `security`: filtro global de API key.
- `config`: datos semilla.

La logica de negocio no vive en controladores. Las operaciones importantes notifican al `CoreMockService`, que registra logs estructurados del evento enviado al CORE.

## Tecnologias

- Java 17 como target de compilacion
- Spring Boot 3.3.5
- Spring Web
- Spring Data JPA
- H2 en memoria
- Bean Validation
- Lombok
- JUnit 5
- Mockito
- MockMvc
- Docker

## Seguridad

Todos los endpoints requieren el header:

```http
x-api-key: 123456
```

Si el header falta o es invalido, la API responde `401 Unauthorized` con un error consistente.

## Ejecutar Localmente

```bash
mvn spring-boot:run
```

La aplicacion queda disponible en:

```text
http://localhost:8080
```

La base H2 es en memoria y se carga con datos semilla al iniciar.

## Pruebas

```bash
mvn test
```

Build completo:

```bash
mvn clean install
```

## Docker

Construir imagen:

```bash
docker build -t polizas-riesgos-api .
```

Ejecutar contenedor:

```bash
docker run --rm -p 8080:8080 polizas-riesgos-api
```

## Endpoints

### Listar Polizas

```bash
curl -X GET "http://localhost:8080/polizas?tipo=COLECTIVA&estado=ACTIVA" \
  -H "x-api-key: 123456"
```

Filtros soportados:

- `tipo`: `INDIVIDUAL`, `COLECTIVA`
- `estado`: `ACTIVA`, `RENOVADA`, `CANCELADA`

### Obtener Riesgos de una Poliza

```bash
curl -X GET "http://localhost:8080/polizas/1/riesgos" \
  -H "x-api-key: 123456"
```

### Renovar Poliza

```bash
curl -X POST "http://localhost:8080/polizas/1/renovar" \
  -H "x-api-key: 123456"
```

Reglas:

- Incrementa canon con IPC configurado.
- Recalcula prima.
- Cambia estado a `RENOVADA`.
- Rechaza polizas canceladas.

### Cancelar Poliza

```bash
curl -X POST "http://localhost:8080/polizas/1/cancelar" \
  -H "x-api-key: 123456"
```

Reglas:

- Cambia la poliza a `CANCELADA`.
- Cancela todos los riesgos asociados.
- Recalcula prima considerando solo riesgos activos.

### Agregar Riesgo

```bash
curl -X POST "http://localhost:8080/polizas/1/riesgos" \
  -H "x-api-key: 123456" \
  -H "Content-Type: application/json" \
  -d '{
    "tipo": "HOGAR",
    "descripcion": "Edificio administrativo",
    "valorAsegurado": 98000000.00,
    "tasaPrima": 0.011500
  }'
```

Reglas:

- Solo permitido para polizas `COLECTIVA`.
- No permitido para polizas canceladas.
- Valida campos obligatorios y valores numericos positivos.

### Cancelar Riesgo

```bash
curl -X POST "http://localhost:8080/riesgos/1/cancelar" \
  -H "x-api-key: 123456"
```

### Mock CORE

```bash
curl -X POST "http://localhost:8080/core-mock/evento" \
  -H "x-api-key: 123456" \
  -H "Content-Type: application/json" \
  -d '{
    "evento": "ACTUALIZACION",
    "polizaId": 555
  }'
```

## Respuestas de Error

Formato estandar:

```json
{
  "timestamp": "2026-05-18T22:00:00-05:00",
  "status": 409,
  "error": "Conflict",
  "code": "POLICY_CANCELLED",
  "message": "No se puede renovar una poliza cancelada",
  "path": "/polizas/1/renovar",
  "fields": []
}
```

## Decisiones Tecnicas

- Se uso un filtro global para seguridad por API key, evitando duplicacion en controladores.
- La prima se calcula como `canon + suma(valorAsegurado * tasaPrima)` para riesgos activos.
- El IPC es configurable mediante `app.business.ipc-rate`.
- Las validaciones funcionales usan excepciones custom y codigos de negocio.
- H2 se configura en memoria para facilitar ejecucion y pruebas.
- Los datos semilla se crean con `CommandLineRunner` para mantener el arranque autocontenido.
- Se fijo Lombok `1.18.42` y Byte Buddy `1.17.8` por compatibilidad con el JDK 25 instalado en el entorno local, manteniendo Java 17 como target de compilacion.
