# 🤖 Guía paso a paso — Asistente RAG con n8n

Vas a construir en **n8n** un asistente que responde preguntas usando **tus propios documentos** (PDF, texto…). Son dos flujos en un mismo lienzo:

| Flujo | Qué hace | Nodo de entrada |
|---|---|---|
| 📥 **Alimentar** la base de datos | Lee un archivo, lo parte en trozos y guarda sus vectores | `On form submission` |
| 💬 **Consumir** la base de datos | Un agente de IA busca en esos vectores y responde | `When chat message received` |

| Parte | Construyes | Dónde guardas los vectores |
|---|---|---|
| 1 | Carga de documentos | Simple Vector Store (memoria) |
| 2 | Chat con agente de IA | Simple Vector Store (memoria) |
| 3 | Versión persistente | Postgres (Neon) con pgvector |

## ✅ Requisitos

- n8n funcionando (ver la guía de instalación del curso).
- Una cuenta de OpenAI con credencial creada en n8n (*Credentials*). Sirve para los **embeddings** y para el **modelo de chat**.
- Un PDF o archivo de texto de prueba.

> 💡 En n8n, los nodos **Simple Vector Store**, **Embeddings** y **Data Loader** se conectan por los puntos de **abajo** del nodo principal (conexiones de IA, líneas punteadas).

---

## 📥 Parte 1 — Cargar documentos

### Paso 1 — Crea el flujo de carga

Agrega `On form submission` (formulario para subir el archivo) y conéctalo a un nodo `Simple Vector Store`. Verás que le faltan dos conexiones: **Embedding** y **Document**.

![Flujo inicial con el formulario y el Simple Vector Store](imagenes/paso-06.png)

### Paso 2 — Configura el Simple Vector Store

Ajusta estos cuatro campos:

- **Operation Mode**: `Insert Documents` (insertar).
- **Memory Key**: `vector_store_key` (el nombre del "cajón" donde se guarda; lo reutilizarás al consultar).
- **Embedding Batch Size**: `250`.
- **Clear Store**: apagado, para no borrar lo cargado antes.

![Parámetros del Simple Vector Store](imagenes/paso-07.png)

> ⚠️ Este almacén vive en la **memoria** de n8n. Si reinicias n8n, los datos se pierden.

### Paso 3 — Agrega los Embeddings

Conecta un nodo `Embeddings OpenAI` a la entrada **Embedding**. Convierte cada trozo de texto en un vector.

![Embeddings OpenAI conectado al Simple Vector Store](imagenes/paso-08.png)

Elige tu credencial de OpenAI y el modelo `text-embedding-3-small` (barato y suficiente para empezar).

![Selección del modelo de embeddings](imagenes/paso-09.png)

### Paso 4 — Agrega el Default Data Loader

Conéctalo a la entrada **Document**. Es quien toma el archivo que llegó por el formulario y lo convierte en documentos. Configúralo así:

- **Type of Data**: `Binary` (es un archivo).
- **Mode**: `Load All Input Data`.
- **Data Format**: `Automatically Detect by Mime Type`.
- **Text Splitting**: `Custom` (para elegir tú cómo se parte el texto).

![Configuración del Default Data Loader](imagenes/paso-10.png)

Resultado: el loader queda enlazado al Vector Store y tiene libre la entrada **Text Splitter**.

![Default Data Loader conectado](imagenes/paso-11.png)

### Paso 5 — Elige el divisor de texto

Pulsa **+** bajo *Text Splitter* y elige `Recursive Character Text Splitter` (el recomendado para la mayoría de casos).

![Lista de Text Splitters](imagenes/paso-12.png)

### Paso 6 — Define el tamaño de los trozos

- **Chunk Size** (`1000`): caracteres por trozo.
- **Chunk Overlap** (`250`): caracteres que se **repiten** entre un trozo y el siguiente, para no cortar una idea por la mitad.

![Chunk size y chunk overlap](imagenes/paso-13.png)

El solapamiento hace que el final de un trozo sea también el comienzo del siguiente:

![El solapamiento entre trozos](imagenes/paso-14.png)

Así queda el flujo de carga completo:

![Flujo de carga completo](imagenes/paso-15.png)

### Paso 7 — Ejecuta y sube un documento

Pulsa **Execute workflow**, se abre el formulario: selecciona tu archivo y envíalo. Los nodos se marcan en verde y el Vector Store muestra cuántos fragmentos guardó.

![Selección del archivo en el formulario](imagenes/paso-16.png)

---

## 💬 Parte 2 — Consultar con un agente de IA

### Paso 8 — Crea el disparador del chat

Agrega `When chat message received`. Con **Open chat** podrás escribirle al asistente.

![Nodo When chat message received](imagenes/paso-17.png)

### Paso 9 — Agrega el AI Agent

Conéctalo al chat. Tiene tres entradas: **Chat Model** (obligatoria), **Memory** y **Tool**.

![AI Agent con sus tres entradas](imagenes/paso-18.png)

### Paso 10 — Dale un modelo y una memoria

- **Chat Model**: `OpenAI Chat Model`.
- **Memory**: `Simple Memory`, para que recuerde la conversación.

![Chat Model y Simple Memory conectados](imagenes/paso-19.png)

En el modelo, elige tu credencial y `gpt-4.1-mini`:

![Configuración del modelo de chat](imagenes/paso-21.png)

Para la memoria, pulsa **+** en *Memory* y escoge `Simple Memory` (no necesita credenciales):

![Lista de memorias](imagenes/paso-22.png)

Déjala con la sesión del chat y `Context Window Length` = `10` (recuerda las últimas 10 interacciones):

![Configuración de Simple Memory](imagenes/paso-23.png)

### Paso 11 — Conecta la base de vectores como herramienta

Pulsa **+** en *Tool*, busca `vector` y elige `Simple Vector Store`.

![Buscar Simple Vector Store como herramienta](imagenes/paso-24.png)

Configúralo para **leer**:

- **Operation Mode**: `Retrieve Documents (As Tool for AI Agent)`.
- **Description**: explica cuándo usarla, p. ej. *"Aquí puedes tomar los documentos cargados como base de información"*.
- **Memory Key**: la misma, `vector_store_key`.
- **Limit**: `4` (trozos que trae por consulta).
- **Include Metadata**: activado.

![Simple Vector Store como herramienta](imagenes/paso-25.png)

### Paso 12 — Reutiliza los mismos embeddings

Enlaza el `Embeddings OpenAI` **que ya creaste** con la entrada *Embedding* de esta herramienta. Debe ser el **mismo modelo** que usaste al cargar; si no, las búsquedas no coincidirán.

![Mismo nodo de embeddings para carga y consulta](imagenes/paso-26.png)

### Paso 13 — Escribe las reglas del agente

En el AI Agent, abre **Options → System Message** y define su rol. Una versión corta:

![Mensaje de sistema sencillo](imagenes/paso-20.png)

Una versión completa (rol, capacidades, comportamiento y ejemplo) da respuestas más precisas. Fíjate que usa modo **Expression** y que, si no hay información, responde *"No puedo encontrar la respuesta en los recursos disponibles"*:

![Mensaje de sistema detallado](imagenes/paso-29.png)

### Paso 14 — Prueba en el chat

Pulsa **Open chat** y haz preguntas sobre tu documento. Comprueba también que no invente: pregunta algo que **no** esté en el archivo.

![Mensaje de sistema aplicado al agente](imagenes/paso-28.png)

Así se ve el lienzo completo en las dos zonas:

![Flujo completo con Simple Vector Store](imagenes/paso-30.png)

---

## 🗄️ Parte 3 — Guardar los vectores en Postgres (Neon)

El Simple Vector Store se borra al reiniciar. Para que los datos **persistan**, usa Postgres con pgvector. El cambio está solo en dos puntos del flujo:

![Los tres cambios en el flujo](imagenes/paso-31.png)

1. Reemplazas el Vector Store de **carga**.
2. Cambias la herramienta de **consulta** por *Vector Store Question Answer Tool*.
3. Reemplazas el Vector Store de **consulta** por Postgres.

### Paso 15 — Crea la base en Neon

En [neon.com](https://neon.com/) crea una cuenta gratuita y un proyecto (por ejemplo `campus-dev`) con **Postgres database** activado.

![Crear el proyecto en Neon](imagenes/paso-33.png)

Pulsa **Go to project**:

![Proyecto creado](imagenes/paso-34.png)

### Paso 16 — Obtén los datos de conexión

En el panel entra a **Postgres database**:

![Panel del proyecto: Postgres database](imagenes/paso-37.png)

Ve a **Computes** y pulsa **Connect**:

![Pantalla Computes con el botón Connect](imagenes/paso-38.png)

Se muestra una cadena `postgresql://usuario:contraseña@host/base?sslmode=require`. De ahí sacas **Host**, **Database**, **User** y **Password**.

> 🔒 **La contraseña es privada.** Nunca la pegues en la guía, en un repositorio ni en capturas. Guárdala solo en las credenciales de n8n.

### Paso 17 — Reemplaza el Vector Store de carga

Desactiva el `Simple Vector Store` y, desde `On form submission`, busca `postgres` → **Postgres PGVector Store**.

![Buscar Postgres PGVector Store](imagenes/paso-40.png)

Configúralo:

- **Credential**: la de Neon (se crea en el paso siguiente).
- **Operation Mode**: `Insert Documents`.
- **Table Name**: `n8n_vectors` (n8n la crea sola).
- **Embedding Batch Size**: `200`.

![Parámetros del Postgres PGVector Store](imagenes/paso-41.png)

> 💡 Si n8n se queja de que falta la extensión, ejecuta `CREATE EXTENSION IF NOT EXISTS vector;` en el *SQL Editor* de Neon.

### Paso 18 — Crea la credencial de Postgres

Pulsa el lápiz junto a *Credential* y completa **Host**, **Database**, **User** y **Password** con los datos de Neon. Guarda.

![Credencial de Postgres](imagenes/paso-42.png)

### Paso 19 — Reconecta Embeddings y Data Loader

El nodo nuevo necesita las mismas conexiones: `Default Data Loader` en **Document** y `Embeddings OpenAI` en **Embedding**. Ejecuta el flujo y sube otra vez el documento.

![Postgres PGVector Store con sus conexiones](imagenes/paso-43.png)

### Paso 20 — Cambia la herramienta de consulta

Quita el Vector Store de la herramienta y agrega `Vector Store Question Answer Tool`:

![Buscar Vector Store Question Answer Tool](imagenes/paso-44.png)

Escribe su descripción (cuándo debe usarla) y deja `Limit` en `4`:

![Descripción de la herramienta](imagenes/paso-45.png)

### Paso 21 — Conecta Postgres a la herramienta

Agrega un `Postgres PGVector Store` en la entrada **Vector Store** de la herramienta:

![Herramienta con su Postgres PGVector Store](imagenes/paso-47.png)

Configúralo con la **misma credencial** y la misma tabla `n8n_vectors`, y modo `Retrieve Documents (As Vector Store for Chain/Tool)`:

![Parámetros de lectura en Postgres](imagenes/paso-48.png)

Conecta de nuevo el `Embeddings OpenAI` a su entrada *Embedding*:

![Embeddings conectado al Postgres de consulta](imagenes/paso-49.png)

### Paso 22 — Agrega el modelo de la herramienta

La herramienta necesita su **propio** modelo en la entrada **Model**: otro `OpenAI Chat Model`.

![Segundo modelo de chat para la herramienta](imagenes/paso-50.png)

Elige tu credencial y `gpt-4.1-mini`.

### Paso 23 — Pruébalo

Abre el chat y pregunta por el documento. Ahora reinicia n8n y vuelve a preguntar: la respuesta **sigue funcionando**, porque los vectores están en Postgres.

---

## ✅ Lista de comprobación

- [ ] El formulario carga el archivo y el Vector Store muestra los fragmentos guardados.
- [ ] Carga y consulta usan **el mismo modelo de embeddings**.
- [ ] El agente responde con datos de tu documento.
- [ ] Ante algo que no está en el documento, responde que no encuentra la información.
- [ ] Tras reiniciar n8n, los datos siguen disponibles (Parte 3).

## 🧩 Resumen de la arquitectura

```
Archivo → Formulario → Data Loader → Text Splitter → Embeddings → Vector Store
                                                                       │
Pregunta → Chat → AI Agent (Modelo + Memoria + Herramienta) ───────────┘ consulta
```
