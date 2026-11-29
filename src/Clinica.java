import java.io.Serializable;
import java.time.LocalTime;
import java.util.ArrayList;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class Clinica implements Serializable {

    public static final LocalTime APERTURA = LocalTime.of(9, 0);
    public static final LocalTime CIERRE = LocalTime.of(20, 0);

    private String nombre;
    private ArrayList<Veterinario> veterinarios;
    private ArrayList<Mascota> mascotas;
    private ArrayList<CitaVeterinaria> historial;

    public Clinica(String nombre) {
        this.nombre = nombre;
        this.veterinarios = new ArrayList<>();
        this.mascotas = new ArrayList<>();
        this.historial = new ArrayList<>();
    }

    public String getNombre() {
        return nombre;
    }

    public static boolean abre(LocalDate fecha) {
        return fecha.getDayOfWeek() != DayOfWeek.SUNDAY;
    }

    public ArrayList<Veterinario> getVeterinarios() {
        return new ArrayList<>(veterinarios);
    }

    public ArrayList<Mascota> getMascotas() {
        return new ArrayList<>(mascotas);
    }

    public ArrayList<CitaVeterinaria> getHistorial() {
        return new ArrayList<>(historial);
    }

    public void addVeterinario(Veterinario v) throws ClinicaException {
        if (buscarVeterinario(v.getCodigo()) != null) {
            throw new ClinicaException("Ya existe un veterinario con el código " + v.getCodigo());
        }
        veterinarios.add(v);
    }

    public void addMascota(Mascota m) throws ClinicaException {
        if (buscarMascota(m.getId()) != null) {
            throw new ClinicaException("Ya existe una mascota con el identificador " + m.getId());
        }
        mascotas.add(m);
    }

    public void addHistorial(CitaVeterinaria c) {
        historial.add(c);
    }

    public Veterinario buscarVeterinario(String codigo) {
        for (Veterinario v : veterinarios) {
            if (v.getCodigo().equalsIgnoreCase(codigo)) {
                return v;
            }
        }
        return null;
    }

    public Mascota buscarMascota(String id) {
        for (Mascota m : mascotas) {
            if (m.getId().equalsIgnoreCase(id)) {
                return m;
            }
        }
        return null;
    }

    public static String euros(int centimos) {
        return String.format("%d,%02d €", centimos / 100, centimos % 100);
    }

    public ArrayList<CitaVeterinaria> historialEntre(LocalDate desde, LocalDate hasta) {
        ArrayList<CitaVeterinaria> resultado = new ArrayList<>();
        for (CitaVeterinaria c : historial) {
            if (!c.getFecha().isBefore(desde) && !c.getFecha().isAfter(hasta)) {
                resultado.add(c);
            }
        }
        return resultado;
    }

    public void programar(CitaVeterinaria cita, LocalDateTime ahora) throws ClinicaException {
        if (!veterinarios.contains(cita.getVeterinario())) {
            throw new ClinicaException("El veterinario no pertenece a la clínica");
        }
        if (!mascotas.contains(cita.getMascota())) {
            throw new ClinicaException("La mascota no pertenece a la clínica");
        }
        try {
            cita.comprobarNormas(ahora);
            cita.getVeterinario().getAgenda().reservar(cita);
        } catch (ArgumentoException e) {
            throw new ClinicaException(e.getMessage());
        }
    }

    private CitaVeterinaria cerrarCita(String codigoVet, String idMascota, LocalDate fecha,
                                       LocalDateTime ahora, Resultado resultado, String notas,
                                       boolean debeHaberEmpezado) throws ClinicaException {
        Veterinario v = buscarVeterinario(codigoVet);
        if (v == null) {
            throw new ClinicaException("No existe el veterinario " + codigoVet);
        }
        try {
            CitaVeterinaria cita = (CitaVeterinaria) v.getAgenda().getCitaDe(idMascota, fecha);
            boolean empezada = !LocalDateTime.of(cita.getFecha(), cita.getInicio()).isAfter(ahora);
            if (debeHaberEmpezado && !empezada) {
                throw new ClinicaException("La cita aún no ha empezado");
            }
            if (!debeHaberEmpezado && empezada) {
                throw new ClinicaException("La cita ya ha empezado");
            }
            v.getAgenda().cancelar(idMascota, fecha);
            cita.terminar(resultado, notas);
            historial.add(cita);
            return cita;
        } catch (ArgumentoException e) {
            throw new ClinicaException(e.getMessage());
        }
    }

    public CitaVeterinaria cancelar(String codigoVet, String idMascota, LocalDate fecha,
                                    LocalDateTime ahora) throws ClinicaException {
        return cerrarCita(codigoVet, idMascota, fecha, ahora, Resultado.CANCELADA, "", false);
    }

    public CitaVeterinaria atender(String codigoVet, String idMascota, LocalDate fecha,
                                   String notas, LocalDateTime ahora) throws ClinicaException {
        return cerrarCita(codigoVet, idMascota, fecha, ahora, Resultado.ATENDIDA, notas, true);
    }

    public CitaVeterinaria noPresentado(String codigoVet, String idMascota, LocalDate fecha,
                                        LocalDateTime ahora) throws ClinicaException {
        return cerrarCita(codigoVet, idMascota, fecha, ahora, Resultado.NO_PRESENTADO, "", true);
    }

    public Veterinario veterinarioConPrimerHueco(Especialidad e, LocalDate fecha, int duracion)
            throws ArgumentoException {
        if (!abre(fecha)) {
            return null;
        }
        Veterinario mejor = null;
        LocalTime mejorHora = null;
        for (Veterinario v : veterinarios) {
            if (v.puedeAtender(e) && v.getAgenda().hayHueco(fecha, duracion)) {
                LocalTime hora = v.getAgenda().primerHueco(fecha, duracion);
                if (mejorHora == null || hora.isBefore(mejorHora)) {
                    mejor = v;
                    mejorHora = hora;
                }
            }
        }
        return mejor;
    }

    public ArrayList<CitaVeterinaria> citasEntre(LocalDate desde, LocalDate hasta)
            throws ArgumentoException {
        ArrayList<CitaVeterinaria> resultado = new ArrayList<>();
        for (Veterinario v : veterinarios) {
            for (Cita c : v.getAgenda().getCitasEntre(desde, hasta)) {
                resultado.add((CitaVeterinaria) c);
            }
        }
        return resultado;
    }

    public ArrayList<CitaVeterinaria> citasDe(String idMascota) throws ArgumentoException {
        ArrayList<CitaVeterinaria> resultado = new ArrayList<>();
        for (CitaVeterinaria c : citasEntre(LocalDate.MIN, LocalDate.MAX)) {
            if (c.getCliente().equalsIgnoreCase(idMascota)) {
                resultado.add(c);
            }
        }
        return resultado;
    }

}
