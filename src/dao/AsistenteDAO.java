package dao;

import modelo.Asistente;
import modelo.Evento;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AsistenteDAO {
    private String url = "jdbc:mysql://localhost:3306/gestioneventos";
    private String user = "root";
    private String password = "1234";

    public void insertarAsistente(Asistente a) {
        try (Connection conexion = DriverManager.getConnection(url, user, password);) {
            String sql = "insert into asistentes (nombre, email, edad) values (?,?,?)";
            PreparedStatement ps = conexion.prepareStatement(sql);
            ps.setString(1, a.getNombre());
            ps.setString(2, a.getEmail());
            ps.setInt(3, a.getEdad());
            ps.executeUpdate();
        } catch (SQLException ex) {
            System.out.println("Error: " + ex.getMessage());
        }
    }

    public void actualizarAsistente(Asistente a, int id) {
        try (Connection conexion = DriverManager.getConnection(url, user, password);) {
            String sql = "update asistentes set nombre = ?, email = ?, edad = ? where id = ?";
            PreparedStatement ps = conexion.prepareStatement(sql);
            ps.setString(1, a.getNombre());
            ps.setString(2, a.getEmail());
            ps.setInt(3, a.getEdad());
            ps.setInt(4, id);
            ps.executeUpdate();
        } catch (SQLException ex) {
            System.out.println("Error: " + ex.getMessage());
        }
    }

    public void borrarAsistente(int id) {
        try (Connection conexion = DriverManager.getConnection(url, user, password);) {
            String sql = "delete from asistentes where id = ?";
            PreparedStatement ps = conexion.prepareStatement(sql);
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException ex) {
            System.out.println("Error: " + ex.getMessage());
        }
    }

    public void inscribirAsistenteEnEvento(int asistenteId, int eventoId, String fecha) {
        try (Connection conexion = DriverManager.getConnection(url, user, password)) {
            String sql = "insert into inscripciones (asistente_id, evento_id, fecha_inscripcion) values (?, ?, ?)";
            PreparedStatement ps = conexion.prepareStatement(sql);
            ps.setInt(1, asistenteId);
            ps.setInt(2, eventoId);
            ps.setString(3, fecha);
            ps.executeUpdate();
        } catch (SQLException ex) {
            System.out.println("Error: " + ex.getMessage());
        }
    }

    public void eliminarInscripcionDeAsistente(int asistenteId, int eventoId) {
        try (Connection conexion = DriverManager.getConnection(url, user, password)) {
            String sql = "delete from inscripciones where asistente_id = ? and evento_id = ?";
            PreparedStatement ps = conexion.prepareStatement(sql);
            ps.setInt(1, asistenteId);
            ps.setInt(2, eventoId);
            ps.executeUpdate();
        } catch (SQLException ex) {
            System.out.println("Error: " + ex.getMessage());
        }
    }

    public Map<Asistente, Double> obtenerAsistentesYGastoTotal() {
        Map<Asistente, Double> asistentesYGasto = new HashMap<>();
        try (Connection conexion = DriverManager.getConnection(url, user, password)) {
            String sql = "select asistentes.*, sum(eventos.precio) as gasto_total from asistentes left join inscripciones on asistentes.id = inscripciones.asistente_id left join eventos on inscripciones.evento_id = eventos.id group by asistentes.id";
            PreparedStatement ps = conexion.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Asistente a = new Asistente(
                        rs.getInt("id"),
                        rs.getString("nombre"),
                        rs.getString("email"),
                        rs.getInt("edad")
                );
                asistentesYGasto.put(a, rs.getDouble("gasto_total"));
            }
        } catch (SQLException ex) {
            System.out.println("Error: " + ex.getMessage());
        }
        return asistentesYGasto;
    }

    public double obtenerEdadMediaAsistentes() {
        double edadMedia = 0;
        try (Connection conexion = DriverManager.getConnection(url, user, password)) {
            String sql = "select avg(edad) as edad_media from asistentes";
            PreparedStatement ps = conexion.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                edadMedia = rs.getDouble("edad_media");
            }
        } catch (SQLException ex) {
            System.out.println("Error: " + ex.getMessage());
        }
        return edadMedia;
    }

    public List<Asistente> obtenerAsistentesSinInscripciones() {
        List<Asistente> asistentessininscripciones = new ArrayList<>();
        try (Connection conexion = DriverManager.getConnection(url, user, password)) {
            String sql = "select * from asistentes where id not in (select asistente_id from inscripciones)";
            PreparedStatement ps = conexion.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Asistente a = new Asistente(
                        rs.getInt("id"),
                        rs.getString("nombre"),
                        rs.getString("email"),
                        rs.getInt("edad")
                );
                asistentessininscripciones.add(a);
            }
        } catch (SQLException ex) {
            System.out.println("Error: " + ex.getMessage());
        }
        return asistentessininscripciones;
    }
}
