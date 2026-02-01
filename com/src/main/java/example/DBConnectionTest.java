package example;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;

public class DBConnectionTest {
    private static final String DB_URL = "jdbc:postgresql://localhost:5432/perpus";
    private static final String DB_USER = "postgres";
    private static final String DB_PASS = "Hellofuture";

    public static void main(String[] args) {
        System.out.println("Testing DB connection to: " + DB_URL);
        try (Connection c = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS)) {
            DatabaseMetaData md = c.getMetaData();
            System.out.println("Connected to: " + md.getDatabaseProductName() + " " + md.getDatabaseProductVersion());
            System.out.println("Driver: " + md.getDriverName() + " - " + md.getDriverVersion());

            // show current schemas/tables (limited)
            System.out.println("Schemas:");
            try (ResultSet rs = md.getSchemas()) {
                while (rs.next()) System.out.println("  " + rs.getString("TABLE_SCHEM"));
            }

            System.out.println("Tables in public schema (sample):");
            try (ResultSet rs = md.getTables(null, "public", "%", new String[]{"TABLE"})) {
                while (rs.next()) System.out.println("  " + rs.getString("TABLE_NAME"));
            }

            System.out.println("Running simple query: SELECT count(*) FROM users (if exists)");
            try (Statement st = c.createStatement()) {
                try (ResultSet rs = st.executeQuery("SELECT count(*) FROM users")) {
                    if (rs.next()) System.out.println("Users count: " + rs.getInt(1));
                }
            } catch (Exception e) {
                System.out.println("Could not run users count: " + e.getMessage());
            }

            System.out.println("Connection test succeeded.");
        } catch (Exception e) {
            System.err.println("Connection test failed: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }
}
