# 🗂️ Guía paso a paso: el asistente del LMS y la ingeniería de contexto

Vas a construir un asistente académico con Spring Boot y OpenRouter, y a mejorar **lo que el modelo ve** antes de responder. Es la práctica del módulo [Ingeniería de Contexto](../../../material/ejemplos/explicacion-conceptual.md) y usa el caso del [asistente del LMS](../../../material/ejemplos/07-caso-asistente-del-lms.md). Todo se hace en **un solo controlador**, que crece en cada paso.

La pregunta que nos acompaña: **«¿Por qué mi nota final es 3.8?»**

| Paso | Qué construyes | Concepto del módulo |
| ---- | -------------- | ------------------- |
| 0 | Proyecto y dependencias | Estructura de Maven |
| 1 | La aplicación arranca | `@SpringBootApplication` |
| 2 | El controlador y la clave | Variables de entorno |
| 3 | Solo la pregunta | Contexto, tokens, contexto insuficiente |
| 4 | Instrucciones del sistema | Rol, reglas y formato |
| 5 | Datos del estudiante | Datos externos |
| 6 | Solo lo que sirve | Selección, actualización, contexto excesivo |
| 7 | La conversación | Historial y memoria de corto plazo |
| 8 | Resumir lo antiguo | Compresión |
| 9 | La plantilla | Orden, priorización, trazabilidad |

## 🗺️ Mapa del proyecto

El número indica el paso en que aparece cada archivo.

```text
ejemplo-contexto/
├── pom.xml                              [0] dependencias
└── src/main/
    ├── java/com/example/openrouter/
    │   ├── OpenRouterApplication.java   [1] arranca la aplicación
    │   └── OpenRouterController.java    [2] aquí hacemos las pruebas
    └── resources/
        └── application.properties       [2] puerto y clave
```

### 🔄 Cómo viaja una petición al terminar

```text
pregunta ─► seleccionar datos ─► armar la plantilla ─► + historial + pregunta ─► OpenRouter
                                                                                     │
respuesta + contexto + tokens ◄── resumir lo antiguo ◄── guardar el turno ◄──────────┘
```

## ✅ Requisitos

- Java 21 o superior y Maven 3.6.3 o superior (`java -version`, `mvn -version`).
- Una API Key de OpenRouter: <https://openrouter.ai/keys>
- `curl` o Postman. Opcional: `jq` para leer mejor el JSON.

> ⚠️ Usa **solo datos ficticios**: lo que envías sale de tu equipo.

## 📁 Paso 0 · Proyecto y dependencias

```bash
mkdir -p ejemplo-contexto/src/main/java/com/example/openrouter
mkdir -p ejemplo-contexto/src/main/resources
cd ejemplo-contexto
```

#### 📄 Crea `pom.xml`

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>4.1.2</version>
        <relativePath/>
    </parent>

    <groupId>com.example</groupId>
    <artifactId>ejemplo-contexto</artifactId>
    <version>1.0.0</version>

    <properties>
        <java.version>21</java.version>
    </properties>

    <dependencies>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-webmvc</artifactId>
        </dependency>
    </dependencies>

    <build>
        <plugins>
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
            </plugin>
        </plugins>
    </build>
</project>
```

## 🚀 Paso 1 · La aplicación arranca

#### 📄 Crea `src/main/java/com/example/openrouter/OpenRouterApplication.java`

```java
package com.example.openrouter;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class OpenRouterApplication {

    public static void main(String[] args) {
        SpringApplication.run(OpenRouterApplication.class, args);
    }
}
```

▶️ Desde la carpeta `ejemplo-contexto/`:

```bash
mvn spring-boot:run
```

- [ ] En la consola aparece `Started OpenRouterApplication`.

## 🔑 Paso 2 · El controlador y la clave

La clave es un secreto: se lee de una **variable de entorno** y no se escribe en ningún archivo.

#### 📄 Crea `src/main/resources/application.properties`

```properties
server.port=8085
openrouter.api.key=${OPENROUTER_API_KEY}
```

#### 📄 Crea `src/main/java/com/example/openrouter/OpenRouterController.java`

Todavía no hay IA: solo comprobamos que la petición llega y que la clave se carga.

```java
package com.example.openrouter;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/ai")
public class OpenRouterController {

    @Value("${openrouter.api.key}")
    private String apiKey;

    @PostMapping("/ask")
    public String ask(@RequestBody Map<String, String> request) {

        String question = request.get("question");

        // Nunca se muestra la clave: solo si está o no
        String clave = apiKey.isBlank() ? "no" : "sí";

        return "Recibí tu pregunta: " + question + " (clave cargada: " + clave + ")";
    }
}
```

▶️ Detén la aplicación (`Ctrl+C`), define la variable **en la misma terminal** y arranca:

```bash
# Linux / macOS
export OPENROUTER_API_KEY="tu-clave"
mvn spring-boot:run
```

```powershell
# Windows (PowerShell)
$env:OPENROUTER_API_KEY="tu-clave"
mvn spring-boot:run
```

En otra terminal:

```bash
curl -s -X POST http://localhost:8085/api/ai/ask \
  -H "Content-Type: application/json" \
  -d '{"question":"¿Por qué mi nota final es 3.8?"}'
```

En Postman: método `POST`, la misma URL y Body → raw → JSON.

- [ ] La respuesta termina en `(clave cargada: sí)`.

> 🔁 **En todos los pasos siguientes:** cambia el controlador, detén con `Ctrl+C`, ejecuta `mvn spring-boot:run` y repite el `curl`.

## 👀 Paso 3 · Solo la pregunta

Primera llamada a la IA, **sin ningún contexto**. Desde ahora la respuesta trae cuatro campos para poder **evaluar** lo que haces:

| Campo | Qué muestra |
| ----- | ----------- |
| `respuesta` | El texto del modelo. |
| `modelo` | Qué modelo contestó (`openrouter/free` elige uno disponible). |
| `tokensEntrada` | Cuántos tokens ocupó lo que enviaste. |
| `contexto` | **Todo lo que el modelo vio**, mensaje por mensaje. |

El código tiene dos métodos de apoyo: `llamar` envía los mensajes a OpenRouter y `texto` saca `choices[0].message.content`.

#### 📄 Escribe en `OpenRouterController.java`

```java
package com.example.openrouter;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@RestController
@RequestMapping("/api/ai")
public class OpenRouterController {

    @Value("${openrouter.api.key}")
    private String apiKey;

    private final RestClient restClient = RestClient.create();

    @PostMapping("/ask")
    public Map<String, Object> ask(@RequestBody Map<String, String> request) {

        String question = request.get("question");

        // El contexto: todo lo que el modelo va a ver
        List<Map<String, String>> mensajes = new ArrayList<>();
        mensajes.add(Map.of("role", "user", "content", question));

        Map response = llamar(mensajes);
        String respuesta = texto(response);

        // Devolvemos la respuesta y lo necesario para evaluar el contexto
        Map<String, Object> usage = (Map<String, Object>) response.getOrDefault("usage", Map.of());

        Map<String, Object> salida = new LinkedHashMap<>();
        salida.put("respuesta", respuesta);
        salida.put("modelo", response.get("model"));
        salida.put("tokensEntrada", usage.get("prompt_tokens"));
        salida.put("contexto", mensajes);
        return salida;
    }

    // Envía los mensajes a OpenRouter
    private Map llamar(List<Map<String, String>> mensajes) {
        return restClient.post()
            .uri("https://openrouter.ai/api/v1/chat/completions")
            .header("Authorization", "Bearer " + apiKey)
            .header("Content-Type", "application/json")
            .body(Map.of("model", "openrouter/free", "messages", mensajes))
            .retrieve()
            .body(Map.class);
    }

    // Saca choices[0].message.content
    private String texto(Map response) {
        List<Map<String, Object>> choices =
            (List<Map<String, Object>>) response.get("choices");

        Map<String, Object> message =
            (Map<String, Object>) choices.get(0).get("message");

        return Objects.toString(message.get("content"), "(sin texto: repite la petición)");
    }
}
```

▶️ Repite el `curl`.

👀 El modelo no sabe quién eres ni qué notas tienes. Puede pedir más datos o inventarlos. Es un contexto **insuficiente**: el problema no es el modelo, es lo que recibió.

- [ ] En `contexto` solo está mi pregunta.
- [ ] Anoto `tokensEntrada`: ______

## 📜 Paso 4 · Instrucciones del sistema

Añadimos un mensaje `system` con el rol, las reglas y el formato.

```java
private static final String INSTRUCCIONES = """
    Eres el asistente académico de un LMS.
    Responde breve y en español.
    No modifiques notas ni inventes datos.
    Si te falta un dato, dilo.
    """;
```

```java
mensajes.add(Map.of("role", "system", "content", INSTRUCCIONES));
```

<details>
<summary>📄 Ver <code>OpenRouterController.java</code> completo del paso 4</summary>

```java
package com.example.openrouter;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@RestController
@RequestMapping("/api/ai")
public class OpenRouterController {

    @Value("${openrouter.api.key}")
    private String apiKey;

    private final RestClient restClient = RestClient.create();

    private static final String INSTRUCCIONES = """
        Eres el asistente académico de un LMS.
        Responde breve y en español.
        No modifiques notas ni inventes datos.
        Si te falta un dato, dilo.
        """;

    @PostMapping("/ask")
    public Map<String, Object> ask(@RequestBody Map<String, String> request) {

        String question = request.get("question");

        // El contexto: todo lo que el modelo va a ver
        List<Map<String, String>> mensajes = new ArrayList<>();
        mensajes.add(Map.of("role", "system", "content", INSTRUCCIONES));
        mensajes.add(Map.of("role", "user", "content", question));

        Map response = llamar(mensajes);
        String respuesta = texto(response);

        // Devolvemos la respuesta y lo necesario para evaluar el contexto
        Map<String, Object> usage = (Map<String, Object>) response.getOrDefault("usage", Map.of());

        Map<String, Object> salida = new LinkedHashMap<>();
        salida.put("respuesta", respuesta);
        salida.put("modelo", response.get("model"));
        salida.put("tokensEntrada", usage.get("prompt_tokens"));
        salida.put("contexto", mensajes);
        return salida;
    }

    // Envía los mensajes a OpenRouter
    private Map llamar(List<Map<String, String>> mensajes) {
        return restClient.post()
            .uri("https://openrouter.ai/api/v1/chat/completions")
            .header("Authorization", "Bearer " + apiKey)
            .header("Content-Type", "application/json")
            .body(Map.of("model", "openrouter/free", "messages", mensajes))
            .retrieve()
            .body(Map.class);
    }

    // Saca choices[0].message.content
    private String texto(Map response) {
        List<Map<String, Object>> choices =
            (List<Map<String, Object>>) response.get("choices");

        Map<String, Object> message =
            (Map<String, Object>) choices.get(0).get("message");

        return Objects.toString(message.get("content"), "(sin texto: repite la petición)");
    }
}
```

</details>

👀 Cambia el comportamiento, pero **sigue sin saber tus notas**. Con «Si te falta un dato, dilo», debería admitirlo en vez de inventar.

- [ ] Hay dos mensajes en `contexto`.
- [ ] Anoto `tokensEntrada`: ______

## 📊 Paso 5 · Datos del estudiante

Añadimos **datos externos** (ficticios) al mensaje `system`.

```java
// Datos ficticios del estudiante
private static final String DATOS = """
    Curso: Bases de Datos.
    Actividad 1: 4.0 (peso 20 %).
    Proyecto: 3.5 (peso 40 %).
    Examen final: 4.0 (peso 40 %).
    Escala: 0.0 a 5.0. Se aprueba con 3.0.
    """;
```

```java
mensajes.add(Map.of("role", "system", "content", INSTRUCCIONES + "\nDatos:\n" + DATOS));
```

<details>
<summary>📄 Ver <code>OpenRouterController.java</code> completo del paso 5</summary>

```java
package com.example.openrouter;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@RestController
@RequestMapping("/api/ai")
public class OpenRouterController {

    @Value("${openrouter.api.key}")
    private String apiKey;

    private final RestClient restClient = RestClient.create();

    private static final String INSTRUCCIONES = """
        Eres el asistente académico de un LMS.
        Responde breve y en español.
        No modifiques notas ni inventes datos.
        Si te falta un dato, dilo.
        """;

    // Datos ficticios del estudiante
    private static final String DATOS = """
        Curso: Bases de Datos.
        Actividad 1: 4.0 (peso 20 %).
        Proyecto: 3.5 (peso 40 %).
        Examen final: 4.0 (peso 40 %).
        Escala: 0.0 a 5.0. Se aprueba con 3.0.
        """;

    @PostMapping("/ask")
    public Map<String, Object> ask(@RequestBody Map<String, String> request) {

        String question = request.get("question");

        // El contexto: todo lo que el modelo va a ver
        List<Map<String, String>> mensajes = new ArrayList<>();
        mensajes.add(Map.of("role", "system", "content", INSTRUCCIONES + "\nDatos:\n" + DATOS));
        mensajes.add(Map.of("role", "user", "content", question));

        Map response = llamar(mensajes);
        String respuesta = texto(response);

        // Devolvemos la respuesta y lo necesario para evaluar el contexto
        Map<String, Object> usage = (Map<String, Object>) response.getOrDefault("usage", Map.of());

        Map<String, Object> salida = new LinkedHashMap<>();
        salida.put("respuesta", respuesta);
        salida.put("modelo", response.get("model"));
        salida.put("tokensEntrada", usage.get("prompt_tokens"));
        salida.put("contexto", mensajes);
        return salida;
    }

    // Envía los mensajes a OpenRouter
    private Map llamar(List<Map<String, String>> mensajes) {
        return restClient.post()
            .uri("https://openrouter.ai/api/v1/chat/completions")
            .header("Authorization", "Bearer " + apiKey)
            .header("Content-Type", "application/json")
            .body(Map.of("model", "openrouter/free", "messages", mensajes))
            .retrieve()
            .body(Map.class);
    }

    // Saca choices[0].message.content
    private String texto(Map response) {
        List<Map<String, Object>> choices =
            (List<Map<String, Object>>) response.get("choices");

        Map<String, Object> message =
            (Map<String, Object>) choices.get(0).get("message");

        return Objects.toString(message.get("content"), "(sin texto: repite la petición)");
    }
}
```

</details>

👀 Ahora puede explicar el cálculo. Compruébalo tú: `4.0×0.20 + 3.5×0.40 + 4.0×0.40 = 3.8`.

- [ ] La respuesta usa mis notas.
- [ ] Pregunto `¿Cuántas faltas tengo?` y no inventa la respuesta.

## ✂️ Paso 6 · Solo lo que sirve (selección)

Un sistema real tiene mucha más información que las notas: reglamentos, matrículas, biblioteca... Cambiamos `DATOS` por una lista de **fragmentos**, cada uno con su fuente, si está **vigente** y sus palabras clave.

```java
// Selección: solo lo vigente y relacionado con la pregunta
private String seleccionar(String question, boolean filtrar) {
    // Minúsculas y sin tildes: "Matrícula" coincide con "matricul"
    String pregunta = Normalizer.normalize(question.toLowerCase(), Normalizer.Form.NFD)
        .replaceAll("\\p{M}", "");

    return FRAGMENTOS.stream()
        .filter(f -> !filtrar || (f.vigente() && f.claves().stream().anyMatch(pregunta::contains)))
        .map(f -> "[" + f.fuente() + "] " + f.texto())
        .collect(Collectors.joining("\n"));
}
```

Para comparar, el `curl` acepta `"seleccionar":"no"`, que envía **todo**, incluido un reglamento derogado.

<details>
<summary>📄 Ver <code>OpenRouterController.java</code> completo del paso 6</summary>

```java
package com.example.openrouter;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/ai")
public class OpenRouterController {

    @Value("${openrouter.api.key}")
    private String apiKey;

    private final RestClient restClient = RestClient.create();

    private static final String INSTRUCCIONES = """
        Eres el asistente académico de un LMS.
        Responde breve y en español.
        No modifiques notas ni inventes datos.
        Si te falta un dato, dilo.
        """;

    // Datos ficticios. En una aplicación real vendrían de una base de datos
    private record Fragmento(String fuente, boolean vigente, List<String> claves, String texto) {}

    private static final List<Fragmento> FRAGMENTOS = List.of(
        new Fragmento("Notas de Bases de Datos", true, List.of("nota", "aprob", "proyecto", "examen", "peso"),
            "Actividad 1: 4.0 (peso 20 %). Proyecto: 3.5 (peso 40 %). Examen final: 4.0 (peso 40 %)."),
        new Fragmento("Reglamento académico vigente, sección 4.2", true, List.of("nota", "aprob", "escala"),
            "La escala va de 0.0 a 5.0. Se aprueba con 3.0."),
        new Fragmento("Reglamento de 2019 (derogado)", false, List.of("nota", "aprob", "escala"),
            "La escala va de 0 a 10. Se aprueba con 6.0."),
        new Fragmento("Matrículas", true, List.of("matricul", "inscri"),
            "La matrícula del próximo periodo abre el 10 de enero."),
        new Fragmento("Biblioteca", true, List.of("biblioteca", "libro"),
            "La biblioteca abre de lunes a sábado, de 8 a 20 h."),
        new Fragmento("Cafetería", true, List.of("cafeter", "almuerzo"),
            "La cafetería ofrece descuento a estudiantes los viernes.")
    );

    @PostMapping("/ask")
    public Map<String, Object> ask(@RequestBody Map<String, String> request) {

        String question = request.get("question");
        boolean filtrar = !"no".equals(request.get("seleccionar"));

        // El contexto: todo lo que el modelo va a ver
        List<Map<String, String>> mensajes = new ArrayList<>();
        String datos = seleccionar(question, filtrar);
        mensajes.add(Map.of("role", "system", "content", INSTRUCCIONES + "\nDatos:\n" + datos));
        mensajes.add(Map.of("role", "user", "content", question));

        Map response = llamar(mensajes);
        String respuesta = texto(response);

        // Devolvemos la respuesta y lo necesario para evaluar el contexto
        Map<String, Object> usage = (Map<String, Object>) response.getOrDefault("usage", Map.of());

        Map<String, Object> salida = new LinkedHashMap<>();
        salida.put("respuesta", respuesta);
        salida.put("modelo", response.get("model"));
        salida.put("tokensEntrada", usage.get("prompt_tokens"));
        salida.put("contexto", mensajes);
        return salida;
    }

    // Selección: solo lo vigente y relacionado con la pregunta
    private String seleccionar(String question, boolean filtrar) {
        // Minúsculas y sin tildes: "Matrícula" coincide con "matricul"
        String pregunta = Normalizer.normalize(question.toLowerCase(), Normalizer.Form.NFD)
            .replaceAll("\\p{M}", "");

        return FRAGMENTOS.stream()
            .filter(f -> !filtrar || (f.vigente() && f.claves().stream().anyMatch(pregunta::contains)))
            .map(f -> "[" + f.fuente() + "] " + f.texto())
            .collect(Collectors.joining("\n"));
    }

    // Envía los mensajes a OpenRouter
    private Map llamar(List<Map<String, String>> mensajes) {
        return restClient.post()
            .uri("https://openrouter.ai/api/v1/chat/completions")
            .header("Authorization", "Bearer " + apiKey)
            .header("Content-Type", "application/json")
            .body(Map.of("model", "openrouter/free", "messages", mensajes))
            .retrieve()
            .body(Map.class);
    }

    // Saca choices[0].message.content
    private String texto(Map response) {
        List<Map<String, Object>> choices =
            (List<Map<String, Object>>) response.get("choices");

        Map<String, Object> message =
            (Map<String, Object>) choices.get(0).get("message");

        return Objects.toString(message.get("content"), "(sin texto: repite la petición)");
    }
}
```

</details>

▶️ Haz las dos peticiones:

```bash
curl -s -X POST http://localhost:8085/api/ai/ask \
  -H "Content-Type: application/json" \
  -d '{"question":"¿Aprobé el curso con 3.8?"}'

curl -s -X POST http://localhost:8085/api/ai/ask \
  -H "Content-Type: application/json" \
  -d '{"question":"¿Aprobé el curso con 3.8?","seleccionar":"no"}'
```

👀 Sin selección hay dos escalas que **se contradicen** (se aprueba con 3.0 o con 6.0) y datos que sobran. El modelo puede acertar o no: depende de cuál elija.

| | Con selección | Sin selección |
|---|---|---|
| `tokensEntrada` | | |
| Fragmentos que vio | | |
| ¿Respuesta correcta? | | |

> ℹ️ `openrouter/free` puede cambiar de modelo entre peticiones y cada modelo cuenta tokens a su manera. Mira el campo `modelo` antes de comparar cifras.

> 🔎 Elegir por palabras clave es lo más simple, y falla si preguntas con otras palabras. Los [embeddings](../../../material/ejemplos/03-embeddings-y-espacio-semantico-para-el-contexto.md) eligen por significado.

- [ ] Completo la tabla.

## 💬 Paso 7 · La conversación (historial)

El modelo **no recuerda** nada entre peticiones. Si queremos que entienda «¿Y el examen?», tenemos que **enviarle** lo anterior. Guardamos cada turno en una lista y la añadimos antes de la pregunta.

```java
private final List<Map<String, String>> historial = new ArrayList<>();
```

```java
mensajes.addAll(historial);                                         // antes de la pregunta
...
historial.add(Map.of("role", "user", "content", question));         // después de responder
historial.add(Map.of("role", "assistant", "content", respuesta));
```

`DELETE /api/ai/historial` empieza una conversación nueva.

<details>
<summary>📄 Ver <code>OpenRouterController.java</code> completo del paso 7</summary>

```java
package com.example.openrouter;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/ai")
public class OpenRouterController {

    @Value("${openrouter.api.key}")
    private String apiKey;

    private final RestClient restClient = RestClient.create();

    // Memoria de corto plazo: se pierde al reiniciar y la comparten todos los usuarios
    private final List<Map<String, String>> historial = new ArrayList<>();

    private static final String INSTRUCCIONES = """
        Eres el asistente académico de un LMS.
        Responde breve y en español.
        No modifiques notas ni inventes datos.
        Si te falta un dato, dilo.
        """;

    // Datos ficticios. En una aplicación real vendrían de una base de datos
    private record Fragmento(String fuente, boolean vigente, List<String> claves, String texto) {}

    private static final List<Fragmento> FRAGMENTOS = List.of(
        new Fragmento("Notas de Bases de Datos", true, List.of("nota", "aprob", "proyecto", "examen", "peso"),
            "Actividad 1: 4.0 (peso 20 %). Proyecto: 3.5 (peso 40 %). Examen final: 4.0 (peso 40 %)."),
        new Fragmento("Reglamento académico vigente, sección 4.2", true, List.of("nota", "aprob", "escala"),
            "La escala va de 0.0 a 5.0. Se aprueba con 3.0."),
        new Fragmento("Reglamento de 2019 (derogado)", false, List.of("nota", "aprob", "escala"),
            "La escala va de 0 a 10. Se aprueba con 6.0."),
        new Fragmento("Matrículas", true, List.of("matricul", "inscri"),
            "La matrícula del próximo periodo abre el 10 de enero."),
        new Fragmento("Biblioteca", true, List.of("biblioteca", "libro"),
            "La biblioteca abre de lunes a sábado, de 8 a 20 h."),
        new Fragmento("Cafetería", true, List.of("cafeter", "almuerzo"),
            "La cafetería ofrece descuento a estudiantes los viernes.")
    );

    @PostMapping("/ask")
    public Map<String, Object> ask(@RequestBody Map<String, String> request) {

        String question = request.get("question");
        boolean filtrar = !"no".equals(request.get("seleccionar"));

        // El contexto: todo lo que el modelo va a ver
        List<Map<String, String>> mensajes = new ArrayList<>();
        String datos = seleccionar(question, filtrar);
        mensajes.add(Map.of("role", "system", "content", INSTRUCCIONES + "\nDatos:\n" + datos));
        mensajes.addAll(historial);
        mensajes.add(Map.of("role", "user", "content", question));

        Map response = llamar(mensajes);
        String respuesta = texto(response);

        // Guardar el turno para la siguiente pregunta
        historial.add(Map.of("role", "user", "content", question));
        historial.add(Map.of("role", "assistant", "content", respuesta));

        // Devolvemos la respuesta y lo necesario para evaluar el contexto
        Map<String, Object> usage = (Map<String, Object>) response.getOrDefault("usage", Map.of());

        Map<String, Object> salida = new LinkedHashMap<>();
        salida.put("respuesta", respuesta);
        salida.put("modelo", response.get("model"));
        salida.put("tokensEntrada", usage.get("prompt_tokens"));
        salida.put("contexto", mensajes);
        return salida;
    }

    // Empezar una conversación nueva
    @DeleteMapping("/historial")
    public String borrarHistorial() {
        historial.clear();
        return "Historial borrado";
    }

    // Selección: solo lo vigente y relacionado con la pregunta
    private String seleccionar(String question, boolean filtrar) {
        // Minúsculas y sin tildes: "Matrícula" coincide con "matricul"
        String pregunta = Normalizer.normalize(question.toLowerCase(), Normalizer.Form.NFD)
            .replaceAll("\\p{M}", "");

        return FRAGMENTOS.stream()
            .filter(f -> !filtrar || (f.vigente() && f.claves().stream().anyMatch(pregunta::contains)))
            .map(f -> "[" + f.fuente() + "] " + f.texto())
            .collect(Collectors.joining("\n"));
    }

    // Envía los mensajes a OpenRouter
    private Map llamar(List<Map<String, String>> mensajes) {
        return restClient.post()
            .uri("https://openrouter.ai/api/v1/chat/completions")
            .header("Authorization", "Bearer " + apiKey)
            .header("Content-Type", "application/json")
            .body(Map.of("model", "openrouter/free", "messages", mensajes))
            .retrieve()
            .body(Map.class);
    }

    // Saca choices[0].message.content
    private String texto(Map response) {
        List<Map<String, Object>> choices =
            (List<Map<String, Object>>) response.get("choices");

        Map<String, Object> message =
            (Map<String, Object>) choices.get(0).get("message");

        return Objects.toString(message.get("content"), "(sin texto: repite la petición)");
    }
}
```

</details>

▶️ Envía en orden estas preguntas, sin reiniciar:

1. `¿Cuál es la nota de mi proyecto?`
2. `¿Y cuánto pesa?`
3. `¿Cuándo abre la matrícula?`
4. `¿Qué te pregunté primero?`

```bash
curl -s -X DELETE http://localhost:8085/api/ai/historial
```

👀 `contexto` y `tokensEntrada` **crecen** en cada turno. Es un historial largo sin resumir.

⚠️ Fíjate en la pregunta 2: «¿Y cuánto pesa?» contiene `pesa` y trae las notas. Si una pregunta no tiene ninguna palabra clave, no viajan datos y el modelo solo cuenta con el historial.

> Esta lista vive en memoria: se pierde al reiniciar y **la comparten todos los usuarios**. En una aplicación real hay un historial por usuario.

- [ ] La pregunta 4 se responde bien.

## 🗜️ Paso 8 · Resumir lo antiguo (compresión)

Cuando hay más de 2 turnos, pedimos al propio modelo que **resuma** los antiguos. El resumen va en el `system` y solo el último turno queda textual.

```java
// Compresión: si hay más de 2 turnos, resume los antiguos y deja solo el último
private void comprimir() {
    if (historial.size() <= 4) {
        return;
    }

    List<Map<String, String>> antiguos = historial.subList(0, historial.size() - 2);

    String conversacion = antiguos.stream()
        .map(m -> m.get("role") + ": " + m.get("content"))
        .collect(Collectors.joining("\n"));

    resumen = texto(llamar(List.of(
        Map.of("role", "system", "content",
            "Resume la conversación en máximo 3 líneas. Conserva datos y decisiones."),
        Map.of("role", "user", "content",
            "Resumen anterior: " + resumen + "\n" + conversacion)
    )));

    antiguos.clear(); // borra del historial lo que ya está resumido
}
```

<details>
<summary>📄 Ver <code>OpenRouterController.java</code> completo del paso 8</summary>

```java
package com.example.openrouter;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/ai")
public class OpenRouterController {

    @Value("${openrouter.api.key}")
    private String apiKey;

    private final RestClient restClient = RestClient.create();

    // Memoria de corto plazo: se pierde al reiniciar y la comparten todos los usuarios
    private final List<Map<String, String>> historial = new ArrayList<>();

    // Lo antiguo de la conversación, comprimido
    private String resumen = "";

    private static final String INSTRUCCIONES = """
        Eres el asistente académico de un LMS.
        Responde breve y en español.
        No modifiques notas ni inventes datos.
        Si te falta un dato, dilo.
        """;

    // Datos ficticios. En una aplicación real vendrían de una base de datos
    private record Fragmento(String fuente, boolean vigente, List<String> claves, String texto) {}

    private static final List<Fragmento> FRAGMENTOS = List.of(
        new Fragmento("Notas de Bases de Datos", true, List.of("nota", "aprob", "proyecto", "examen", "peso"),
            "Actividad 1: 4.0 (peso 20 %). Proyecto: 3.5 (peso 40 %). Examen final: 4.0 (peso 40 %)."),
        new Fragmento("Reglamento académico vigente, sección 4.2", true, List.of("nota", "aprob", "escala"),
            "La escala va de 0.0 a 5.0. Se aprueba con 3.0."),
        new Fragmento("Reglamento de 2019 (derogado)", false, List.of("nota", "aprob", "escala"),
            "La escala va de 0 a 10. Se aprueba con 6.0."),
        new Fragmento("Matrículas", true, List.of("matricul", "inscri"),
            "La matrícula del próximo periodo abre el 10 de enero."),
        new Fragmento("Biblioteca", true, List.of("biblioteca", "libro"),
            "La biblioteca abre de lunes a sábado, de 8 a 20 h."),
        new Fragmento("Cafetería", true, List.of("cafeter", "almuerzo"),
            "La cafetería ofrece descuento a estudiantes los viernes.")
    );

    @PostMapping("/ask")
    public Map<String, Object> ask(@RequestBody Map<String, String> request) {

        String question = request.get("question");
        boolean filtrar = !"no".equals(request.get("seleccionar"));

        // El contexto: todo lo que el modelo va a ver
        List<Map<String, String>> mensajes = new ArrayList<>();
        String datos = seleccionar(question, filtrar);
        mensajes.add(Map.of("role", "system", "content",
            INSTRUCCIONES + "\nDatos:\n" + datos + "\nResumen de la conversación:\n" + resumen));
        mensajes.addAll(historial);
        mensajes.add(Map.of("role", "user", "content", question));

        Map response = llamar(mensajes);
        String respuesta = texto(response);

        // Guardar el turno para la siguiente pregunta
        historial.add(Map.of("role", "user", "content", question));
        historial.add(Map.of("role", "assistant", "content", respuesta));

        comprimir();

        // Devolvemos la respuesta y lo necesario para evaluar el contexto
        Map<String, Object> usage = (Map<String, Object>) response.getOrDefault("usage", Map.of());

        Map<String, Object> salida = new LinkedHashMap<>();
        salida.put("respuesta", respuesta);
        salida.put("modelo", response.get("model"));
        salida.put("tokensEntrada", usage.get("prompt_tokens"));
        salida.put("contexto", mensajes);
        return salida;
    }

    // Empezar una conversación nueva
    @DeleteMapping("/historial")
    public String borrarHistorial() {
        historial.clear();
        resumen = "";
        return "Historial borrado";
    }

    // Selección: solo lo vigente y relacionado con la pregunta
    private String seleccionar(String question, boolean filtrar) {
        // Minúsculas y sin tildes: "Matrícula" coincide con "matricul"
        String pregunta = Normalizer.normalize(question.toLowerCase(), Normalizer.Form.NFD)
            .replaceAll("\\p{M}", "");

        return FRAGMENTOS.stream()
            .filter(f -> !filtrar || (f.vigente() && f.claves().stream().anyMatch(pregunta::contains)))
            .map(f -> "[" + f.fuente() + "] " + f.texto())
            .collect(Collectors.joining("\n"));
    }

    // Compresión: si hay más de 2 turnos, resume los antiguos y deja solo el último
    private void comprimir() {
        if (historial.size() <= 4) {
            return;
        }

        List<Map<String, String>> antiguos = historial.subList(0, historial.size() - 2);

        String conversacion = antiguos.stream()
            .map(m -> m.get("role") + ": " + m.get("content"))
            .collect(Collectors.joining("\n"));

        resumen = texto(llamar(List.of(
            Map.of("role", "system", "content",
                "Resume la conversación en máximo 3 líneas. Conserva datos y decisiones."),
            Map.of("role", "user", "content",
                "Resumen anterior: " + resumen + "\n" + conversacion)
        )));

        antiguos.clear(); // borra del historial lo que ya está resumido
    }

    // Envía los mensajes a OpenRouter
    private Map llamar(List<Map<String, String>> mensajes) {
        return restClient.post()
            .uri("https://openrouter.ai/api/v1/chat/completions")
            .header("Authorization", "Bearer " + apiKey)
            .header("Content-Type", "application/json")
            .body(Map.of("model", "openrouter/free", "messages", mensajes))
            .retrieve()
            .body(Map.class);
    }

    // Saca choices[0].message.content
    private String texto(Map response) {
        List<Map<String, Object>> choices =
            (List<Map<String, Object>>) response.get("choices");

        Map<String, Object> message =
            (Map<String, Object>) choices.get(0).get("message");

        return Objects.toString(message.get("content"), "(sin texto: repite la petición)");
    }
}
```

</details>

▶️ Borra el historial y repite las cuatro preguntas del paso 7.

👀 Desde la cuarta pregunta, `contexto` ya no tiene todos los turnos: aparece el **resumen**. Ten en cuenta que:

- resumir es **otra llamada** al modelo (más tiempo y más consumo del límite gratuito);
- el resumen **puede perder detalles**: comprueba si todavía sabe qué preguntaste primero.

- [ ] Leo el resumen en `contexto` y decido si conservó lo importante.

## 🧩 Paso 9 · La plantilla de contexto

Reunimos todo con la [plantilla de ocho apartados](../../../material/ejemplos/08-plantilla-de-contexto.md). La solicitud del usuario no va dentro: viaja en el mensaje `user`.

| Apartado de la plantilla | En el código |
| ------------------------ | ------------ |
| Rol del modelo | Fijo |
| Objetivo de la tarea | Fijo |
| Solicitud del usuario | Mensaje `user` |
| Contexto relevante | `seleccionar(...)`, cada dato con su fuente |
| Restricciones | Fijas, con la prioridad entre reglas e historial |
| Herramientas disponibles | Ninguna en esta práctica |
| Formato esperado | Fijo |
| Criterios de calidad | Fijos |

Se añaden además la **memoria** del estudiante (una preferencia fija) y el **resumen** de la conversación. El método `plantilla` reemplaza a `INSTRUCCIONES`.

Este es el controlador terminado.

#### 📄 Escribe en `OpenRouterController.java`

```java
package com.example.openrouter;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/ai")
public class OpenRouterController {

    @Value("${openrouter.api.key}")
    private String apiKey;

    private final RestClient restClient = RestClient.create();

    // Memoria de corto plazo: se pierde al reiniciar y la comparten todos los usuarios
    private final List<Map<String, String>> historial = new ArrayList<>();

    // Lo antiguo de la conversación, comprimido
    private String resumen = "";

    // Datos ficticios. En una aplicación real vendrían de una base de datos
    private record Fragmento(String fuente, boolean vigente, List<String> claves, String texto) {}

    private static final List<Fragmento> FRAGMENTOS = List.of(
        new Fragmento("Notas de Bases de Datos", true, List.of("nota", "aprob", "proyecto", "examen", "peso"),
            "Actividad 1: 4.0 (peso 20 %). Proyecto: 3.5 (peso 40 %). Examen final: 4.0 (peso 40 %)."),
        new Fragmento("Reglamento académico vigente, sección 4.2", true, List.of("nota", "aprob", "escala"),
            "La escala va de 0.0 a 5.0. Se aprueba con 3.0."),
        new Fragmento("Reglamento de 2019 (derogado)", false, List.of("nota", "aprob", "escala"),
            "La escala va de 0 a 10. Se aprueba con 6.0."),
        new Fragmento("Matrículas", true, List.of("matricul", "inscri"),
            "La matrícula del próximo periodo abre el 10 de enero."),
        new Fragmento("Biblioteca", true, List.of("biblioteca", "libro"),
            "La biblioteca abre de lunes a sábado, de 8 a 20 h."),
        new Fragmento("Cafetería", true, List.of("cafeter", "almuerzo"),
            "La cafetería ofrece descuento a estudiantes los viernes.")
    );

    @PostMapping("/ask")
    public Map<String, Object> ask(@RequestBody Map<String, String> request) {

        String question = request.get("question");
        boolean filtrar = !"no".equals(request.get("seleccionar"));

        // El contexto: todo lo que el modelo va a ver
        List<Map<String, String>> mensajes = new ArrayList<>();
        mensajes.add(Map.of("role", "system", "content", plantilla(seleccionar(question, filtrar))));
        mensajes.addAll(historial);
        mensajes.add(Map.of("role", "user", "content", question));

        Map response = llamar(mensajes);
        String respuesta = texto(response);

        // Guardar el turno para la siguiente pregunta
        historial.add(Map.of("role", "user", "content", question));
        historial.add(Map.of("role", "assistant", "content", respuesta));

        comprimir();

        // Devolvemos la respuesta y lo necesario para evaluar el contexto
        Map<String, Object> usage = (Map<String, Object>) response.getOrDefault("usage", Map.of());

        Map<String, Object> salida = new LinkedHashMap<>();
        salida.put("respuesta", respuesta);
        salida.put("modelo", response.get("model"));
        salida.put("tokensEntrada", usage.get("prompt_tokens"));
        salida.put("contexto", mensajes);
        return salida;
    }

    // Empezar una conversación nueva
    @DeleteMapping("/historial")
    public String borrarHistorial() {
        historial.clear();
        resumen = "";
        return "Historial borrado";
    }

    // Selección: solo lo vigente y relacionado con la pregunta
    private String seleccionar(String question, boolean filtrar) {
        // Minúsculas y sin tildes: "Matrícula" coincide con "matricul"
        String pregunta = Normalizer.normalize(question.toLowerCase(), Normalizer.Form.NFD)
            .replaceAll("\\p{M}", "");

        return FRAGMENTOS.stream()
            .filter(f -> !filtrar || (f.vigente() && f.claves().stream().anyMatch(pregunta::contains)))
            .map(f -> "[" + f.fuente() + "] " + f.texto())
            .collect(Collectors.joining("\n"));
    }

    // Compresión: si hay más de 2 turnos, resume los antiguos y deja solo el último
    private void comprimir() {
        if (historial.size() <= 4) {
            return;
        }

        List<Map<String, String>> antiguos = historial.subList(0, historial.size() - 2);

        String conversacion = antiguos.stream()
            .map(m -> m.get("role") + ": " + m.get("content"))
            .collect(Collectors.joining("\n"));

        resumen = texto(llamar(List.of(
            Map.of("role", "system", "content",
                "Resume la conversación en máximo 3 líneas. Conserva datos y decisiones."),
            Map.of("role", "user", "content",
                "Resumen anterior: " + resumen + "\n" + conversacion)
        )));

        antiguos.clear(); // borra del historial lo que ya está resumido
    }

    // Plantilla de contexto: lo estable es fijo; datos y resumen cambian en cada petición.
    // La solicitud del usuario viaja aparte, en el mensaje "user".
    private String plantilla(String datos) {
        return """
            # Rol del modelo
            Eres el asistente académico de un LMS.

            # Objetivo de la tarea
            Resolver dudas del estudiante sobre su curso de Bases de Datos.

            # Restricciones
            No modifiques notas ni inventes datos.
            Si el contexto no tiene el dato, dilo y recomienda contactar al docente.
            Si las reglas contradicen el historial, mandan las reglas.

            # Contexto relevante (con su fuente)
            %s

            # Memoria del estudiante
            Prefiere respuestas breves.

            # Resumen de la conversación
            %s

            # Herramientas disponibles
            Ninguna.

            # Formato esperado
            Español, máximo 5 líneas. Si hay un cálculo, muestra la fórmula.

            # Criterios de calidad
            Los números salen del contexto y se cita la fuente.
            """.formatted(
                datos.isBlank() ? "(sin datos para esta pregunta)" : datos,
                resumen.isBlank() ? "(conversación nueva)" : resumen);
    }

    // Envía los mensajes a OpenRouter
    private Map llamar(List<Map<String, String>> mensajes) {
        return restClient.post()
            .uri("https://openrouter.ai/api/v1/chat/completions")
            .header("Authorization", "Bearer " + apiKey)
            .header("Content-Type", "application/json")
            .body(Map.of("model", "openrouter/free", "messages", mensajes))
            .retrieve()
            .body(Map.class);
    }

    // Saca choices[0].message.content
    private String texto(Map response) {
        List<Map<String, Object>> choices =
            (List<Map<String, Object>>) response.get("choices");

        Map<String, Object> message =
            (Map<String, Object>) choices.get(0).get("message");

        return Objects.toString(message.get("content"), "(sin texto: repite la petición)");
    }
}
```

▶️ Para leer la plantilla tal como la recibe el modelo (requiere `jq`):

```bash
curl -s -X POST http://localhost:8085/api/ai/ask \
  -H "Content-Type: application/json" \
  -d '{"question":"¿Por qué mi nota final es 3.8?"}' | jq -r '.contexto[0].content'
```

👀 Quita `| jq ...` para ver la respuesta: debería mostrar la fórmula y citar la fuente. Los modelos gratuitos no siempre cumplen todo; anótalo, eso también es **evaluar**.

- [ ] Identifico cada apartado en el contexto.

## 🏁 Retos

1. **Lista de verificación:** aplica la [lista](../../../material/ejemplos/06-problemas-principios-y-lista-de-verificacion.md) a la plantilla. ¿Qué respondes «no»?
2. **Actualización:** marca el reglamento de 2019 como vigente (`true`) y pregunta si aprobaste. ¿Qué ocurre?
3. **Selección:** pregunta `¿Qué calificación saqué?`. No trae datos. Arréglalo y explica el límite de las palabras clave.
4. **Ejemplos en contexto:** añade a la plantilla una pregunta y su respuesta modelo. ¿Mejora el formato? ¿Cuántos tokens cuesta?
5. **Estado de la tarea:** añade un apartado `# Estado de la tarea` para un trámite de revisión de nota con sus fases.
6. **Errores:** si falta `question`, responde con un mensaje claro en lugar de un error 500.

## 📋 Evalúa tu contexto

Haz la misma pregunta con el código de varios pasos y compara:

| Paso | `tokensEntrada` | ¿Correcta? | ¿Inventó algo? | Tiempo |
| ---- | --------------- | ---------- | -------------- | ------ |
| 3 | | | | |
| 5 | | | | |
| 9 | | | | |

**Más contexto no siempre es mejor contexto.**

## 🆘 Si algo falla

| Síntoma | Causa probable |
| ------- | -------------- |
| `Could not resolve placeholder 'OPENROUTER_API_KEY'` | La variable no está definida en esa terminal. |
| `Port 8085 was already in use` | Otra aplicación usa el puerto: detenla o cambia `server.port` y la URL. |
| Respuesta `500` y en la consola `401 Unauthorized` | La clave no es válida. |
| Respuesta `500` y en la consola `429 Too Many Requests` | Límite de los modelos gratuitos: espera un poco. |
| Respuesta `500` y en la consola `NullPointerException` | Falta el campo `question`. |
| `(sin texto: repite la petición)` | El modelo no devolvió texto. Repite; borra el historial si quedó guardado. |

> Es un ejemplo didáctico. En producción faltan validaciones, manejo de errores, historial por usuario y control de acceso. No devuelvas el campo `contexto` al usuario final.
