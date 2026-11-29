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
