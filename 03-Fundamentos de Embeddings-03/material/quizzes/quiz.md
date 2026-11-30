# ❓ Quiz — Fundamentos de Embeddings

## 📝 Instrucciones

10 preguntas · 6 minutos · una sola respuesta correcta salvo que se indique.

---

**1.** ¿Qué es un embedding?

- a) Una traducción de un texto a otro idioma
- b) Un vector que representa el significado de un texto
- c) Un programa que corrige la ortografía
- d) Un tipo de base de datos

<details>
<summary>👀 Ver respuesta</summary>

**b) Un vector que representa el significado de un texto**

Un embedding es un vector que representa significado.

</details>

**2.** Verdadero o falso: los embeddings convierten el texto en números para que una máquina pueda compararlo.

<details>
<summary>👀 Ver respuesta</summary>

**Verdadero**

Las máquinas calculan con números.

</details>

**3.** Dos vectores que están **cerca** en el espacio vectorial significan que…

- a) Tienen las mismas letras
- b) Sus textos tienen significados parecidos
- c) Fueron escritos el mismo día
- d) Tienen el mismo largo

<details>
<summary>👀 Ver respuesta</summary>

**b) Sus textos tienen significados parecidos**

Cerca = significado parecido.

</details>

**4.** ¿Cómo aprende un modelo dónde ubicar las palabras?

- a) Alguien escribe a mano las coordenadas de cada palabra
- b) Las palabras que aparecen en contextos parecidos reciben vectores cercanos
- c) Copia las definiciones de un diccionario
- d) Ordena las palabras alfabéticamente

<details>
<summary>👀 Ver respuesta</summary>

**b) Las palabras que aparecen en contextos parecidos reciben vectores cercanos**

Contextos parecidos → vectores cercanos.

</details>

**5.** Un usuario escribe "insomnio" y el sistema encuentra "consejos para dormir mejor". ¿Qué tipo de búsqueda es?

- a) Por palabras exactas
- b) Por significado
- c) Por orden alfabético
- d) Por fecha

<details>
<summary>👀 Ver respuesta</summary>

**b) Por significado**

Compara significado, no palabras.

</details>

**6.** La analogía *rey − hombre + mujer ≈ reina* muestra que el espacio guarda relaciones. ¿Qué advertencia es correcta?

- a) Siempre da el resultado exacto
- b) Es aproximada y puede reflejar sesgos del texto de entrenamiento
- c) Solo funciona en inglés
- d) Reemplaza la revisión humana

<details>
<summary>👀 Ver respuesta</summary>

**b) Es aproximada y puede reflejar sesgos del texto de entrenamiento**

Es aproximada y hereda sesgos.

</details>

**7.** Con Word2Vec o GloVe, ¿cuántos vectores tiene la palabra "banco"?

- a) Uno por cada sentido
- b) Uno por cada frase en que aparece
- c) Uno solo, igual en todas las frases
- d) Ninguno

<details>
<summary>👀 Ver respuesta</summary>

**c) Uno solo, igual en todas las frases**

Los estáticos dan un vector fijo por palabra.

</details>

**8.** Con BERT o GPT, el vector de "banco" en *"me senté en el banco del parque"* y en *"fui al banco a retirar dinero"*…

- a) Es exactamente el mismo
- b) Es distinto, porque depende del contexto
- c) No existe
- d) Es siempre cero

<details>
<summary>👀 Ver respuesta</summary>

**b) Es distinto, porque depende del contexto**

Los contextuales cambian según la frase.

</details>

**9.** Una empresa quiere que su asistente encuentre párrafos de sus manuales aunque la consulta use otras palabras. ¿Qué conviene?

- a) Un embedding estático de palabras sueltas
- b) Un modelo de embeddings de texto contextuales
- c) Un buscador de letras exactas
- d) Ninguno

<details>
<summary>👀 Ver respuesta</summary>

**b) Un modelo de embeddings de texto contextuales**

Se trabaja con frases y se necesita contexto.

</details>

**10.** Si guardas los vectores de tus documentos y buscas el más cercano a una pregunta, ¿qué puedes lograr?

- a) Que un sistema responda usando conocimiento propio
- b) Eliminar los sesgos por completo
- c) Que el sistema no necesite datos
- d) Traducir los documentos

<details>
<summary>👀 Ver respuesta</summary>

**a) Que un sistema responda usando conocimiento propio**

Es la base de las bases vectoriales y RAG.

</details>
