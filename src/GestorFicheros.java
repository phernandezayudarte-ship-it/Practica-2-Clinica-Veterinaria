import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectOutputStream;
import java.nio.file.Path;
import java.io.FileInputStream;
import java.io.ObjectInputStream;
import java.util.ArrayList;
import java.io.PrintWriter;
import java.time.LocalDate;

public class GestorFicheros {

    public static final String FICHERO = "clinica.dat";

    private GestorFicheros() {
    }

    public static void guardar(Clinica clinica, Path directorio) throws IOException {
        directorio.toFile().mkdirs();
        try (ObjectOutputStream out = new ObjectOutputStream(
                new FileOutputStream(directorio.resolve(FICHERO).toFile()))) {
            out.writeObject(clinica.getVeterinarios());
            out.writeObject(clinica.getMascotas());
            out.writeObject(clinica.getHistorial());
        }
    }
    public static Clinica cargar(String nombre, Path directorio)
            throws IOException, ClinicaException {
        try (ObjectInputStream in = new ObjectInputStream(
                new FileInputStream(directorio.resolve(FICHERO).toFile()))) {
            Object vets = in.readObject();
            Object masc = in.readObject();
            Object hist = in.readObject();
            if (!(vets instanceof ArrayList) || !(masc instanceof ArrayList)
                    || !(hist instanceof ArrayList)) {
                throw new ClinicaException("El fichero de datos no tiene el formato esperado");
            }
            Clinica clinica = new Clinica(nombre);
            for (Object o : (ArrayList<?>) vets) {
                if (!(o instanceof Veterinario)) {
                    throw new ClinicaException("El fichero de datos no tiene el formato esperado");
                }
                clinica.addVeterinario((Veterinario) o);
            }
            for (Object o : (ArrayList<?>) masc) {
                if (!(o instanceof Mascota)) {
                    throw new ClinicaException("El fichero de datos no tiene el formato esperado");
                }
                clinica.addMascota((Mascota) o);
            }
            for (Object o : (ArrayList<?>) hist) {
                if (!(o instanceof CitaVeterinaria)) {
                    throw new ClinicaException("El fichero de datos no tiene el formato esperado");
                }
                clinica.addHistorial((CitaVeterinaria) o);
            }
            return clinica;
        } catch (ClassNotFoundException e) {
            throw new ClinicaException("El fichero de datos está dañado o es de otra versión");
        }
    }

    private static final String RAYA =
            "======================================================================";

    private static String fecha(LocalDate d) {
        return String.format("%02d/%02d/%d", d.getDayOfMonth(), d.getMonthValue(), d.getYear());
    }

    private static String tiempo(int minutos) {
        return (minutos / 60) + " h " + (minutos % 60) + " min";
    }

    private static String porcentaje(double valor) {
        return String.format("%.1f %%", valor).replace('.', ',');
    }

    public static void escribirInforme(Clinica clinica, LocalDate desde, LocalDate hasta,
                                       Path fichero) throws IOException {
        ArrayList<CitaVeterinaria> citas = clinica.historialEntre(desde, hasta);
        int atendidas = 0;
        int noPresentados = 0;
        int canceladas = 0;
        int minutos = 0;
        int ingresos = 0;
        for (CitaVeterinaria c : citas) {
            if (c.getResultado() == Resultado.ATENDIDA) {
                atendidas++;
                minutos += c.getDuracion();
                ingresos += c.ingreso();
            } else if (c.getResultado() == Resultado.NO_PRESENTADO) {
                noPresentados++;
            } else {
                canceladas++;
            }
        }
        double tasa = 0;
        if (atendidas + noPresentados > 0) {
            tasa = 100.0 * noPresentados / (atendidas + noPresentados);
        }

        try (PrintWriter out = new PrintWriter(fichero.toFile())) {
            out.println(RAYA);
            out.println("INFORME DE ACTIVIDAD - " + clinica.getNombre());
            out.println("Periodo: " + fecha(desde) + " a " + fecha(hasta));
            out.println(RAYA);
            out.println();
            out.println("RESUMEN");
            out.printf("  %-30s %12s%n", "Citas atendidas", atendidas);
            out.printf("  %-30s %12s%n", "No presentados", noPresentados);
            out.printf("  %-30s %12s%n", "Canceladas", canceladas);
            out.printf("  %-30s %12s%n", "Tasa de no presentados", porcentaje(tasa));
            out.printf("  %-30s %12s%n", "Tiempo atendido", tiempo(minutos));
            out.printf("  %-30s %12s%n", "INGRESOS", Clinica.euros(ingresos));

            int dias = 0;
            for (LocalDate d = desde; !d.isAfter(hasta); d = d.plusDays(1)) {
                if (Clinica.abre(d)) {
                    dias++;
                }
            }
            int jornada = (Clinica.CIERRE.getHour() - Clinica.APERTURA.getHour()) * 60;

            out.println();
            out.println("ACTIVIDAD POR VETERINARIO");
            out.printf("  %-6s %-20s %9s %12s %10s %12s%n",
                    "Cód.", "Nombre", "Atendidas", "Tiempo", "Ocupación", "Ingresos");
            for (Veterinario v : clinica.getVeterinarios()) {
                int atendidasV = 0;
                int minutosV = 0;
                int ingresosV = 0;
                for (CitaVeterinaria c : citas) {
                    if (c.getResultado() == Resultado.ATENDIDA
                            && c.getVeterinario().getCodigo().equals(v.getCodigo())) {
                        atendidasV++;
                        minutosV += c.getDuracion();
                        ingresosV += c.ingreso();
                    }
                }
                double ocupacion = 0;
                if (dias > 0) {
                    ocupacion = 100.0 * minutosV / (dias * jornada);
                }
                out.printf("  %-6s %-20s %9s %12s %10s %12s%n", v.getCodigo(), v.getNombre(),
                        atendidasV, tiempo(minutosV), porcentaje(ocupacion), Clinica.euros(ingresosV));
            }

            int consultas = 0;
            int ingresosConsultas = 0;
            int cirugias = 0;
            int ingresosCirugias = 0;
            int perros = 0;
            int gatos = 0;
            int exoticos = 0;
            for (CitaVeterinaria c : citas) {
                if (c.getResultado() == Resultado.ATENDIDA) {
                    if (c instanceof Cirugia) {
                        cirugias++;
                        ingresosCirugias += c.ingreso();
                    } else {
                        consultas++;
                        ingresosConsultas += c.ingreso();
                    }
                    Especie especie = c.getMascota().getEspecie();
                    if (especie == Especie.PERRO) {
                        perros++;
                    } else if (especie == Especie.GATO) {
                        gatos++;
                    } else {
                        exoticos++;
                    }
                }
            }

            out.println();
            out.println("CITAS ATENDIDAS POR TIPO");
            out.printf("  %-12s %4d %12s%n", "Consulta", consultas, Clinica.euros(ingresosConsultas));
            out.printf("  %-12s %4d %12s%n", "Cirugía", cirugias, Clinica.euros(ingresosCirugias));

            out.println();
            out.println("CITAS ATENDIDAS POR ESPECIE");
            out.printf("  %-12s %4d%n", "Perro", perros);
            out.printf("  %-12s %4d%n", "Gato", gatos);
            out.printf("  %-12s %4d%n", "Exótico", exoticos);

            Mascota mejor = null;
            int mejorCitas = 0;
            for (Mascota m : clinica.getMascotas()) {
                int n = 0;
                for (CitaVeterinaria c : citas) {
                    if (c.getResultado() == Resultado.ATENDIDA
                            && c.getMascota().getId().equals(m.getId())) {
                        n++;
                    }
                }
                if (n > mejorCitas) {
                    mejor = m;
                    mejorCitas = n;
                }
            }
            out.println();
            out.println("MASCOTA CON MÁS CITAS ATENDIDAS");
            if (mejor == null) {
                out.println("  Ninguna");
            } else {
                out.println("  " + mejor.getId() + " " + mejor + " - " + mejor.getPropietario()
                        + ": " + mejorCitas + " citas");
            }
        }
    }

}
