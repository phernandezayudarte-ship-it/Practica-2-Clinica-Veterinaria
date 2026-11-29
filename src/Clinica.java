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
}
