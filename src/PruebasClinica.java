import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public class PruebasClinica {

    private static final LocalDateTime AHORA = LocalDateTime.of(2026, 10, 16, 10, 0);

    private static void comprobar(String caso, boolean correcto) {
        System.out.println((correcto ? "OK: " : "ERROR: ") + caso);
    }

    private static Clinica crearClinica() throws ArgumentoException, ClinicaException {
        Clinica clinica = new Clinica("Clínica Veterinaria");
        clinica.addVeterinario(new Veterinario("V1", "Laura Martín", Especialidad.GENERAL));
        clinica.addVeterinario(new Veterinario("V2", "Pablo Ortega", Especialidad.CIRUGIA));
        clinica.addVeterinario(new Veterinario("V3", "Elena Sanz", Especialidad.EXOTICOS));
        clinica.addMascota(new Mascota("M001", "Toby", "Ana García", Especie.PERRO,
                LocalDate.of(2020, 3, 15), 28000));
        clinica.addMascota(new Mascota("M002", "Misi", "Bruno López", Especie.GATO,
                LocalDate.of(2022, 6, 1), 4000));
        clinica.addMascota(new Mascota("M003", "Kiwi", "Carla Ruz", Especie.EXOTICO,
                LocalDate.of(2024, 1, 10), 1800));
        clinica.addMascota(new Mascota("M004", "Luna", "Diego Martín", Especie.PERRO,
                LocalDate.of(2025, 2, 20), 8000));
        return clinica;
    }

    private static void probarProgramacion(Clinica clinica)
            throws ArgumentoException, ClinicaException {
        Veterinario v1 = clinica.buscarVeterinario("V1");
        Veterinario v2 = clinica.buscarVeterinario("V2");
        Veterinario v3 = clinica.buscarVeterinario("V3");
        Mascota toby = clinica.buscarMascota("M001");
        Mascota misi = clinica.buscarMascota("M002");
        Mascota kiwi = clinica.buscarMascota("M003");
        Mascota luna = clinica.buscarMascota("M004");

        clinica.programar(new Consulta(toby, v1, LocalDate.of(2026, 10, 19),
                LocalTime.of(9, 0), "cojera"), AHORA);
        clinica.programar(new Consulta(kiwi, v3, LocalDate.of(2026, 10, 19),
                LocalTime.of(10, 0), "revisión anual"), AHORA);
        clinica.programar(new Cirugia(toby, v2, LocalDate.of(2026, 10, 20),
                LocalTime.of(9, 0), 120, "extirpación de un quiste"), AHORA);
        clinica.programar(new Consulta(luna, v1, LocalDate.of(2026, 10, 21),
                LocalTime.of(11, 0), "vómitos"), AHORA);
        clinica.programar(new Consulta(misi, v1, LocalDate.of(2026, 10, 22),
                LocalTime.of(12, 0), "pérdida de apetito"), AHORA);

        comprobar("V1 tiene 3 citas pendientes", v1.getAgenda().getNumCitas() == 3);
        comprobar("V2 tiene 1 cita pendiente", v2.getAgenda().getNumCitas() == 1);
        comprobar("V3 tiene 1 cita pendiente", v3.getAgenda().getNumCitas() == 1);
        comprobar("Hay 5 citas pendientes en la semana",
                clinica.citasEntre(LocalDate.of(2026, 10, 19), LocalDate.of(2026, 10, 25)).size() == 5);
        comprobar("Toby tiene 2 citas pendientes", clinica.citasDe("M001").size() == 2);
        comprobar("El historial está vacío", clinica.getHistorial().isEmpty());
    }

    public static void main(String[] args) {
        try {
            Clinica clinica = crearClinica();
            probarProgramacion(clinica);
        } catch (ArgumentoException e) {
            System.out.println("ERROR inesperado: " + e.getMessage());
        } catch (ClinicaException e) {
            System.out.println("ERROR inesperado: " + e.getMessage());
        }
    }
}
