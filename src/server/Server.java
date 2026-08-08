package server;
import com.sun.net.httpserver.HttpServer;
import controller.*;
import db.DB;

import java.io.IOException;
import java.net.InetSocketAddress;

public class Server {
    public static void main(String[] args) throws IOException {
        // instatiate httpserver on port 8000
        HttpServer server = HttpServer.create(new InetSocketAddress(8000), 0);

        // instatiate db connection
        DB db = new DB();

        // if db doesnt exist, create it
        db.initDatabase();

        NotesController notesController = new NotesController(db);
        LoginController loginController = new LoginController(db);
        RegisterController registerController = new RegisterController(db);
        SaveNoteController newNoteController = new SaveNoteController(db);
        
        server.createContext("/notes", notesController);
        server.createContext("/login", loginController);
        server.createContext("/register", registerController);
        server.createContext("/create", newNoteController);
        server.setExecutor(null);
        server.start();

        System.out.println("Server running on port http://localhost:8000");
    }
    

}