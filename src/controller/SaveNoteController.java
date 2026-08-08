package controller;
// local package imports
import com.google.gson.Gson;
import db.DB;
import models.Note;
import models.UserID;
import models.NewNoteRequest;
// java package imports
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.IOException;
import java.io.OutputStream;
import java.util.List;

public class SaveNoteController implements HttpHandler {
    private final DB db;

    // constructor
    public SaveNoteController(DB newDb) {
        this.db = newDb;
    } // EOC

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod();

        exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().add("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
        exchange.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type");

        if ("OPTIONS".equals(method)) {
            exchange.sendResponseHeaders(204, -1);
            return;
        } else if ("POST".equals(method)) {
            handleSaveNote(exchange);
        } 
    }

    private void handleSaveNote(HttpExchange exchange) throws IOException {
        System.out.println("save note controller hit");

        // get note data and create newNoteRequest obj
        String noteData = new String(exchange.getRequestBody().readAllBytes());
        Gson gson = new Gson();
        NewNoteRequest newNote = gson.fromJson(noteData, NewNoteRequest.class);
        System.out.println(newNote.userId + " " + newNote.title + " " + newNote.body); 
        
        // insert Note into db
        db.insertNote(newNote.title, newNote.body, newNote.userId);

        // first note now saves and the renders on notes display page

    } // EOM

}