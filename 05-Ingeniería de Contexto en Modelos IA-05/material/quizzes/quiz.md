# ❓ Quiz — Ingeniería de Contexto en Modelos IA

## 📝 Instrucciones

10 preguntas · 6 minutos · una sola respuesta correcta salvo que se indique.

---

**1.** ¿Qué es el **contexto** de un modelo de IA?

- a) El idioma en que fue entrenado
- b) Todo lo que el modelo recibe y "ve" antes de generar su respuesta
- c) Solo la pregunta del usuario
- d) El nombre del modelo

<details>
<summary>👀 Ver respuesta</summary>

**b) Todo lo que el modelo recibe y "ve" antes de generar su respuesta**

El contexto es todo lo que el modelo recibe al responder.

</details>

**2.** ¿Cuál es la relación entre el prompt engineering y la ingeniería de contexto?

- a) Son lo mismo
- b) La ingeniería de contexto reemplaza por completo al prompt engineering
- c) El prompt engineering es una parte de la ingeniería de contexto
- d) No tienen relación

<details>
<summary>👀 Ver respuesta</summary>

**c) El prompt engineering es una parte de la ingeniería de contexto**

El prompt engineering queda incluido en la ingeniería de contexto.

</details>

**3.** ¿Qué es un **token**?

- a) Una contraseña del modelo
- b) Un fragmento de texto que el modelo procesa: una palabra, parte de ella o un signo
- c) Un tipo de memoria permanente
- d) Un documento completo

<details>
<summary>👀 Ver respuesta</summary>

**b) Un fragmento de texto que el modelo procesa: una palabra, parte de ella o un signo**

Un token es un fragmento de texto, no siempre una palabra.

</details>

**4.** Verdadero o falso: enviar siempre la mayor cantidad posible de información garantiza mejores respuestas.

<details>
<summary>👀 Ver respuesta</summary>

**Falso**

Más información sube costo y ruido; importa la relevancia.

</details>

**5.** ¿Para qué sirve un **modelo de embedding** al armar el contexto?

- a) Para traducir la respuesta
- b) Para convertir la pregunta y los fragmentos en vectores y elegir los más cercanos
- c) Para borrar el historial
- d) Para aumentar la ventana de contexto

<details>
<summary>👀 Ver respuesta</summary>

**b) Para convertir la pregunta y los fragmentos en vectores y elegir los más cercanos**

Convierte textos en vectores comparables para elegir los más cercanos.

</details>

**6.** Empareja cada elemento del contexto con su ejemplo:

| Elemento | Ejemplo |
|---|---|
| 1. Instrucciones del sistema | A. «Fase actual: definir criterios» |
| 2. Historial | B. «No modifiques notas» |
| 3. Datos externos | C. Los mensajes anteriores de la charla |
| 4. Estado de la tarea | D. Las notas y pesos recuperados del curso |

<details>
<summary>👀 Ver respuesta</summary>

**1-B · 2-C · 3-D · 4-A**

Cada elemento con su ejemplo.

</details>

**7.** Una conversación tiene 20 mensajes y casi no cabe en la ventana. ¿Qué técnica conviene?

- a) Borrar la pregunta actual
- b) Comprimir: resumir el historial conservando lo importante
- c) Enviar el historial dos veces
- d) Cambiar de modelo sin revisar nada

<details>
<summary>👀 Ver respuesta</summary>

**b) Comprimir: resumir el historial conservando lo importante**

Comprimir = resumir lo extenso sin perder lo importante.

</details>

**8.** El usuario pregunta cómo crear un curso y existe un manual de 120 páginas. ¿Qué técnica aplicas?

- a) Enviar el manual completo
- b) Seleccionar solo la sección sobre crear cursos
- c) Ignorar el manual
- d) Pedir al usuario que lo lea

<details>
<summary>👀 Ver respuesta</summary>

**b) Seleccionar solo la sección sobre crear cursos**

Seleccionar solo la sección relevante.

</details>

**9.** Dos documentos recuperados dan plazos distintos para la misma devolución. ¿Qué problema de contexto es?

- a) Contexto insuficiente
- b) Contexto contradictorio
- c) Herramienta mal descrita
- d) Contexto sin formato

<details>
<summary>👀 Ver respuesta</summary>

**b) Contexto contradictorio**

Datos que se oponen generan respuestas inconsistentes.

</details>

**10.** Una respuesta indica: «según el Reglamento académico, sección 4.2». ¿Qué principio se cumple?

- a) Trazabilidad
- b) Compresión
- c) Aislamiento
- d) Ampliación de la consulta

<details>
<summary>👀 Ver respuesta</summary>

**a) Trazabilidad**

Poder indicar de dónde viene la información es trazabilidad.

</details>
