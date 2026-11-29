import java.io.Serializable;
import java.time.LocalTime;
import java.util.ArrayList;
import java.time.DayOfWeek;
import java.time.LocalDate;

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
}
