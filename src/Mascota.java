import java.io.Serializable;
import java.time.LocalDate;
import java.time.Period;

public class Mascota implements Serializable {

    private String id;
    private String nombre;
    private String propietario;
    private Especie especie;
    private LocalDate nacimiento;
    private int peso;

    public Mascota(String id, String nombre, String propietario, Especie especie, LocalDate nacimiento, int peso) throws ArgumentoException{
        if (id == null || id.isBlank()) {
            throw new ArgumentoException("El identificador no puede estar en blanco");
        }
        if (nombre == null || nombre.isBlank()) {
            throw new ArgumentoException("El nombre no puede estar en blanco");
        }

        if (especie == null) {
            throw new ArgumentoException("La especie no puede ser nula");
        }

        if (peso<=0) {
            throw new ArgumentoException("El peso debe ser mayor que 0");
        }
        if (propietario == null || propietario.isBlank()) {
            throw new ArgumentoException("El propietario no puede estar en blanco");
        }
        if (nacimiento == null) {
            throw new ArgumentoException("La fecha de nacimiento no puede ser nula");
        }
        this.id = id;
        this.nombre = nombre;
        this.propietario = propietario;
        this.especie = especie;
        this.nacimiento = nacimiento;
        this.peso = peso;
    }

    public String getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getPropietario() {
        return propietario;
    }

    public Especie getEspecie() {
        return especie;
    }

    public LocalDate getNacimiento() {
        return nacimiento;
    }

    public int getPeso() {
        return peso;
    }
    public int getEdad(LocalDate hoy) throws ArgumentoException {
        if (hoy == null) {
            throw new ArgumentoException("La fecha no puede ser nula");
        }
        if (hoy.isBefore(nacimiento)) {
            throw new ArgumentoException("La fecha es anterior al nacimiento");
        }
        return Period.between(nacimiento, hoy).getYears();
    }

    @Override
    public String toString() {
        return nombre + " (" + especie + ")";
    }
}
