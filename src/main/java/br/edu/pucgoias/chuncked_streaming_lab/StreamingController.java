package br.edu.pucgoias.chuncked_streaming_lab;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import java.io.BufferedWriter;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;

@RestController

@RequestMapping("/api/stream")

public class StreamingController {



    @GetMapping(value = "/registros", produces = "application/x-ndjson")

    public ResponseEntity<StreamingResponseBody> streamRegistros() {



        StreamingResponseBody body = outputStream -> {

            // TODO: implementar o loop de 5.000 registros

            // Dica: use BufferedWriter + writer.flush() após cada linha

        };



        return ResponseEntity.ok()

                .header("X-Accel-Buffering", "no")

                .contentType(MediaType.parseMediaType("application/x-ndjson"))

                .body(body);

    }

    @GetMapping(value = "/texto", produces = "text/plain; charset=utf-8")
    public ResponseEntity<StreamingResponseBody> streamTexto(
            @RequestParam(value = "prompt",
                    required = false,
                    defaultValue = "O streaming de dados permite a transmissão progressiva de informacoes sem buffering total na memoria do servidor.") String prompt) {

        StreamingResponseBody body = outputStream -> {
            // Usa BufferedWriter com UTF-8 para garantir a acentuação correta
            try (BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(outputStream, StandardCharsets.UTF_8))) {

                // Divide o texto em um array de palavras separadas por espaço
                String[] palavras = prompt.split(" ");

                for (int i = 0; i < palavras.length; i++) {
                    writer.write(palavras[i]);

                    // Adiciona o espaço de volta, exceto na última palavra
                    if (i < palavras.length - 1) {
                        writer.write(" ");
                    }

                    // O flush() é OBRIGATÓRIO para enviar o pedaço (chunk) imediatamente ao cliente
                    writer.flush();

                    // Pausa a thread por 100ms para simular o delay do LLM
                    try {
                        Thread.sleep(100);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                }
            }
        };

        return ResponseEntity.ok()
                .header("X-Accel-Buffering", "no") // Evita que proxies como Nginx façam buffer
                .header("Cache-Control", "no-cache") // Evita cache no navegador
                .contentType(MediaType.parseMediaType("text/plain; charset=utf-8"))
                .body(body);
    }

}