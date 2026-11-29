import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Scanner;

public class Main {

    private static Clinica crearClinicaInicial() throws ArgumentoException, ClinicaException {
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

    private static Clinica iniciar(Path directorio) throws ArgumentoException, ClinicaException {
        try {
            return GestorFicheros.cargar("Clínica Veterinaria", directorio);
        } catch (IOException e) {
            System.out.println("No se han podido cargar los datos: " + e.getMessage());
        } catch (ClinicaException e) {
            System.out.println("No se han podido cargar los datos: " + e.getMessage());
        }
        return crearClinicaInicial();
    }

    private static int leerEntero(Scanner teclado, String mensaje) {
        while (true) {
            System.out.print(mensaje);
            try {
                return Integer.parseInt(teclado.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Debes escribir un número entero.");
            }
        }
    }

    private static void verVeterinarios(Clinica clinica) {
        for (Veterinario v : clinica.getVeterinarios()) {
            System.out.println(v.getCodigo() + " - " + v);
        }
    }

    private static void verMascotas(Clinica clinica, LocalDate hoy) throws ArgumentoException {
        for (Mascota m : clinica.getMascotas()) {
            System.out.println(m.getId() + " - " + m + " - " + m.getEdad(hoy) + " años - "
                    + m.getPeso() + " g");
        }
    }

    public static void main(String[] args) {
        Path directorio = Path.of("datos");
        Scanner teclado = new Scanner(System.in);
        Clinica clinica;
        try {
            clinica = iniciar(directorio);
        } catch (ArgumentoException e) {
            System.out.println("Error al crear la clínica: " + e.getMessage());
            return;
        } catch (ClinicaException e) {
            System.out.println("Error al crear la clínica: " + e.getMessage());
            return;
        }

        int opcion = -1;
        while (opcion != 0) {
            System.out.println();
            System.out.println("=== " + clinica.getNombre() + " ===");
            System.out.println("1. Ver veterinarios");
            System.out.println("2. Ver mascotas");
            System.out.println("0. Guardar y salir");
            opcion = leerEntero(teclado, "Opción: ");
            LocalDateTime ahora = LocalDateTime.now();
            try {
                switch (opcion) {
                    case 1:
                        verVeterinarios(clinica);
                        break;
                    case 2:
                        verMascotas(clinica, ahora.toLocalDate());
                        break;
                    case 0:
                        GestorFicheros.guardar(clinica, directorio);
                        System.out.println("Datos guardados. Hasta pronto.");
                        break;
                    default:
                        System.out.println("Opción no válida.");
                }
            } catch (ArgumentoException e) {
                System.out.println("Error: " + e.getMessage());
            } catch (IOException e) {
                System.out.println("Error de ficheros: " + e.getMessage());
            }
        }
    }
}
