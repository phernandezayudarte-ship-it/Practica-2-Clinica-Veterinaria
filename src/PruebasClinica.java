import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Scanner;
import java.util.ArrayList;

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
    private static void probarConsultas(Clinica clinica) throws ArgumentoException {
        LocalDate lunes = LocalDate.of(2026, 10, 19);
        LocalDate martes = LocalDate.of(2026, 10, 20);
        LocalDate domingo = LocalDate.of(2026, 10, 25);

        Veterinario general = clinica.veterinarioConPrimerHueco(Especialidad.GENERAL, lunes, 30);
        comprobar("Primer hueco general el lunes: V2 a las 9:00",
                general != null && general.getCodigo().equals("V2")
                        && general.getAgenda().primerHueco(lunes, 30).equals(LocalTime.of(9, 0)));

        Veterinario exotico = clinica.veterinarioConPrimerHueco(Especialidad.EXOTICOS, lunes, 45);
        comprobar("Primer hueco exóticos el lunes: V3 a las 9:00",
                exotico != null && exotico.getCodigo().equals("V3")
                        && exotico.getAgenda().primerHueco(lunes, 45).equals(LocalTime.of(9, 0)));

        Veterinario cirugia = clinica.veterinarioConPrimerHueco(Especialidad.CIRUGIA, martes, 60);
        comprobar("Primer hueco cirugía el martes: V2 a las 11:00",
                cirugia != null && cirugia.getCodigo().equals("V2")
                        && cirugia.getAgenda().primerHueco(martes, 60).equals(LocalTime.of(11, 0)));

        comprobar("El domingo no hay hueco",
                clinica.veterinarioConPrimerHueco(Especialidad.GENERAL, domingo, 30) == null);
    }
    private static final LocalDateTime AHORA_21 = LocalDateTime.of(2026, 10, 21, 9, 0);
    private static final LocalDateTime AHORA_23 = LocalDateTime.of(2026, 10, 23, 9, 0);

    private static void probarDesenlace(Clinica clinica) throws ClinicaException {
        LocalDate d19 = LocalDate.of(2026, 10, 19);
        LocalDate d20 = LocalDate.of(2026, 10, 20);
        LocalDate d21 = LocalDate.of(2026, 10, 21);
        LocalDate d22 = LocalDate.of(2026, 10, 22);

        try {
            clinica.atender("V1", "M001", d19, "notas", AHORA);
            comprobar("Atender una cita que no ha empezado debe fallar", false);
        } catch (ClinicaException e) {
            comprobar("Atender una cita que no ha empezado falla", true);
        }
        try {
            clinica.noPresentado("V1", "M001", d19, AHORA);
            comprobar("Marcar no presentada una cita que no ha empezado debe fallar", false);
        } catch (ClinicaException e) {
            comprobar("Marcar no presentada una cita que no ha empezado falla", true);
        }
        comprobar("Tras los fallos la clínica no cambia",
                clinica.buscarVeterinario("V1").getAgenda().getNumCitas() == 3
                        && clinica.getHistorial().isEmpty());

        CitaVeterinaria cancelada = clinica.cancelar("V1", "M002", d22, AHORA_21);
        comprobar("Cancelar la cita 5: resultado CANCELADA",
                cancelada.getResultado() == Resultado.CANCELADA);
        comprobar("Cancelar no cobra", cancelada.ingreso() == 0);
        comprobar("V1 queda con 2 citas pendientes",
                clinica.buscarVeterinario("V1").getAgenda().getNumCitas() == 2);
        comprobar("El historial tiene 1 cita", clinica.getHistorial().size() == 1);

        try {
            clinica.cancelar("V1", "M004", d21, AHORA_23);
            comprobar("Cancelar una cita que ya ha empezado debe fallar", false);
        } catch (ClinicaException e) {
            comprobar("Cancelar una cita que ya ha empezado falla", true);
        }

        CitaVeterinaria a1 = clinica.atender("V1", "M001", d19, "Esguince leve, reposo", AHORA_23);
        CitaVeterinaria a2 = clinica.atender("V3", "M003", d19, "Sano", AHORA_23);
        CitaVeterinaria a3 = clinica.atender("V2", "M001", d20, "Sin complicaciones", AHORA_23);
        comprobar("Consulta de Toby atendida: 35,00 €",
                a1.getResultado() == Resultado.ATENDIDA
                        && Clinica.euros(a1.ingreso()).equals("35,00 €"));
        comprobar("Consulta de Kiwi atendida: 35,00 €",
                a2.getResultado() == Resultado.ATENDIDA
                        && Clinica.euros(a2.ingreso()).equals("35,00 €"));
        comprobar("Cirugía de Toby atendida: 222,00 €",
                a3.getResultado() == Resultado.ATENDIDA
                        && Clinica.euros(a3.ingreso()).equals("222,00 €"));

        CitaVeterinaria noPresentada = clinica.noPresentado("V1", "M004", d21, AHORA_23);
        comprobar("Luna no presentada: NO_PRESENTADO y no cobra",
                noPresentada.getResultado() == Resultado.NO_PRESENTADO
                        && noPresentada.ingreso() == 0);

        comprobar("No quedan citas pendientes",
                clinica.buscarVeterinario("V1").getAgenda().getNumCitas() == 0
                        && clinica.buscarVeterinario("V2").getAgenda().getNumCitas() == 0
                        && clinica.buscarVeterinario("V3").getAgenda().getNumCitas() == 0);
        comprobar("El historial tiene 5 citas", clinica.getHistorial().size() == 5);
    }
    private static String leerFichero(Path fichero) throws IOException {
        String texto = "";
        try (Scanner in = new Scanner(fichero.toFile())) {
            while (in.hasNextLine()) {
                texto += in.nextLine() + "\n";
            }
        }
        return texto;
    }

    private static void probarInforme(Clinica clinica) throws IOException {
        Path directorio = Path.of("datos-prueba");
        directorio.toFile().mkdirs();

        Path semana = directorio.resolve("informe-semana.txt");
        GestorFicheros.escribirInforme(clinica, LocalDate.of(2026, 10, 19),
                LocalDate.of(2026, 10, 25), semana);
        String texto = leerFichero(semana);
        comprobar("El informe indica el periodo",
                texto.contains("Periodo: 19/10/2026 a 25/10/2026"));
        comprobar("El informe suma 292,00 € de ingresos", texto.contains("292,00 €"));
        comprobar("El informe suma 3 h 15 min de tiempo atendido", texto.contains("3 h 15 min"));
        comprobar("La tasa de no presentados es 25,0 %", texto.contains("25,0 %"));
        comprobar("Ocupación de V1, V2 y V3: 0,8 %, 3,0 % y 1,1 %",
                texto.contains("0,8 %") && texto.contains("3,0 %") && texto.contains("1,1 %"));
        comprobar("Consultas: 70,00 € y cirugías: 222,00 €",
                texto.contains("70,00 €") && texto.contains("222,00 €"));
        comprobar("La mascota con más citas es Toby con 2",
                texto.contains("M001 Toby (Perro) - Ana García: 2 citas"));

        Path vacio = directorio.resolve("informe-vacio.txt");
        GestorFicheros.escribirInforme(clinica, LocalDate.of(2026, 11, 2),
                LocalDate.of(2026, 11, 8), vacio);
        String textoVacio = leerFichero(vacio);
        comprobar("Un periodo sin actividad tiene 0,00 € de ingresos",
                textoVacio.contains("0,00 €"));
        comprobar("Un periodo sin actividad tiene tasa 0,0 %", textoVacio.contains("0,0 %"));
        comprobar("Un periodo sin actividad indica Ninguna mascota", textoVacio.contains("Ninguna"));
    }
    private static boolean contiene(ArrayList<?> lista, Object objeto) {
        for (Object o : lista) {
            if (o == objeto) {
                return true;
            }
        }
        return false;
    }

    private static void probarFicheros(Clinica clinica, String situacion)
            throws IOException, ClinicaException, ArgumentoException {
        Path directorio = Path.of("datos-prueba");
        GestorFicheros.guardar(clinica, directorio);
        Clinica leida = GestorFicheros.cargar(clinica.getNombre(), directorio);

        comprobar("Cargada " + situacion + ": 3 veterinarios y 4 mascotas",
                leida.getVeterinarios().size() == 3 && leida.getMascotas().size() == 4);
        comprobar("Cargada " + situacion + ": mismo historial",
                leida.getHistorial().size() == clinica.getHistorial().size());

        ArrayList<CitaVeterinaria> antes = clinica.citasEntre(LocalDate.MIN, LocalDate.MAX);
        ArrayList<CitaVeterinaria> despues = leida.citasEntre(LocalDate.MIN, LocalDate.MAX);
        comprobar("Cargada " + situacion + ": mismas citas pendientes",
                antes.size() == despues.size());

        boolean compartidos = true;
        for (CitaVeterinaria c : despues) {
            if (!contiene(leida.getMascotas(), c.getMascota())
                    || !contiene(leida.getVeterinarios(), c.getVeterinario())) {
                compartidos = false;
            }
        }
        comprobar("Cargada " + situacion + ": las citas usan la mascota y el veterinario de la clínica",
                compartidos);
    }
    private static boolean consultaRechazada(Clinica clinica, Mascota m, Veterinario v,
                                             LocalDate fecha, LocalTime hora) {
        try {
            clinica.programar(new Consulta(m, v, fecha, hora, "revisión"), AHORA);
            return false;
        } catch (ArgumentoException e) {
            return true;
        } catch (ClinicaException e) {
            return true;
        }
    }

    private static boolean cirugiaRechazada(Clinica clinica, Mascota m, Veterinario v,
                                            LocalDate fecha, LocalTime hora, int duracion) {
        try {
            clinica.programar(new Cirugia(m, v, fecha, hora, duracion, "extirpación"), AHORA);
            return false;
        } catch (ArgumentoException e) {
            return true;
        } catch (ClinicaException e) {
            return true;
        }
    }

    private static void probarNormas(Clinica clinica) throws ArgumentoException {
        Veterinario v1 = clinica.buscarVeterinario("V1");
        Veterinario v2 = clinica.buscarVeterinario("V2");
        Mascota toby = clinica.buscarMascota("M001");
        Mascota kiwi = clinica.buscarMascota("M003");
        Mascota luna = clinica.buscarMascota("M004");
        int antes = clinica.citasEntre(LocalDate.MIN, LocalDate.MAX).size();

        comprobar("No se programa en domingo",
                consultaRechazada(clinica, luna, v1, LocalDate.of(2026, 10, 25), LocalTime.of(10, 0)));
        comprobar("No se programa antes de abrir",
                consultaRechazada(clinica, luna, v1, LocalDate.of(2026, 10, 26), LocalTime.of(8, 30)));
        comprobar("No se programa si acaba después del cierre",
                consultaRechazada(clinica, luna, v1, LocalDate.of(2026, 10, 27), LocalTime.of(19, 45)));
        comprobar("No se programa en el pasado",
                consultaRechazada(clinica, luna, v1, LocalDate.of(2026, 10, 15), LocalTime.of(10, 0)));
        comprobar("Un exótico exige veterinario de exóticos",
                consultaRechazada(clinica, kiwi, v1, LocalDate.of(2026, 10, 28), LocalTime.of(10, 0)));
        comprobar("Una cirugía exige veterinario de cirugía",
                cirugiaRechazada(clinica, toby, v1, LocalDate.of(2026, 10, 28), LocalTime.of(9, 0), 120));
        comprobar("Cirugía: la duración debe ir en tramos de 30 (45 no vale)",
                cirugiaRechazada(clinica, toby, v2, LocalDate.of(2026, 10, 28), LocalTime.of(9, 0), 45));
        comprobar("Cirugía: la duración mínima es 30 (15 no vale)",
                cirugiaRechazada(clinica, toby, v2, LocalDate.of(2026, 10, 28), LocalTime.of(9, 0), 15));
        comprobar("Cirugía: la duración máxima es 240 (270 no vale)",
                cirugiaRechazada(clinica, toby, v2, LocalDate.of(2026, 10, 28), LocalTime.of(9, 0), 270));
        comprobar("Cirugía: no se programa el mismo día",
                cirugiaRechazada(clinica, toby, v2, LocalDate.of(2026, 10, 16), LocalTime.of(12, 0), 60));
        comprobar("Cirugía: debe terminar a las 14:00 como tarde",
                cirugiaRechazada(clinica, toby, v2, LocalDate.of(2026, 10, 28), LocalTime.of(13, 0), 120));
        comprobar("Tras los rechazos la clínica no cambia",
                clinica.citasEntre(LocalDate.MIN, LocalDate.MAX).size() == antes);
    }


    public static void main(String[] args) {
        try {
            Clinica clinica = crearClinica();
            probarProgramacion(clinica);
            probarConsultas(clinica);
            probarNormas(clinica);
            probarFicheros(clinica, "con citas pendientes");
            probarDesenlace(clinica);
            probarInforme(clinica);
            probarFicheros(clinica, "con historial");
        } catch (ArgumentoException e) {
            System.out.println("ERROR inesperado: " + e.getMessage());
        } catch (ClinicaException e) {
            System.out.println("ERROR inesperado: " + e.getMessage());
        } catch (IOException e) {
            System.out.println("ERROR inesperado: " + e.getMessage());
        }


    }
}
