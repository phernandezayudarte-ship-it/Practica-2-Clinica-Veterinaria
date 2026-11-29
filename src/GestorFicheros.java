import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectOutputStream;
import java.nio.file.Path;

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
}
