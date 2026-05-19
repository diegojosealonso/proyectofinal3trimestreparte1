import dao.AsistenteDAO;
import dao.EventoDAO;
import modelo.Asistente;
import modelo.Evento;

public class Main {
    public static void main(String[] args) {
        EventoDAO eventoDAO = new EventoDAO();
        AsistenteDAO asistenteDAO = new AsistenteDAO();

        Evento evento = new Evento("Terrychella", "California", "2026-04-10", 50.0);
        eventoDAO.insertarEvento(evento);
        evento.setFecha("2026-04-11");
        eventoDAO.actualizarEvento(evento, 11);
        eventoDAO.borrarEvento(11);
        System.out.println(eventoDAO.obtenerEventosYNumeroAsistentes());
        System.out.println(eventoDAO.obtenerAsistentesSegunEvento(1));
        System.out.println(eventoDAO.obtenerEventosMasDe2Asistentes());
        System.out.println(eventoDAO.obtenerTop3EventosMasIngresos());
        System.out.println(eventoDAO.obtenerEventoMasCaroPorUbicacion("Sevilla"));


        Asistente asistente = new Asistente("Brandon", "brandon@gatos.com", 7);
        asistenteDAO.insertarAsistente(asistente);
        asistente.setNombre("Brandon David");
        asistenteDAO.actualizarAsistente(asistente, 11);
        asistenteDAO.borrarAsistente(11);
        asistenteDAO.inscribirAsistenteEnEvento(1, 2, "2026-05-19");
        asistenteDAO.eliminarInscripcionDeAsistente(1,2);
        System.out.println(asistenteDAO.obtenerAsistentesYGastoTotal());
        System.out.println(asistenteDAO.obtenerEdadMediaAsistentes());
        System.out.println(asistenteDAO.obtenerAsistentesSinInscripciones());
    }
}