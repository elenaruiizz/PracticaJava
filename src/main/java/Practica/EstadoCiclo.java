package Practica;

import java.util.List;

public class EstadoCiclo {
    private final int ciclo;
    private int total;
    private int machos;
    private int hembras;
    private int machosEsteriles;           // aunque también tengan Y mutado
    private int machosFertilesPoligamos;
    private int machosFertilesNoPoligamos;
    private int hembrasSinMutacion;
    private int hembrasUnXMutado;
    private int hembrasDosXMutados;        // estériles

    /** Cuenta los ratones de la lista. */
    public EstadoCiclo(int ciclo, List<RatonSimulado> poblacion) {
        this.ciclo = ciclo;
        for (RatonSimulado r : poblacion) {
            total++;
            Cromosomas c = r.getCromosomas();
            if (r.esMacho()) {
                machos++;
                if (c.esEsteril()) {
                    machosEsteriles++;
                } else if (c.isMutacionY()) {
                    machosFertilesPoligamos++;
                } else {
                    machosFertilesNoPoligamos++;
                }
            } else {
                hembras++;
                int mutados = (c.isMutacionX1() ? 1 : 0) + (c.isMutacionX2() ? 1 : 0);
                if (mutados == 0) {
                    hembrasSinMutacion++;
                } else if (mutados == 1) {
                    hembrasUnXMutado++;
                } else {
                    hembrasDosXMutados++;
                }
            }
        }
    }

    public int getCiclo() { return ciclo; }
    public int getTotal() { return total; }
    public int getMachos() { return machos; }
    public int getHembras() { return hembras; }
    public int getMachosEsteriles() { return machosEsteriles; }
    public int getMachosFertilesPoligamos() { return machosFertilesPoligamos; }
    public int getMachosFertilesNoPoligamos() { return machosFertilesNoPoligamos; }
    public int getHembrasSinMutacion() { return hembrasSinMutacion; }
    public int getHembrasUnXMutado() { return hembrasUnXMutado; }
    public int getHembrasDosXMutados() { return hembrasDosXMutados; }
}
