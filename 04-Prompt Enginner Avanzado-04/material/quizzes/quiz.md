# ❓ Quiz — Prompt Engineering Avanzado

## 📝 Instrucciones

10 preguntas · 6 minutos · una sola respuesta correcta salvo que se indique.

---

**1.** ¿Qué es un prompt?

- a) El nombre del modelo de lenguaje
- b) La instrucción y la información que se le entregan al modelo
- c) Un tipo de base de datos
- d) La respuesta que devuelve el modelo

<details>
<summary>👀 Ver respuesta</summary>

**b) La instrucción y la información que se le entregan al modelo**

El prompt es la instrucción más la información que recibe el modelo.

</details>

**2.** Verdadero o falso: un prompt con rol, tarea, contexto y formato suele dar mejores resultados que un pedido vago.

<details>
<summary>👀 Ver respuesta</summary>

**Verdadero**

Estructurar el pedido reduce la ambigüedad.

</details>

**3.** Este prompt: *«Traduce al inglés: "Nos vemos mañana a las cinco."»* es un ejemplo de…

- a) Zero-shot
- b) One-shot
- c) Few-shot
- d) Ajuste fino

<details>
<summary>👀 Ver respuesta</summary>

**a) Zero-shot**

Sin ejemplos: zero-shot.

</details>

**4.** ¿Para qué sirve principalmente el ejemplo de un one-shot?

- a) Para enseñar al modelo un idioma nuevo
- b) Para fijar el formato, el tono o el criterio de la respuesta
- c) Para cambiar los parámetros del modelo
- d) Para que el modelo recuerde la conversación para siempre

<details>
<summary>👀 Ver respuesta</summary>

**b) Para fijar el formato, el tono o el criterio de la respuesta**

El ejemplo fija formato, tono o criterio.

</details>

**5.** Verdadero o falso: con un few-shot, el modelo modifica sus parámetros y recuerda los ejemplos en otras conversaciones.

<details>
<summary>👀 Ver respuesta</summary>

**Falso**

Usa los ejemplos solo como contexto de esa conversación; no cambia sus parámetros.

</details>

**6.** ¿Cuál es el mejor conjunto de ejemplos para clasificar opiniones?

- a) Cuatro opiniones positivas, escritas de cuatro formas distintas
- b) Una opinión de cada categoría, con el mismo formato, y un caso difícil
- c) Diez ejemplos largos y repetidos
- d) Ejemplos con etiquetas distintas para la misma frase

<details>
<summary>👀 Ver respuesta</summary>

**b) Una opinión de cada categoría, con el mismo formato, y un caso difícil**

Variado, equilibrado, consistente y con un caso difícil.

</details>

**7.** Empareja cada error con su efecto:

| Error | Efecto |
|---|---|
| 1. Etiquetas contradictorias | A. Respuestas con formato desordenado |
| 2. Todos los ejemplos de una sola categoría | B. Resultados inconsistentes |
| 3. Ejemplos con formatos distintos | C. El modelo tiende a responder siempre esa categoría |

<details>
<summary>👀 Ver respuesta</summary>

**1-B · 2-C · 3-A**

Cada error tiene su efecto típico.

</details>

**8.** Una clínica ficticia quiere clasificar consultas como "Urgente" o "Normal" con **reglas propias**. ¿Qué nivel conviene más?

- a) Zero-shot, porque es la tarea más común
- b) One-shot, porque solo se necesita el formato
- c) Few-shot, porque hay un criterio propio con fronteras difíciles
- d) Ninguno: no se puede hacer con prompts

<details>
<summary>👀 Ver respuesta</summary>

**c) Few-shot, porque hay un criterio propio con fronteras difíciles**

Criterio propio con fronteras difíciles → few-shot.

</details>

**9.** ¿Cuál es una limitación real del prompting con ejemplos?

- a) Los ejemplos no cuestan nada
- b) Los ejemplos ocupan espacio en la ventana de contexto y suben el costo
- c) El modelo nunca varía su respuesta
- d) Los ejemplos garantizan que no habrá alucinaciones

<details>
<summary>👀 Ver respuesta</summary>

**b) Los ejemplos ocupan espacio en la ventana de contexto y suben el costo**

Ventana de contexto y costo en tokens.

</details>

**10.** Un asistente debe responder con un manual interno de 300 páginas. ¿Cuál es el siguiente paso más adecuado?

- a) Poner todo el manual en cada prompt, sin importar el límite
- b) Usar RAG para consultar los documentos antes de responder
- c) Añadir más ejemplos zero-shot
- d) Repetir la pregunta varias veces

<details>
<summary>👀 Ver respuesta</summary>

**b) Usar RAG para consultar los documentos antes de responder**

Cuando se necesitan datos propios, el paso siguiente es RAG.

</details>
