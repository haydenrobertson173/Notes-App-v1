package controller;
// local package imports
import com.google.gson.Gson;
import db.DB;
import models.Note;
import models.UserID;
import models.DeleteNoteRequest;
import models.EditNoteRequest;
// java package imports
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.IOException;
import java.io.OutputStream;
import java.util.List;


public class NotesController implements HttpHandler{
    private final DB db;

    public NotesController(DB newDb) {
        this.db = newDb;
    } //EOC

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod();
        // CORS headers
        exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().add("Access-Control-Allow-Methods", "GET, POST, OPTIONS, DELETE, PUT");
        exchange.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type");

        if ("OPTIONS".equals(method)) {
            exchange.sendResponseHeaders(204, -1);
            return;
        } else if ("POST".equals(method)) {
            handleGetNotes(exchange);
        } else if ("PUT".equals(method)) {
            handleEditNote(exchange);
        } else if ("DELETE".equals(method)) {
            handleDeleteNote(exchange);
        } else {
            String response = "Method not allowed";
            exchange.sendResponseHeaders(405, response.getBytes().length);

            OutputStream os = exchange.getResponseBody();
            os.write(response.getBytes());
            os.close();
        }

    } // EOM

    private void handleGetNotes(HttpExchange exchange) throws IOException {
        
        // get list of notes from DB.java and convert to JSON to return to browser
        System.out.println("handleGetNotes reached");
        
        String userData = new String(exchange.getRequestBody().readAllBytes());
        Gson gson = new Gson();
        UserID idObj = gson.fromJson(userData, UserID.class);
        int userId = idObj.userId;

        // notes to be returned
        List<Note> notes = null;
        
        try {
            notes = db.getNotesForUser(userId);
            System.out.println("notes size: " + notes.size());
        } catch (Exception e) {
            e.printStackTrace();
        }

        String response = notesToJson(notes);

        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");

        exchange.sendResponseHeaders(200, response.getBytes().length);

        OutputStream os = exchange.getResponseBody();
        os.write(response.getBytes());
        os.close();
    } // EOM

    // helper method to turn list of Note objects into JSON
    private String notesToJson(List<Note> notes) {
        Gson gson = new Gson();
        return gson.toJson(notes);
    } // EOM

    private void handleDeleteNote(HttpExchange exchange) throws IOException {
        try {
            String request = new String(exchange.getRequestBody().readAllBytes());
            Gson gson = new Gson();
            DeleteNoteRequest delReq = gson.fromJson(request, DeleteNoteRequest.class);

            System.out.println("Deleting noteId: " + delReq.noteId);
            db.removeNote(delReq.noteId);

            exchange.sendResponseHeaders(200, 0);
            exchange.getResponseBody().close();
        } catch(Exception e) {
            e.printStackTrace();
        }
    } // EOM

    private void handleEditNote(HttpExchange exchange) throws IOException {
        String editedNote = new String(exchange.getRequestBody().readAllBytes());
        Gson gson = new Gson();
        EditNoteRequest editRequest = gson.fromJson(editedNote, EditNoteRequest.class);
        System.out.println(editRequest.userId + " " + editRequest.id + " " + editRequest.title + " " + editRequest.body);
        
        db.editNote(editRequest.title, editRequest.body, editRequest.userId, editRequest.id);

        exchange.sendResponseHeaders(200, 0);
        exchange.getResponseBody().close();
    }
    
} // NotesController