package Practica;

/**
 * Raton usado solo en la simulacion
 */
public class RatonSimulado {
    private final int id;
    private final int cicloNacimiento;    // 0 = estaba en la población inicial
    private final Cromosomas cromosomas;

    public RatonSimulado(int id, int cicloNacimiento, Cromosomas cromosomas) {
        if (cromosomas == null) {
            throw new IllegalArgumentException("Los cromosomas no pueden estar vacíos");
        }
        this.id = id;
        this.cicloNacimiento = cicloNacimiento;
        this.cromosomas = cromosomas;
    }

    /** Sobrecarga: crea el ratón indicando solo el sexo y las mutaciones. */
    public RatonSimulado(int id, int cicloNacimiento, Ratones.Sexo sexo,
                         boolean mutacionX1, boolean mutacionX2, boolean mutacionY) {
        this(id, cicloNacimiento, new Cromosomas(sexo, mutacionX1, mutacionX2, mutacionY));
    }

    /**
     * Los ratones iniciales (ciclo 0) son adultos desde el ciclo 1.
     * Los nacidos en el ciclo k pueden reproducirse a partir del ciclo k + 2.
     */
    public boolean esAdulto(int ciclo) {
        return cicloNacimiento == 0 || ciclo >= cicloNacimiento + 2;
    }

    public int getId() { return id; }
    public int getCicloNacimiento() { return cicloNacimiento; }
    public Cromosomas getCromosomas() { return cromosomas; }
    public Ratones.Sexo getSexo() { return cromosomas.getSexo(); }
    public boolean esMacho() { return cromosomas.getSexo() == Ratones.Sexo.MACHO; }
    public boolean esEsteril() { return cromosomas.esEsteril(); }
    public boolean esPoligamo() { return cromosomas.esPoligamo(); }
}
