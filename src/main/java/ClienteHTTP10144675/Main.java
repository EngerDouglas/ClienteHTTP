package ClienteHTTP10144675;

import io.javalin.Javalin;

import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class Main {

    public static void main(String[] args) {

        Javalin app = Javalin.create(config -> {

            config.routes.get("/", ctx -> {
                try (InputStream is = Main.class.getResourceAsStream("/public/formulario.html")) {
                    String html = new String(is.readAllBytes());
                    ctx.html(html);
                } catch (Exception e) {
                    ctx.result("Error cargando formulario");
                }
            });
            config.routes.post("/envio", ctx -> {
                String matricula = ctx.formParam("matricula");
                String practica1 = ctx.formParam("practica1");
                String asignatura = ctx.formParam("asignatura");
                String Formulario = "http://localhost:7070/receptor";
                HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(Formulario))
                    .header("matricula-id", matricula)
                    .header("Content-Type",
                            "application/x-www-form-urlencoded")
                        .POST(HttpRequest.BodyPublishers.ofString("asignatura=" + asignatura + "&practica1=" + practica1
                        ))
                    .build();
                HttpClient client = HttpClient.newHttpClient();
                try {
                    HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
                    System.out.println(response.body());
                    ctx.result(response.body());
                } catch (Exception e) {
                    e.printStackTrace();
                }
            });
            config.routes.post("/receptor", ctx -> {
                String matricula = ctx.header("matricula-id");
                String asignatura = ctx.formParam("asignatura");
                String practica1 = ctx.formParam("practica1");

                System.out.println("HEADER:");
                System.out.println("matricula_id = " + matricula);
                ctx.result("Resultado:\n" + "matricula-id = " + matricula + "\n" + "asignatura = " + asignatura +"\n"+ "practica1=" + practica1
                );
            });
        });

        app.start(7070);
    }
}