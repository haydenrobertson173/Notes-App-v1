package db;
import java.sql.*;
import java.util.Collections;
import java.util.ArrayList;
import java.util.List;
import java.io.File;
import models.Note;
import org.mindrot.jbcrypt.BCrypt;

public class DB {
    
        private static final String DB_URL = "jdbc:sqlite:data/notes.db";

        private Connection connect() throws SQLException {
            return DriverManager.getConnection(DB_URL);
        } // EOM

        public void initDatabase() {
            File dataFolder = new File("data");

            if(!dataFolder.exists()) {
                dataFolder.mkdirs();
            }

            String createUserTable = """
                CREATE TABLE IF NOT EXISTS users (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                username TEXT NOT NULL UNIQUE,
                password_hash TEXT NOT NULL,
                created_at TEXT NOT NULL DEFAULT (datetime('now'))
                );
                """;

            String createNotesTable = """
                CREATE TABLE IF NOT EXISTS notes (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                user_id INTEGER NOT NULL,
                title TEXT NOT NULL,
                body TEXT NOT NULL,
                created_at TEXT NOT NULL DEFAULT (datetime('now')),
                updated_at TEXT NOT NULL DEFAULT (datetime('now')),
                FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
                );
                """;

            try (
                Connection conn = connect();
                Statement stmt = conn.createStatement();
            )
            {
                stmt.execute(createUserTable);
                stmt.execute(createNotesTable);

            } catch (SQLException e) {
                System.out.println("Database creation failed");
                e.printStackTrace();
            }
        } // EOM

        public int userAuthenticate(String user, String userPassword) {
            //Return user id if user found, return -1 if not found

            // Return if user or userpassword is null or empty
            if ( (user == null) || (userPassword == null) ) {
                return -1;
            }

            user = user.trim();
            userPassword = userPassword.trim();
            if (user.isBlank() || userPassword.isBlank()) {
                return -1;
            }

            //open db connection
            final String loginQuery = "SELECT id, password_hash FROM users WHERE username = ?;";

            try (Connection conn = connect();
                PreparedStatement pstmt = conn.prepareStatement(loginQuery)) {
                pstmt.setString(1, user);
            
                try (ResultSet rs = pstmt.executeQuery()) {
                    // if user doesnt exist
                    if (!rs.next()) {
                        return -1;
                    } 

                    String storedPw = rs.getString("password_hash");
                    // if password doesnt exist
                    if (storedPw == null) {
                        return -1;
                    }

                    // if password doesn't match
                    if (!BCrypt.checkpw(userPassword, storedPw)) {
                        return -1;
                    } 
                    // otherwise return valid user id
                    return rs.getInt("id");
                }
            } catch (SQLException e) {
                throw new RuntimeException("Error", e);
            }
        } // EOM

        public List<Note> getNotesForUser(int userId) {
            // get notes based on user ID
            List<Note> noteList =  new ArrayList<>();
            System.out.println("In getNotesForUser");

            if (userId <= 0) {
                // Check if userId is valid, if not, return empty list
                return Collections.emptyList();
            }

            final String notesQuery = "SELECT id, user_id, title, body, created_at, updated_at FROM notes WHERE user_id = ? ORDER BY datetime(created_at) DESC, id DESC;";
            System.out.println("gonna try to connect:");
            try (Connection conn = connect();
                PreparedStatement pstmt = conn.prepareStatement(notesQuery)) {
                pstmt.setInt(1, userId);
            System.out.println("made the connection...");
                try (ResultSet rs = pstmt.executeQuery()) {
                    System.out.println("fetching notes...");        // TEST
                    while (rs.next()) {
                        Note newNote = new Note(rs.getInt("id"), rs.getInt("user_id"), rs.getString("title"), rs.getString("body"), rs.getString("created_at"), rs.getString("updated_at"));
                        noteList.add(newNote);
                    }

                }
            } catch (SQLException e) {
                throw new RuntimeException("Failed to fetch notes", e);
            }

            return noteList;
        } // EOM

        // returns int representing user_id
        public int createUser(String user, String userPassword) {
            final String insertUser = "INSERT INTO users (username, password_hash) VALUES (?, ?);";

            final String getNewId = "SELECT last_insert_rowid();";

            final String checkUserAvail = "SELECT id FROM users WHERE username = ?;";
            int newUserId = -1;

            if (user == null || userPassword == null) {
                return -1;
            }

            user = user.trim();
            userPassword = userPassword.trim();
            if (user.isBlank() || userPassword.isBlank()) {
                return -1; 
            }

            String pwHash = BCrypt.hashpw(userPassword, BCrypt.gensalt());

            // create connection
            try(Connection conn = connect()) {
                
                // check for already existing username
                try (PreparedStatement checkStmt = conn.prepareStatement(checkUserAvail)) {
                    checkStmt.setString(1, user);

                    try (ResultSet rs = checkStmt.executeQuery()) {
                        if (rs.next()) {
                            // user already exists
                            return -1;
                        }
                    }
                } 

                // execute insert
                try (PreparedStatement insertStmt = conn.prepareStatement(insertUser)) {
                    insertStmt.setString(1, user);
                    insertStmt.setString(2, pwHash);

                    int rows = insertStmt.executeUpdate();

                    if (rows != 1) {
                        throw new RuntimeException("Insert failed.");
                    }
                } 

                // get most recent id to return 
                try (PreparedStatement idStmt = conn.prepareStatement(getNewId);
                    ResultSet rs = idStmt.executeQuery()) {
                    if (rs.next()) {
                        newUserId = rs.getInt(1);
                    } else {
                        throw new RuntimeException("Could not get new ID");
                    }
                }
            } catch (SQLException e) {
                    throw new RuntimeException("Error2", e);
            }
            return newUserId;
        } // EOM

        // returns int representing note_id
        public int insertNote(String title, String body, int userId) {
            // takes title, body, and user as params
            // inserts a new row in db
            // return the id of the new note

            if (title == null) {
                title = "";
            }
            if (body == null) {
                body = "";
            }

            final String insertNoteSql = "INSERT INTO notes (user_id, title, body) VALUES (?, ?, ?);";
            final String getNewNoteId = "SELECT last_insert_rowid();";
            int newNoteId = -1;

            try (Connection conn = connect();
                PreparedStatement pStmt = conn.prepareStatement(insertNoteSql)) {
                    pStmt.setInt(1, userId);
                    pStmt.setString(2, title);
                    pStmt.setString(3, body);

                    int rowAffect = pStmt.executeUpdate();

                    if (rowAffect != 1) {
                        return newNoteId;
                    }

                    try (PreparedStatement rStmt = conn.prepareStatement(getNewNoteId)) {
                        ResultSet rs = rStmt.executeQuery();
                        if (rs.next()) {
                            newNoteId = rs.getInt(1);
                        }
                    }
                    
                    
                } catch (SQLException e) {
                    throw new RuntimeException("Could not save note", e);
                }
            return newNoteId;
        } // EOM

        public void removeNote(int noteId) {
            System.out.println("Remove note method hit");
            final String removeStmt = "DELETE FROM notes WHERE id = ?";

            try (Connection conn = connect();
                PreparedStatement pStmt = conn.prepareStatement(removeStmt)) {
                    pStmt.setInt(1, noteId);

                    pStmt.executeUpdate();
                } catch (SQLException e) {
                    throw new RuntimeException("Could not delete note", e);
                }

        } // EOM

        public int editNote(String title, String body, int userId, int noteId) {
            if (noteId <= 0 || userId <= 0) {
                return -1;
            }

            if (title == null) {
                title = "";
            }
            if (body == null) {
                body = "";
            }

            final String updateNoteSql =
                "UPDATE notes SET title = ?, body = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ? AND user_id = ?;";

            try (Connection conn = connect();
                PreparedStatement pStmt = conn.prepareStatement(updateNoteSql)) {
                    pStmt.setString(1, title);
                    pStmt.setString(2, body);
                    pStmt.setInt(3, noteId);
                    pStmt.setInt(4, userId);

                    return pStmt.executeUpdate() == 1 ? noteId : -1;
                } catch (SQLException e) {
                    throw new RuntimeException("Could not edit note", e);
                }
        } // EOM
    
        
} // EOC
