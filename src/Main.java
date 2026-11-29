import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Scanner;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.time.LocalTime;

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

    private static String leerTexto(Scanner teclado, String mensaje) {
        System.out.print(mensaje);
        return teclado.nextLine().trim();
    }

    private static LocalDate leerFecha(Scanner teclado, String mensaje) {
        while (true) {
            System.out.print(mensaje + " (aaaa-mm-dd): ");
            try {
                return LocalDate.parse(teclado.nextLine().trim());
            } catch (DateTimeParseException e) {
                System.out.println("Fecha no válida.");
            }
        }
    }

    private static Especie leerEspecie(Scanner teclado) {
        Especie[] especies = Especie.values();
        while (true) {
            for (int i = 0; i < especies.length; i++) {
                System.out.println((i + 1) + ". " + especies[i]);
            }
            int n = leerEntero(teclado, "Especie: ");
            if (n >= 1 && n <= especies.length) {
                return especies[n - 1];
            }
            System.out.println("Opción no válida.");
        }
    }

    private static void altaMascota(Scanner teclado, Clinica clinica)
            throws ArgumentoException, ClinicaException {
        String id = leerTexto(teclado, "Identificador: ");
        String nombre = leerTexto(teclado, "Nombre: ");
        String propietario = leerTexto(teclado, "Propietario: ");
        Especie especie = leerEspecie(teclado);
        LocalDate nacimiento = leerFecha(teclado, "Fecha de nacimiento");
        int peso = leerEntero(teclado, "Peso en gramos: ");
        clinica.addMascota(new Mascota(id, nombre, propietario, especie, nacimiento, peso));
        System.out.println("Mascota añadida.");
    }

    private static void verAgenda(Scanner teclado, Clinica clinica)
            throws ArgumentoException, ClinicaException {
        String codigo = leerTexto(teclado, "Código del veterinario: ");
        Veterinario v = clinica.buscarVeterinario(codigo);
        if (v == null) {
            throw new ClinicaException("No existe el veterinario " + codigo);
        }
        LocalDate fecha = leerFecha(teclado, "Fecha");
        ArrayList<Cita> citas = v.getAgenda().getCitasDel(fecha);
        if (citas.isEmpty()) {
            System.out.println("No hay citas ese día.");
        }
        for (Cita c : citas) {
            System.out.println(c);
        }
        System.out.println("Tiempo libre: " + v.getAgenda().getTiempoLibre(fecha) + " min");
    }
    private static LocalTime leerHora(Scanner teclado, String mensaje) {
        while (true) {
            System.out.print(mensaje + " (hh:mm): ");
            try {
                return LocalTime.parse(teclado.nextLine().trim());
            } catch (DateTimeParseException e) {
                System.out.println("Hora no válida.");
            }
        }
    }

    private static void pedirCita(Scanner teclado, Clinica clinica, LocalDateTime ahora)
            throws ArgumentoException, ClinicaException {
        int tipo = leerEntero(teclado, "Tipo (1 = Consulta, 2 = Cirugía): ");
        String codigo = leerTexto(teclado, "Código del veterinario: ");
        Veterinario v = clinica.buscarVeterinario(codigo);
        if (v == null) {
            throw new ClinicaException("No existe el veterinario " + codigo);
        }
        String idMascota = leerTexto(teclado, "Identificador de la mascota: ");
        Mascota m = clinica.buscarMascota(idMascota);
        if (m == null) {
            throw new ClinicaException("No existe la mascota " + idMascota);
        }
        LocalDate fecha = leerFecha(teclado, "Fecha");
        LocalTime hora = leerHora(teclado, "Hora de inicio");

        CitaVeterinaria cita;
        if (tipo == 1) {
            String motivo = leerTexto(teclado, "Motivo: ");
            cita = new Consulta(m, v, fecha, hora, motivo);
        } else if (tipo == 2) {
            int duracion = leerEntero(teclado, "Duración en minutos: ");
            String intervencion = leerTexto(teclado, "Intervención: ");
            cita = new Cirugia(m, v, fecha, hora, duracion, intervencion);
        } else {
            System.out.println("Tipo no válido.");
            return;
        }
        clinica.programar(cita, ahora);
        System.out.println("Cita programada. Precio: " + Clinica.euros(cita.precio()));
    }
    private static void cancelarCita(Scanner teclado, Clinica clinica, LocalDateTime ahora)
            throws ClinicaException {
        String codigo = leerTexto(teclado, "Código del veterinario: ");
        String idMascota = leerTexto(teclado, "Identificador de la mascota: ");
        LocalDate fecha = leerFecha(teclado, "Fecha de la cita");
        clinica.cancelar(codigo, idMascota, fecha, ahora);
        System.out.println("Cita cancelada.");
    }
    private static void atenderCita(Scanner teclado, Clinica clinica, LocalDateTime ahora)
            throws ClinicaException {
        String codigo = leerTexto(teclado, "Código del veterinario: ");
        String idMascota = leerTexto(teclado, "Identificador de la mascota: ");
        LocalDate fecha = leerFecha(teclado, "Fecha de la cita");
        String notas = leerTexto(teclado, "Notas: ");
        CitaVeterinaria cita = clinica.atender(codigo, idMascota, fecha, notas, ahora);
        System.out.println("Cita atendida. Importe: " + Clinica.euros(cita.ingreso()));
    }
    private static void marcarNoPresentado(Scanner teclado, Clinica clinica, LocalDateTime ahora)
            throws ClinicaException {
        String codigo = leerTexto(teclado, "Código del veterinario: ");
        String idMascota = leerTexto(teclado, "Identificador de la mascota: ");
        LocalDate fecha = leerFecha(teclado, "Fecha de la cita");
        clinica.noPresentado(codigo, idMascota, fecha, ahora);
        System.out.println("Cita marcada como no presentada.");
    }
    private static Especialidad leerEspecialidad(Scanner teclado) {
        Especialidad[] especialidades = Especialidad.values();
        while (true) {
            for (int i = 0; i < especialidades.length; i++) {
                System.out.println((i + 1) + ". " + especialidades[i]);
            }
            int n = leerEntero(teclado, "Especialidad: ");
            if (n >= 1 && n <= especialidades.length) {
                return especialidades[n - 1];
            }
            System.out.println("Opción no válida.");
        }
    }

    private static void buscarHueco(Scanner teclado, Clinica clinica) throws ArgumentoException {
        Especialidad especialidad = leerEspecialidad(teclado);
        LocalDate fecha = leerFecha(teclado, "Fecha");
        int duracion = leerEntero(teclado, "Duración en minutos: ");
        Veterinario v = clinica.veterinarioConPrimerHueco(especialidad, fecha, duracion);
        if (v == null) {
            System.out.println("No hay ningún hueco ese día.");
        } else {
            System.out.println("Primer hueco: " + v + " a las "
                    + v.getAgenda().primerHueco(fecha, duracion));
        }
    }
    private static void verHistorial(Scanner teclado, Clinica clinica) throws ClinicaException {
        String idMascota = leerTexto(teclado, "Identificador de la mascota: ");
        if (clinica.buscarMascota(idMascota) == null) {
            throw new ClinicaException("No existe la mascota " + idMascota);
        }
        boolean hayCitas = false;
        for (CitaVeterinaria c : clinica.getHistorial()) {
            if (c.getCliente().equalsIgnoreCase(idMascota)) {
                System.out.println(c);
                hayCitas = true;
            }
        }
        if (!hayCitas) {
            System.out.println("No hay citas en el historial.");
        }
    }
    private static void generarInforme(Scanner teclado, Clinica clinica, Path directorio)
            throws IOException {
        LocalDate desde = leerFecha(teclado, "Fecha desde");
        LocalDate hasta = leerFecha(teclado, "Fecha hasta");
        if (hasta.isBefore(desde)) {
            System.out.println("La fecha final no puede ser anterior a la inicial.");
            return;
        }
        directorio.toFile().mkdirs();
        Path fichero = directorio.resolve("informe_" + desde + "_" + hasta + ".txt");
        GestorFicheros.escribirInforme(clinica, desde, hasta, fichero);
        System.out.println("Informe escrito en " + fichero);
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
            System.out.println("3. Dar de alta una mascota");
            System.out.println("4. Ver la agenda de un veterinario");
            System.out.println("5. Pedir cita");
            System.out.println("6. Cancelar una cita");
            System.out.println("7. Atender una cita");
            System.out.println("8. Marcar como no presentado");
            System.out.println("9. Buscar el primer hueco");
            System.out.println("10. Ver el historial clínico");
            System.out.println("11. Informe de actividad");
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
                    case 3:
                        altaMascota(teclado, clinica);
                        break;
                    case 4:
                        verAgenda(teclado, clinica);
                        break;
                    case 5:
                        pedirCita(teclado, clinica, ahora);
                        break;
                    case 6:
                        cancelarCita(teclado, clinica, ahora);
                        break;
                    case 7:
                        atenderCita(teclado, clinica, ahora);
                        break;
                    case 8:
                        marcarNoPresentado(teclado, clinica, ahora);
                        break;
                    case 9:
                        buscarHueco(teclado, clinica);
                        break;
                    case 10:
                        verHistorial(teclado, clinica);
                        break;
                    case 11:
                        generarInforme(teclado, clinica, directorio);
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

            } catch (ClinicaException e) {
                System.out.println("No permitido: " + e.getMessage());

            } catch (IOException e) {
                System.out.println("Error de ficheros: " + e.getMessage());
            }
        }
    }
}
