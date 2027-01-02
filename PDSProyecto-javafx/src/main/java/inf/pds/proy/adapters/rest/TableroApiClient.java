package inf.pds.proy.adapters.rest;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import inf.pds.proy.model.TableroModel;
import inf.pds.proy.model.TipoTarjeta;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;

public class TableroApiClient {

    record CrearTarjetaTareaRequest(
        String nombre, 
        String etiquetaNombre, 
        String etiquetaColor, 
        LocalDate fechaLimite, 
        Long responsable, 
        TipoTarjeta tipoTarjeta,
        String descripcion
    ) {}
    
    record PropietarioRequest(
        String email
    ) {}

    record CrearTableroRequest(
        String nombre,
        PropietarioRequest propietario
    ) {}

    record SolicitudAcceso(String url, String email) {}
    
    public record RespuestaAcceso(Long tableroId, boolean yaEraMiembro) {}

    private static final String TABLEROS_URL = "http://localhost:8080/api/tableros";

    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;

    public TableroApiClient() {
        this.httpClient = HttpClient.newHttpClient();
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModules(new JavaTimeModule());
    }

    public TableroModel crearTablero(String nombre, String email) throws IOException, InterruptedException{ 
        CrearTableroRequest datos = new CrearTableroRequest(nombre, new PropietarioRequest(email));

        HttpResponse<String> response = post("", datos);

        if (response.statusCode() == 404) {
            throw new IllegalArgumentException(
                "No se encontró el usuario propietario del tablero"
            );
        }

        if (response.statusCode() != 200) {
            throw new IllegalStateException(
                "No se pudo crear el tablero: " + response.statusCode()
            );
        }

        return objectMapper.readValue(response.body(), TableroModel.class);
    }

    public RespuestaAcceso accederTableroCompartido(String url, String email) throws IOException, InterruptedException { 
        SolicitudAcceso datos = new SolicitudAcceso(url, email);

        HttpResponse<String> respuesta = post("/compartidos/acceso", datos);
        
        if (respuesta.statusCode() == 404) { 
            throw new IllegalArgumentException(
                "No se encontró el tablero o el usuario."
            );
        }

        if (respuesta.statusCode() != 200) {
            throw new IllegalStateException(
                "No se pudo acceder al tablero: " + respuesta.statusCode()
            );
        }

        return objectMapper.readValue(respuesta.body(), RespuestaAcceso.class);
     }

    public List<TableroModel> obtenerTableros() {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(TABLEROS_URL))
                .GET()
                .build();

        try{
            HttpResponse<String> response = httpClient.send(
                request,
                HttpResponse.BodyHandlers.ofString()
            );

            if(response.statusCode() != 200){
                throw new IllegalStateException("Error al obtener los tableros: " + response.statusCode());
            }

            return objectMapper.readValue(
                response.body(),
                new TypeReference<List<TableroModel>>() {}
            );

        }catch(IOException e){
            throw new IllegalStateException("No se pudo contactar con el backend", e);
        }catch(InterruptedException e){
            throw new IllegalStateException("La llamada al backend fue interrumpida", e);
        }

    }

    public TableroModel obtenerTableroById(Long tableroId) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(TABLEROS_URL + "/" + tableroId))
                .GET()
                .build();

        HttpResponse<String> respuesta = httpClient.send(
                request, HttpResponse.BodyHandlers.ofString());

        if (respuesta.statusCode() == 404) {
            throw new IllegalArgumentException("No se encontró el tablero.");
        }

        if (respuesta.statusCode() != 200) {
            throw new IllegalStateException(
                "Error al obtener el tablero: " + respuesta.statusCode()
            );
        }

        return objectMapper.readValue(respuesta.body(), TableroModel.class);
    }

    public List<TableroModel> obtenerTablerosByEmail(String email) throws IOException, InterruptedException{
        String correo = URLEncoder.encode(email, StandardCharsets.UTF_8);
        System.out.println(TABLEROS_URL + "/" + correo.strip());
        HttpRequest request = HttpRequest.newBuilder().uri(URI.create(TABLEROS_URL + "/email?email=" + correo.strip()))
                                .GET()
                                .build();
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
    
        if(response.statusCode() != 200){
            throw new IllegalStateException("Error al obtener los tableros por email: " + response.statusCode());
        }

        return objectMapper.readValue(response.body(), new TypeReference<List<TableroModel>>() {});

    }

    public void crearTarjetaTarea(Long tableroId, Long listaId, String nombre, String etiquetaNombre, String etiquetaColor, LocalDate fechaLimite, Long responsableId, String descripcion) throws IOException, InterruptedException{
        // POST /api/tableros/{tableroId}/listas/{listaId}/tarjeta

        CrearTarjetaTareaRequest datos = new CrearTarjetaTareaRequest(nombre, etiquetaNombre, etiquetaColor, fechaLimite, responsableId, TipoTarjeta.Tarea, descripcion);
        
        HttpResponse<String> response = post("/" + tableroId + "/listas/" + listaId + "/tarjeta", datos);

        if(response.statusCode() != 200){
            throw new IllegalStateException("Error al crear la tarjeta: " + response.statusCode());
        }

    }

    private HttpResponse<String> post(String ruta, Object body) throws IOException, InterruptedException{

        HttpRequest request = HttpRequest.newBuilder()
                                .uri(URI.create(TABLEROS_URL + ruta))
                                .header("Content-Type", "application/json")
                                .POST(HttpRequest.BodyPublishers.ofString(objectMapper.writeValueAsString(body)))
                                .build();

        return httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        
    }
}
