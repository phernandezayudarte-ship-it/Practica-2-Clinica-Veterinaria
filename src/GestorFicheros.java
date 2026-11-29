import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectOutputStream;
import java.nio.file.Path;
import java.io.FileInputStream;
import java.io.ObjectInputStream;
import java.util.ArrayList;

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
}
