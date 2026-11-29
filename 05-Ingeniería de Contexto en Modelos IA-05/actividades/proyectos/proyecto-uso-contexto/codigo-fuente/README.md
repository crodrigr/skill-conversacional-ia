# Ejemplo: ingeniería de contexto con Spring Boot y OpenRouter

Asistente académico de un LMS ficticio, práctica del módulo de Ingeniería de Contexto. Todo está en un controlador.

- Construcción paso a paso: [guia-paso-a-paso.md](guia-paso-a-paso.md)

## Ejecutar

```bash
export OPENROUTER_API_KEY="tu-clave"
mvn spring-boot:run
```

```bash
curl -s -X POST http://localhost:8085/api/ai/ask \
  -H "Content-Type: application/json" \
  -d '{"question":"¿Por qué mi nota final es 3.8?"}'
```

| Petición | Para qué sirve |
| -------- | -------------- |
| `POST /api/ai/ask` con `question` | Preguntar al asistente. |
| El mismo, con `"seleccionar":"no"` | Enviar todos los datos, para comparar. |
| `DELETE /api/ai/historial` | Empezar una conversación nueva. |

La respuesta incluye `respuesta`, `modelo`, `tokensEntrada` y `contexto` (lo que vio el modelo).
