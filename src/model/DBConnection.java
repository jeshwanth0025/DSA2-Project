package model;

import java.sql.*;

public class DBConnection {

    // Change PASSWORD to your pgAdmin password
    private static final String URL      = "jdbc:postgresql://localhost:5432/petcare";
    private static final String USER     = "postgres";
    private static final String PASSWORD = "250906";

    private static Connection conn = null;

    public static Connection get() {
        try {
            if (conn == null || conn.isClosed()) {
                Class.forName("org.postgresql.Driver");
                conn = DriverManager.getConnection(URL, USER, PASSWORD);
                System.out.println("  Connected to PostgreSQL successfully.");
            }
        } catch (Exception e) {
            System.out.println("  DB Connection failed: " + e.getMessage());
            System.out.println("  Check: 1) PostgreSQL is running  2) Password is correct  3) JAR is added");
        }
        return conn;
    }

    public static void createTable() {
        String sql = "CREATE TABLE IF NOT EXISTS pets (" +
                     "id INTEGER PRIMARY KEY," +
                     "name VARCHAR(50)," +
                     "species VARCHAR(30)," +
                     "breed VARCHAR(50)," +
                     "age INTEGER," +
                     "weight DOUBLE PRECISION," +
                     "owner VARCHAR(50)," +
                     "phone VARCHAR(20)" +
                     ")";
        try {
            Statement st = get().createStatement();
            st.execute(sql);
            System.out.println("  Table 'pets' is ready in PostgreSQL.");
            st.close();
        } catch (Exception e) {
            System.out.println("  Table error: " + e.getMessage());
        }
    }

    public static void close() {
        try { if (conn != null) conn.close(); System.out.println("  DB connection closed."); }
        catch (Exception e) { System.out.println("  Close error: " + e.getMessage()); }
    }
}
