package controller;

// local package imports
import com.google.gson.Gson;
import db.DB;
import models.LoginRequest;
import models.LoginResponse;
// java package imports
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.IOException;
import java.io.OutputStream;
import java.io.InputStream;
import java.util.List;

public class RegisterController implements HttpHandler{
    private final DB db;

    public RegisterController(DB newDb) {
        this.db = newDb;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod();
        // CORS headers
        exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().add("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
        exchange.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type");

        if ("OPTIONS".equals(method)) {
            exchange.sendResponseHeaders(204, -1);
            return;
        }

        if ("POST".equals(method)) {
            System.out.println("register controller hit");
            insertUser(exchange);
        }
    } //EOM

    private void insertUser(HttpExchange exchange) throws IOException {
        String userData = new String(exchange.getRequestBody().readAllBytes());
        Gson gson = new Gson();

        LoginRequest insertReq = gson.fromJson(userData, LoginRequest.class);
        int userId = db.createUser(insertReq.username, insertReq.password);
        System.out.println(userId);

        LoginResponse response = new LoginResponse();
        if (userId < 0) {
            response.success = false;
        } else {
            response.success = true;
        }

        response.userId = userId;

        // convert loginResponse data to json
        String jsonResponse = gson.toJson(response);

        byte[] responseBytes = jsonResponse.getBytes();
        exchange.sendResponseHeaders(200, responseBytes.length);

        OutputStream os = exchange.getResponseBody();
        os.write(responseBytes);
        os.close();
    } //EOM

} // RegisterController

