import db.DB;
import java.util.*;
import models.Note;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class DBTest {

    public static void main (String[] args) {
        DB db = new DB();
        String username = "testuser1";
        String password = "password123";
/*
        try {
            username = "testuser1";
            password = "password123";

            int newUserId = db.createUser(username, password);
            System.out.println("createUser returned: " + newUserId);

            int duplicateResult = db.createUser(username, password);
            System.out.println("duplicateResult returned: " + duplicateResult);

            int authId = db.userAuthenticate(username, password);
            System.out.println("authId returned: " + authId);

            int wrongAuth = db.userAuthenticate(username, "wrongpass");
            System.out.println("wrongAuth returned: " + wrongAuth);


        } catch (RuntimeException e) {
            System.err.println("Test failed with exception");
            e.printStackTrace();
        }

        try {
            db.insertNote("Hello", "I had a great workout at the gym.  Ready to go home and eat and shower.", db.userAuthenticate(username, password));
            db.insertNote("Goodbye", "I had a awesome workout at the gym.  Ready to go eat and go home and shower.", db.userAuthenticate(username, password));
            db.insertNote("Bonjour", "I had a okay workout at the gym.  Ready to go and eat.", db.userAuthenticate(username, password));


        } catch (RuntimeException e) {
            System.err.println("insert notes failed with exception");
            e.printStackTrace();
        }*/

        List<Note> notes = db.getNotesForUser(db.userAuthenticate(username, password));
        for (Note note : notes) {
            System.out.println(note.getTitle());
        }

        System.out.println(db.userAuthenticate(username, password));


    }
}