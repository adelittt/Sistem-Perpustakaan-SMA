package punyaKarin.db;

import java.sql.Connection;
import java.sql.DriverManager;

public class DatabaseConfig {
    public static Connection getConnection() throws Exception {
        String url = "jdbc:postgresql://localhost:5432/sneakyrsku";
        String user = "postgres";
        String pass = "Hellofuture"; 
        
        Class.forName("org.postgresql.Driver");
        return DriverManager.getConnection(url, user, pass);
    }
}
