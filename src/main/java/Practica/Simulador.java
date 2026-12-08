package Practica;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * No lee del teclado ni escribe en pantalla: se puede usar desde los tests.
 * Cada repetición usa su propio Random
 */
public class Simulador {
    public static final int LIMITE_INDIVIDUOS = 20000;
    public static final int DIAS_POR_CICLO = 45;

    //  valores posibles y su probabilidad en %
    private static final int[] CRIAS_A = {2, 3, 4, 5, 6, 7, 8, 9};
    private static final int[] PROB_A  = {5, 10, 15, 20, 20, 15, 10, 5};
    private static final int[] CRIAS_B = {2, 3, 4, 5, 6, 7, 8};
    private static final int[] PROB_B  = {10, 15, 20, 15, 15, 20, 5};
    private static final int[] CRIAS_C = {2, 3, 4, 5, 6};
    private static final int[] PROB_C  = {15, 20, 35, 20, 10};

    private final Random random;
    private int siguienteId;   // identificador interno único de cada ratón simulado

    public Simulador(long semilla) {
        this.random = new Random(semilla);
    }

    /**
     * @param poblacion
     * @return Copias de trabajo de los ratones registrados. Los Ratones originales no se tocan
     */
    public List<RatonSimulado> copiarPoblacion(Poblaciones poblacion) {
        ArrayList<RatonSimulado> copia = new ArrayList<>();
        for (Ratones r : poblacion.getRatones()) {
            copia.add(new RatonSimulado(siguienteId++, 0, r.getCromosomas()));
        }
        return copia;
    }

    /**
     * @param e
     * @return Genera una población virtual decidiendo al azar el sexo y las mutaciones de cada ratón.
     */
    public List<RatonSimulado> generarPoblacion(EscenarioVirtual e) {
        ArrayList<RatonSimulado> generada = new ArrayList<>();
        for (int i = 0; i < e.getNumRatones(); i++) {
            if (probabilidad(e.getPctMachos())) {
                boolean x = probabilidad(e.getPctMachosEsteriles());
                boolean y = probabilidad(e.getPctMachosPoligamos());
                generada.add(new RatonSimulado(siguienteId++, 0, Ratones.Sexo.MACHO, x, false, y));
            } else {
                boolean x1 = probabilidad(e.getPctXHembraMutado());
                boolean x2 = probabilidad(e.getPctXHembraMutado());
                generada.add(new RatonSimulado(siguienteId++, 0, Ratones.Sexo.HEMBRA, x1, x2, false));
            }
        }
        return generada;
    }
    private boolean probabilidad(int porcentaje) {
        return random.nextInt(100) < porcentaje;
    }

    /**
     * @param inicial
     * @param ciclos
     * @param semilla
     * @return Ejecuta una repetición: registra el ciclo 0 y el final de cada ciclo.
     * Se detiene antes si se superaría el límite de 20 000 individuos.
     */
    public ResultadoRepeticion simular(List<RatonSimulado> inicial, int ciclos, long semilla) {
        ResultadoRepeticion resultado = new ResultadoRepeticion(semilla);
        ArrayList<RatonSimulado> poblacion = new ArrayList<>(inicial);
        resultado.anadirEstado(new EstadoCiclo(0, poblacion));

        for (int ciclo = 1; ciclo <= ciclos; ciclo++) {
            List<RatonSimulado> crias = simularCiclo(poblacion, ciclo);
            if (crias == null) {               // se pasaría del límite
                resultado.marcarTruncada();
                return resultado;              // sin añadir la generación parcial
            }
            poblacion.addAll(crias);
            resultado.anadirEstado(new EstadoCiclo(ciclo, poblacion));
        }
        return resultado;
    }

    /** Un ciclo: forma familias con los adultos y calcula las crías de cada hembra
     * @param poblacion
     * @param ciclo
     * @return
     */
    List<RatonSimulado> simularCiclo(List<RatonSimulado> poblacion, int ciclo) {
        // Adultos disponibles de cada sexo, y machos adultos fértiles (posibles padres alternativos)
        ArrayList<RatonSimulado> machos = new ArrayList<>();
        ArrayList<RatonSimulado> hembras = new ArrayList<>();
        ArrayList<RatonSimulado> machosFertiles = new ArrayList<>();
        for (RatonSimulado r : poblacion) {
            if (r.esAdulto(ciclo)) {
                if (r.esMacho()) {
                    machos.add(r);
                    if (!r.esEsteril()) {
                        machosFertiles.add(r);
                    }
                } else {
                    hembras.add(r);
                }
            }
        }

        ArrayList<RatonSimulado> crias = new ArrayList<>();
        // Mientras quede al menos un macho y una hembra sin asignar
        while (!machos.isEmpty() && !hembras.isEmpty()) {
            // remove(índice al azar) = elegir sin reemplazamiento: ya no puede volver a salir
            RatonSimulado macho = machos.remove(random.nextInt(machos.size()));
            ArrayList<RatonSimulado> familia = new ArrayList<>();
            familia.add(hembras.remove(random.nextInt(hembras.size())));

            if (macho.getCromosomas().isMutacionY()) {        // tiene la mutación de poligamia
                while (true) {
                    if (random.nextInt(10) < 5) {
                        break;                                 // 0..4: la familia se cierra
                    }
                    if (hembras.isEmpty()) {
                        break;                                 // no quedan hembras
                    }
                    familia.add(hembras.remove(random.nextInt(hembras.size())));
                }
            }

            for (RatonSimulado madre : familia) {
                anadirCamada(macho, familia.size(), madre, machosFertiles, ciclo, crias);
                if (poblacion.size() + crias.size() > LIMITE_INDIVIDUOS) {
                    return null;
                }
            }
        }
        return crias;
    }

    /** Calcula la camada de una hembra  y añade las crías a la lista
     * @param macho
     * @param hembrasEnFamilia
     * @param madre
     * @param machosFertiles
     * @param ciclo
     * @param crias
     */
    private void anadirCamada(RatonSimulado macho, int hembrasEnFamilia, RatonSimulado madre,
                              List<RatonSimulado> machosFertiles, int ciclo,
                              List<RatonSimulado> crias) {
        if (madre.esEsteril()) {
            return;                                            // hembra estéril: 0 crías
        }
        RatonSimulado padre;
        int numCrias;
        if (!macho.esEsteril()) {
            padre = macho;
            if (hembrasEnFamilia == 1) {
                numCrias = sortear(CRIAS_A, PROB_A);           // caso A
            } else {
                numCrias = sortear(CRIAS_B, PROB_B);           // caso B
            }
        } else {                                               // caso C: macho estéril
            if (machosFertiles.isEmpty()) {
                return;                                        // no hay padre posible
            }
            if (!probabilidad(20)) {
                return;                                        // 80 %: sin descendencia
            }
            padre = machosFertiles.get(random.nextInt(machosFertiles.size()));
            numCrias = sortear(CRIAS_C, PROB_C);
        }
        for (int i = 0; i < numCrias; i++) {
            crias.add(crearCria(padre, madre, ciclo));
        }
    }

    /** Elige un valor según sus probabilidades
     * @param valores
     * @param porcentajes
     * @return
     */
    private int sortear(int[] valores, int[] porcentajes) {
        int r = random.nextInt(100);
        int acumulado = 0;
        for (int i = 0; i < valores.length; i++) {
            acumulado += porcentajes[i];
            if (r < acumulado) {
                return valores[i];
            }
        }
        return valores[valores.length - 1];
    }

    /** Herencia : el padre da su X o su Y (50 %) y la madre uno de sus dos X (50 %).
     * Cada cromosoma conserva su mutación; no aparecen mutaciones nuevas.
     * @param padre
     * @param madre
     * @param ciclo
     * @return
     */
    RatonSimulado crearCria(RatonSimulado padre, RatonSimulado madre, int ciclo) {
        Cromosomas p = padre.getCromosomas();
        Cromosomas m = madre.getCromosomas();
        boolean padreDaX = random.nextBoolean();
        boolean xMadre = random.nextBoolean() ? m.isMutacionX1() : m.isMutacionX2();
        if (padreDaX) {
            // Hembra XX: un X de la madre y el único X del padre
            return new RatonSimulado(siguienteId++, ciclo, Ratones.Sexo.HEMBRA, xMadre, p.isMutacionX1(), false);
        } else {
            // Macho XY: el X de la madre y el Y del padre
            return new RatonSimulado(siguienteId++, ciclo, Ratones.Sexo.MACHO, xMadre, false, p.isMutacionY());
        }
    }


}
