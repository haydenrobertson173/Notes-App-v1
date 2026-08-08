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

public class LoginController implements HttpHandler {
    private final DB db;

    public LoginController(DB newDb) {
        this.db = newDb;
    } // EOC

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
            System.out.println("Login controller hit!");
            getUserId(exchange);
        } else {
            System.out.println("Not yet supported");
            System.out.println(method);
        }
    } // EOM

    private void getUserId(HttpExchange exchange) throws IOException {
        InputStream bodyStream = exchange.getRequestBody();
        String body = new String(bodyStream.readAllBytes());
        
        // I now have the **Gson** library that will parse json
        
        // parse json using Gson library and LoginRequest class
        Gson gson = new Gson();
        LoginRequest req = gson.fromJson(body, LoginRequest.class);
        
        System.out.println(req.username); //REMOVE
        System.out.println(req.password); //REMOVE
        
        int userId = db.userAuthenticate(req.username, req.password);

        System.out.println("userId: " + userId); //REMOVE

        // authenticate user will pass back userId and that will be 
        // sent to front end and used to load user notes on next page
        // if authentication fails, it will send back -1 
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
        
    } // EOM
    
} // LoginController