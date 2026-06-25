package model;

import java.sql.*;
import java.util.*;

public class PetDAO {

    // INSERT pet into PostgreSQL
    public static boolean insert(Pet p) {
        String sql = "INSERT INTO pets(id,name,species,breed,age,weight,owner,phone) VALUES(?,?,?,?,?,?,?,?)";
        try {
            PreparedStatement ps = DBConnection.get().prepareStatement(sql);
            ps.setInt(1, p.id);
            ps.setString(2, p.name);
            ps.setString(3, p.species);
            ps.setString(4, p.breed);
            ps.setInt(5, p.age);
            ps.setDouble(6, p.weight);
            ps.setString(7, p.owner);
            ps.setString(8, p.phone);
            ps.executeUpdate();
            ps.close();
            System.out.println("  Pet saved to PostgreSQL database.");
            return true;
        } catch (Exception e) {
            System.out.println("  Insert error: " + e.getMessage());
            return false;
        }
    }

    // SELECT pet by ID from PostgreSQL
    public static Pet search(int id) {
        String sql = "SELECT * FROM pets WHERE id = ?";
        try {
            PreparedStatement ps = DBConnection.get().prepareStatement(sql);
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                Pet p = fromRS(rs); rs.close(); ps.close(); return p;
            }
            rs.close(); ps.close();
        } catch (Exception e) {
            System.out.println("  Search error: " + e.getMessage());
        }
        return null;
    }

    // SELECT all pets from PostgreSQL ordered by ID
    public static List<Pet> getAll() {
        List<Pet> list = new ArrayList<>();
        String sql = "SELECT * FROM pets ORDER BY id";
        try {
            Statement st = DBConnection.get().createStatement();
            ResultSet rs = st.executeQuery(sql);
            while (rs.next()) list.add(fromRS(rs));
            rs.close(); st.close();
        } catch (Exception e) {
            System.out.println("  Fetch error: " + e.getMessage());
        }
        return list;
    }

    // UPDATE pet in PostgreSQL
    public static boolean update(Pet p) {
        String sql = "UPDATE pets SET name=?,species=?,breed=?,age=?,weight=?,owner=?,phone=? WHERE id=?";
        try {
            PreparedStatement ps = DBConnection.get().prepareStatement(sql);
            ps.setString(1, p.name);
            ps.setString(2, p.species);
            ps.setString(3, p.breed);
            ps.setInt(4, p.age);
            ps.setDouble(5, p.weight);
            ps.setString(6, p.owner);
            ps.setString(7, p.phone);
            ps.setInt(8, p.id);
            int rows = ps.executeUpdate();
            ps.close();
            if (rows > 0) System.out.println("  Pet updated in PostgreSQL database.");
            return rows > 0;
        } catch (Exception e) {
            System.out.println("  Update error: " + e.getMessage());
            return false;
        }
    }

    // DELETE pet from PostgreSQL
    public static boolean delete(int id) {
        String sql = "DELETE FROM pets WHERE id = ?";
        try {
            PreparedStatement ps = DBConnection.get().prepareStatement(sql);
            ps.setInt(1, id);
            int rows = ps.executeUpdate();
            ps.close();
            if (rows > 0) System.out.println("  Pet deleted from PostgreSQL database.");
            return rows > 0;
        } catch (Exception e) {
            System.out.println("  Delete error: " + e.getMessage());
            return false;
        }
    }

    public static boolean exists(int id) { return search(id) != null; }

    private static Pet fromRS(ResultSet rs) throws SQLException {
        return new Pet(
            rs.getInt("id"), rs.getString("name"), rs.getString("species"),
            rs.getString("breed"), rs.getInt("age"), rs.getDouble("weight"),
            rs.getString("owner"), rs.getString("phone")
        );
    }
}
