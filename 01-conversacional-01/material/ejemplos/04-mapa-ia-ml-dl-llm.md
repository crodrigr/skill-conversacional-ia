# 💡 Ejemplo 04 — El mapa IA, ML, DL y LLM

## 🌍 Contexto

Se usan estas palabras como si fueran lo mismo. No lo son: son conjuntos anidados.

## 🧠 Concepto

```text
IA ⊃ Machine Learning ⊃ Deep Learning ⊃ LLM
```

## 🧭 Explicación paso a paso

| Nivel | Idea | Ejemplo cotidiano |
|---|---|---|
| IA | Máquinas que realizan tareas "inteligentes" | Un programa que juega ajedrez con reglas |
| Machine Learning | Aprende patrones de ejemplos | Filtro de spam que aprende de correos marcados |
| Deep Learning | ML con redes neuronales de muchas capas | Reconocer rostros en fotos |
| LLM | Deep Learning para lenguaje | Un asistente que escribe y resume textos |

**Programación tradicional vs. ML**

- Tradicional: tú escribes las reglas → el programa da resultados.
- ML: tú das ejemplos y resultados → el sistema deduce las reglas.

**Un ejemplo de "aprender patrones"**

Si el modelo lee *bailando*, *bailó*, *bailador*… puede deducir que todas están emparentadas con **bailar**, sin que nadie le haya escrito esa regla. Después de entrenar, suele hacer falta un **ajuste** (*fine-tuning*) para orientarlo a una tarea concreta.

## 🎲 Dinámica: Adivina la siguiente palabra

Completa: *"Voy a la panadería a comprar…"*

Posibles respuestas probables: *pan*, *medialunas*, *galletas*. Es poco probable: *neumáticos*.

## ✅ Resultado esperado

Un LLM hace esto mismo a gran escala: calcula qué token es **más probable** que siga, según los patrones que vio al entrenarse. No "consulta una enciclopedia".

## ❓ Tres preguntas de repaso

**1.** ¿Cómo se relacionan IA, Machine Learning, Deep Learning y LLM?

<details>
<summary>👀 Ver respuesta</summary>

Son conjuntos anidados: IA ⊃ Machine Learning ⊃ Deep Learning ⊃ LLM.

</details>

**2.** ¿En qué se diferencia la programación tradicional del Machine Learning?

<details>
<summary>👀 Ver respuesta</summary>

En la tradicional, la persona escribe las reglas y el programa da resultados. En Machine Learning se dan ejemplos y resultados, y el sistema deduce las reglas.

</details>

**3.** Al completar «Voy a la panadería a comprar…», ¿cómo elige un LLM la palabra?

<details>
<summary>👀 Ver respuesta</summary>

Calcula qué token es **más probable** según los patrones vistos en el entrenamiento (por ejemplo, «pan»). No consulta una enciclopedia.

</details>
