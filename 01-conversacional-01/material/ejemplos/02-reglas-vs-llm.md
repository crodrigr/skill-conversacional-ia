# 💡 Ejemplo 02 — Reglas vs. LLM

## 🌍 Contexto

Una librería tiene un chatbot de reglas y otro con LLM. Les hacemos una pregunta inesperada.

## 🗨️ Prompt

```text
Quiero regalarle un libro a mi abuelo que ama el mar pero no sabe leer bien. ¿Qué me recomiendas?
```

## ✅ Resultado esperado (respuestas de referencia)

**🤖 Chatbot de reglas** (guion: palabras clave "libro", "precio", "horario"):

> Detecté la palabra "libro". ¿Quieres consultar el precio o el horario?

**🧠 Asistente con LLM:**

> Podrías regalarle un libro ilustrado sobre el mar o un audiolibro de aventuras marinas, que se disfrutan aunque la lectura sea difícil. También funcionan los libros de fotografía de barcos y costas.

## 🔍 Análisis

- El de reglas solo reconoce palabras que sus autores previeron.
- El LLM generó una respuesta nueva combinando lo aprendido sobre libros, el mar y accesibilidad.
- El LLM suena más útil, pero **no garantiza** que los títulos o datos sean reales: hay que verificarlos.

## 🎲 Dinámica

Votación: ¿cuál responde mejor? ¿Cuál es más fácil de controlar?

## ❓ Tres preguntas de repaso

**1.** ¿Por qué el chatbot de reglas responde algo poco útil a la pregunta sobre el abuelo?

<details>
<summary>👀 Ver respuesta</summary>

Porque solo reconoce las palabras clave que sus autores previeron («libro», «precio», «horario») y no entiende el resto de la consulta.

</details>

**2.** ¿Qué ventaja muestra el asistente con LLM en este ejemplo?

<details>
<summary>👀 Ver respuesta</summary>

Genera una respuesta nueva que combina lo aprendido sobre libros, el mar y la accesibilidad: libros ilustrados, audiolibros o libros de fotografía.

</details>

**3.** Si la respuesta del LLM suena útil, ¿por qué hay que verificarla?

<details>
<summary>👀 Ver respuesta</summary>

Porque no garantiza que los títulos o los datos sean reales: puede inventarlos.

</details>
