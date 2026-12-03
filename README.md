# Quality Review Agent

Agente [A2A](https://a2a-protocol.org) (Agent2Agent) hecho con **Java y Spring Boot** que revisa la **calidad** de un fragmento de código Java y devuelve sus hallazgos.

Forma parte de una prueba de concepto con el SDK Java de A2A (`a2a-java` 1.5.1.Final), donde un orquestador consulta a varios agentes en paralelo:

| Repo | Rol | Tecnología | Puerto |
|------|-----|-----------|--------|
| [`code-review-orchestrator`](https://github.com/yledesma-accenture/code-review-orchestrator) | Orquestador / cliente A2A | Java + Spring Boot | 8080 |
| `quality-review-agent` (este) | Agente de calidad | Java + Spring Boot | 8081 |
| [`security-review-agent`](https://github.com/yledesma-accenture/security-review-agent) | Agente de seguridad | Python | 8083 |

## Qué hace

Recibe código como texto y aplica reglas simples de calidad (`CodeReviewService`):

| Regla | Hallazgo |
|-------|----------|
| El código contiene `System.out.println` | Evitar `System.out.println`, usar un logger |
| El código contiene `printStackTrace` | Evitar `printStackTrace`, usar un logger |
| Ninguna de las anteriores | "No se encontraron problemas de calidad en el código." |

Las reglas son deliberadamente básicas: el foco del proyecto es mostrar cómo se publica un agente A2A, no hacer un análisis estático real. Para algo más serio, el lugar para cambiar es `CodeReviewService`.

## Cómo está armado

Spring no tiene un starter oficial de A2A (Quarkus sí). Este agente usa el starter de la comunidad [`a2a-spring-boot-starter-web`](https://github.com/soheilqalamkari) 0.2.0 sobre el SDK `a2a-java`. Como ese starter se construyó para Spring Boot 3.5 (Jackson 2), en Spring Boot 4 hace falta agregar también `spring-boot-jackson2`.

Solo hay dos piezas propias:

- **`AgentConfiguration`**: un `@Bean AgentCard` que describe al agente (nombre, skill `code_review`, transporte JSON-RPC y URL `http://localhost:8081/a2a`).
- **`QualityReviewAgentExecutor`**: implementa `AgentExecutor`. Lee el texto del usuario con `context.getUserInput("\n")`, llama a `CodeReviewService` y publica el resultado como artefacto (`emitter.addArtifact(...)` y `emitter.complete()`). Si algo falla, `emitter.fail()`.

El starter expone el resto:

| Ruta | Qué es |
|------|--------|
| `/.well-known/agent-card.json` | `AgentCard` (descubrimiento) |
| `/a2a` | Endpoint JSON-RPC (`SendMessage`) |

## Requisitos

- Java 21
- Maven (incluido el wrapper `mvnw`)

## Cómo correrlo

```powershell
./mvnw spring-boot:run
```

El agente queda escuchando en `http://localhost:8081`. Para ver su tarjeta:

```powershell
curl http://localhost:8081/.well-known/agent-card.json
```

Tests:

```powershell
./mvnw test
```

## Probarlo de punta a punta

Lo normal es usarlo a través del orquestador (puerto 8080), que descubre la tarjeta y le manda el mensaje:

```powershell
curl -X POST http://localhost:8080/reviews/quality `
  -H "Content-Type: text/plain" `
  --data-binary 'public class Demo { void run() { System.out.println("hola"); } }'
```

La colección de [Bruno](https://www.usebruno.com) está en la carpeta `bruno/` del repo del orquestador.

## Configuración

`src/main/resources/application.properties`:

```properties
spring.application.name=quality-review-agent
server.port=8081
```

Si cambias el puerto, actualiza también la URL dentro de `AgentConfiguration` (la tarjeta tiene que apuntar a donde el agente realmente escucha) y la de `agents.quality.servlet.url` en el orquestador.

## Stack

- Java 21 + Spring Boot 4.1.2
- `io.github.soheilqalamkari:a2a-spring-boot-starter-web` 0.2.0 (comunidad)
- `org.a2aproject.sdk` (a2a-java) 1.5.1.Final
- Protocolo A2A 1.0
