import java.io.IOException;
import java.net.ConnectException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Scanner;

public class InspectorHttp {

    static String significado(int codigo) {
        if (codigo >= 200 && codigo < 300) return "Éxito";
        if (codigo >= 300 && codigo < 400) return "Redirección";
        if (codigo >= 400 && codigo < 500) return "Error del cliente";
        if (codigo >= 500 && codigo < 600) return "Error del servidor";
        return "Código desconocido";
    }

    public static void main(String[] args) {
        Scanner teclado = new Scanner(System.in);
        System.out.print("Introduce una URL: ");
        String url = teclado.hasNextLine() ? teclado.nextLine().trim() : "";

        try {
            HttpClient cliente = HttpClient.newBuilder()
                    .connectTimeout(Duration.ofSeconds(4))
                    .build();

            HttpRequest peticion = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(Duration.ofSeconds(4))
                    .GET()
                    .build();

            HttpResponse<String> respuesta = cliente.send(peticion,
                    HttpResponse.BodyHandlers.ofString());

            int codigo = respuesta.statusCode();
            String cuerpo = respuesta.body();

            System.out.println("Codigo de estado: " + codigo);
            System.out.println("Significado: " + significado(codigo));
            System.out.println("Caracteres del cuerpo: " + cuerpo.length());

            if (codigo == 200) {
                Files.writeString(Path.of("pagina.html"), cuerpo, StandardCharsets.UTF_8);
            }

        } catch (IllegalArgumentException e) {
            System.err.println("URL mal escrita");
        } catch (HttpTimeoutException e) {
            System.err.println("El servidor tarda demasiado");
        } catch (ConnectException e) {
            System.err.println("No hay conexión con el servidor");
        } catch (IOException e) {
            System.err.println("Error de red o al guardar el fichero");
        } catch (InterruptedException e) {
            System.err.println("La peticion fue interrumpida");
        }
    }
}