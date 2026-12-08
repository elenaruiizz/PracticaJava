package Practica;

public class EscenarioVirtual {
    private final int numRatones;
    private final int pctMachos;
    private final int pctMachosEsteriles;
    private final int pctMachosPoligamos;
    private final int pctXHembraMutado;
    private final int dias;

    public EscenarioVirtual(int numRatones, int pctMachos, int pctMachosEsteriles,
                            int pctMachosPoligamos, int pctXHembraMutado, int dias) {
        if (numRatones < 1 || numRatones > 200) {
            throw new IllegalArgumentException("NR debe estar entre 1 y 200");
        }
        comprobarPorcentaje(pctMachos, "M");
        comprobarPorcentaje(pctMachosEsteriles, "ME");
        comprobarPorcentaje(pctMachosPoligamos, "MP");
        comprobarPorcentaje(pctXHembraMutado, "HE");
        if (!Poblaciones.diasValidos(dias)) {
            throw new IllegalArgumentException("Los días deben ser un múltiplo de 45 entre 45 y 630");
        }
        this.numRatones = numRatones;
        this.pctMachos = pctMachos;
        this.pctMachosEsteriles = pctMachosEsteriles;
        this.pctMachosPoligamos = pctMachosPoligamos;
        this.pctXHembraMutado = pctXHembraMutado;
        this.dias = dias;
    }

    private static void comprobarPorcentaje(int valor, String nombre) {
        if (valor < 0 || valor > 100) {
            throw new IllegalArgumentException(nombre + " debe estar entre 0 y 100");
        }
    }

    public int getNumRatones() { return numRatones; }
    public int getPctMachos() { return pctMachos; }
    public int getPctMachosEsteriles() { return pctMachosEsteriles; }
    public int getPctMachosPoligamos() { return pctMachosPoligamos; }
    public int getPctXHembraMutado() { return pctXHembraMutado; }
    public int getDias() { return dias; }

    @Override
    public String toString() {
        return "NR=" + numRatones + ", M=" + pctMachos + "%, ME=" + pctMachosEsteriles
                + "%, MP=" + pctMachosPoligamos + "%, HE=" + pctXHembraMutado + "%, días=" + dias;
    }
}
