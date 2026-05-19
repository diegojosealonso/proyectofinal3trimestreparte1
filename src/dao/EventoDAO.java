package dao;

import modelo.Asistente;
import modelo.Evento;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class EventoDAO {
    private String url = "jdbc:mysql://localhost:3306/gestioneventos";
    private String user = "root";
    private String password = "1234";

    public void insertarEvento(Evento e) {
        try (Connection conexion = DriverManager.getConnection(url, user, password);) {
            String sql = "insert into eventos (nombre, ubicacion, fecha, precio) values (?,?,?,?)";
            PreparedStatement ps = conexion.prepareStatement(sql);
            ps.setString(1, e.getNombre());
            ps.setString(2, e.getUbicacion());
            ps.setString(3, e.getFecha());
            ps.setDouble(4, e.getPrecio());
            ps.executeUpdate();
        } catch (SQLException ex) {
            System.out.println("Error: " + ex.getMessage());
        }
    }

    public void actualizarEvento(Evento e, int id) {
        try (Connection conexion = DriverManager.getConnection(url, user, password);) {
            String sql = "update eventos set nombre = ?, ubicacion = ?, fecha = ?, precio = ? where id = ?";
            PreparedStatement ps = conexion.prepareStatement(sql);
            ps.setString(1, e.getNombre());
            ps.setString(2, e.getUbicacion());
            ps.setString(3, e.getFecha());
            ps.setDouble(4, e.getPrecio());
            ps.setInt(5, id);
            ps.executeUpdate();
        } catch (SQLException ex) {
            System.out.println("Error: " + ex.getMessage());
        }
    }

    public void borrarEvento(int id) {
        try (Connection conexion = DriverManager.getConnection(url, user, password);) {
            String sql = "delete from eventos where id = ?";
            PreparedStatement ps = conexion.prepareStatement(sql);
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException ex) {
            System.out.println("Error: " + ex.getMessage());
        }
    }

    public Map<Evento, Integer> obtenerEventosYNumeroAsistentes() {
        Map<Evento, Integer> eventosYAsistentes = new HashMap<>();
        try (Connection conexion = DriverManager.getConnection(url, user, password)) {
            String sql = "select eventos.*, count(inscripciones.evento_id) as total from eventos left join inscripciones on eventos.id = inscripciones.evento_id grouo by eventos.id";
            PreparedStatement ps = conexion.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Evento e = new Evento(
                        rs.getInt("id"),
                        rs.getString("nombre"),
                        rs.getString("ubicacion"),
                        rs.getString("fecha"),
                        rs.getDouble("precio")
                );
                eventosYAsistentes.put(e, rs.getInt("total"));
            }
        } catch (SQLException ex) {
            System.out.println("Error: " + ex.getMessage());
        }
        return eventosYAsistentes;
    }

    public List<Asistente> obtenerAsistentesSegunEvento(int id) {
        List<Asistente> asistentes = new ArrayList<>();
        try (Connection conexion = DriverManager.getConnection(url, user, password)) {
            String sql = "select asistentes.* from asistentes join inscripciones on asistentes.id = inscripciones.asistente_id where inscripciones.evento_id = ?";
            PreparedStatement ps = conexion.prepareStatement(sql);
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Asistente a = new Asistente(
                        rs.getInt("id"),
                        rs.getString("nombre"),
                        rs.getString("email"),
                        rs.getInt("edad")
                );
                asistentes.add(a);
            }
        } catch (SQLException ex) {
            System.out.println("Error: " + ex.getMessage());
        }
        return asistentes;
    }
    public List<Evento> obtenerEventosMasDe2Asistentes() {
        List<Evento> eventos = new ArrayList<>();
        try (Connection conexion = DriverManager.getConnection(url, user, password)) {
            String sql = "select * from eventos inner join inscripciones on eventos.id = inscripciones.evento_id group by evento.id having count(inscripciones.asistente_id) > 2";
            PreparedStatement ps = conexion.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                eventos.add(new Evento(
                        rs.getInt("id"),
                        rs.getString("nombre"),
                        rs.getString("ubicacion"),
                        rs.getString("fecha"),
                        rs.getDouble("precio")
                ));
            }
        } catch (SQLException ex) {
            System.out.println("Error: " + ex.getMessage());
        }
        return eventos;
    }

    public List<Evento> obtenerTop3EventosMasIngresos() {
        List<Evento> eventos = new ArrayList<>();
        try (Connection conexion = DriverManager.getConnection(url, user, password)) {
            String sql = "select eventos.*, (count(inscripciones.evento_id) * eventos.precio) as ingresos from eventos left join inscripciones on eventos.id = inscripciones.evento_id group by eventos.id order by ingresos desc limit 3";
            PreparedStatement ps = conexion.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Evento e = new Evento(
                        rs.getInt("id"),
                        rs.getString("nombre"),
                        rs.getString("ubicacion"),
                        rs.getString("fecha"),
                        rs.getDouble("precio")
                );
                eventos.add(e);
            }
        } catch (SQLException ex) {
            System.out.println("Error: " + ex.getMessage());
        }
        return eventos;
    }

    public Evento obtenerEventoMasCaroPorUbicacion(String ubicacion) {
        Evento evento = null;
        try (Connection conexion = DriverManager.getConnection(url, user, password)) {
            String sql = "select * from eventos where ubicacion = ? order by precio desc limit 1";
            PreparedStatement ps = conexion.prepareStatement(sql);
            ps.setString(1, ubicacion);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                evento = new Evento(
                        rs.getInt("id"),
                        rs.getString("nombre"),
                        rs.getString("ubicacion"),
                        rs.getString("fecha"),
                        rs.getDouble("precio")
                );
            }
        } catch (SQLException ex) {
            System.out.println("Error: " + ex.getMessage());
        }
        return evento;
    }
}
