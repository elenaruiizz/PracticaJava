package Practica;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SimuladorTest {
    private static RatonSimulado macho(int id, boolean xMutado, boolean yMutado) {
        return new RatonSimulado(id, 0, Ratones.Sexo.MACHO, xMutado, false, yMutado);
    }

    private static RatonSimulado hembra(int id, boolean x1, boolean x2) {
        return new RatonSimulado(id, 0, Ratones.Sexo.HEMBRA, x1, x2, false);
    }

    private static int tamanoFinal(List<RatonSimulado> inicial, int ciclos, long semilla) {
        return new Simulador(semilla).simular(inicial, ciclos, semilla).getTamanoFinal();
    }

    // ---------- Escenario virtual ----------

    @Test
    void escenarioConDatosInvalidosSeRechaza() {
        assertThrows(IllegalArgumentException.class, () -> new EscenarioVirtual(0, 50, 0, 0, 0, 90));
        assertThrows(IllegalArgumentException.class, () -> new EscenarioVirtual(201, 50, 0, 0, 0, 90));
        assertThrows(IllegalArgumentException.class, () -> new EscenarioVirtual(10, 101, 0, 0, 0, 90));
        assertThrows(IllegalArgumentException.class, () -> new EscenarioVirtual(10, 50, -1, 0, 0, 90));
        assertThrows(IllegalArgumentException.class, () -> new EscenarioVirtual(10, 50, 0, 0, 0, 100));
    }

    @Test
    void porcentajesExtremosMachos() {
        // M = 100, ME = 100, MP = 100: todos machos con X e Y mutados
        List<RatonSimulado> p = new Simulador(1).generarPoblacion(new EscenarioVirtual(50, 100, 100, 100, 0, 90));
        assertEquals(50, p.size());
        for (RatonSimulado r : p) {
            assertTrue(r.esMacho());
            assertTrue(r.getCromosomas().isMutacionX1());
            assertTrue(r.getCromosomas().isMutacionY());
        }
    }

    @Test
    void porcentajesExtremosHembras() {
        // M = 0, HE = 100: todas hembras con los dos X mutados (estériles)
        List<RatonSimulado> p = new Simulador(1).generarPoblacion(new EscenarioVirtual(50, 0, 0, 0, 100, 90));
        for (RatonSimulado r : p) {
            assertFalse(r.esMacho());
            assertTrue(r.esEsteril());
        }
        // HE = 0: ninguna mutación
        p = new Simulador(1).generarPoblacion(new EscenarioVirtual(50, 0, 0, 0, 0, 90));
        for (RatonSimulado r : p) {
            assertFalse(r.getCromosomas().isMutacionX1() || r.getCromosomas().isMutacionX2());
        }
    }

    // ---------- Determinismo ----------

    @Test
    void mismaSemillaMismoResultado() {
        EscenarioVirtual e = new EscenarioVirtual(30, 50, 20, 30, 20, 270);
        Simulador s1 = new Simulador(99);
        Simulador s2 = new Simulador(99);
        ResultadoRepeticion r1 = s1.simular(s1.generarPoblacion(e), 6, 99);
        ResultadoRepeticion r2 = s2.simular(s2.generarPoblacion(e), 6, 99);
        assertEquals(r1.getEstados().size(), r2.getEstados().size());
        for (int i = 0; i < r1.getEstados().size(); i++) {
            assertEquals(r1.getEstados().get(i).getTotal(), r2.getEstados().get(i).getTotal());
            assertEquals(r1.getEstados().get(i).getMachos(), r2.getEstados().get(i).getMachos());
        }
    }

    // ---------- Familias ----------

    @Test
    void unMachoNoPoligamoSoloFormaUnaFamilia() {
        // 1 macho fértil sin poligamia y 5 hembras fértiles: una sola familia de 1 hembra (caso A, 2-9 crías)
        for (long semilla = 0; semilla < 200; semilla++) {
            List<RatonSimulado> inicial = new ArrayList<>();
            inicial.add(macho(0, false, false));
            for (int i = 1; i <= 5; i++) {
                inicial.add(hembra(i, false, false));
            }
            int crias = tamanoFinal(inicial, 1, semilla) - 6;
            assertTrue(crias >= 2 && crias <= 9, "semilla " + semilla + ": " + crias + " crías");
        }
    }

    @Test
    void cadaRatonEnUnaSolaFamiliaPorCiclo() {
        // 3 machos fértiles sin poligamia y 3 hembras: 3 familias de 1 hembra, como máximo 3 x 9 crías
        for (long semilla = 0; semilla < 200; semilla++) {
            List<RatonSimulado> inicial = new ArrayList<>();
            for (int i = 0; i < 3; i++) {
                inicial.add(macho(i, false, false));
                inicial.add(hembra(10 + i, false, false));
            }
            int crias = tamanoFinal(inicial, 1, semilla) - 6;
            assertTrue(crias >= 6 && crias <= 27, "semilla " + semilla + ": " + crias + " crías");
        }
    }

    // ---------- Herencia ----------

    @Test
    void criasHeredanUnCromosomaDeCadaProgenitor() {
        Simulador s = new Simulador(5);
        RatonSimulado padre = macho(0, true, true);      // X e Y mutados
        RatonSimulado madre = hembra(1, true, true);     // los dos X mutados
        for (int i = 0; i < 200; i++) {
            Cromosomas c = s.crearCria(padre, madre, 1).getCromosomas();
            if (c.getSexo() == Ratones.Sexo.HEMBRA) {
                assertTrue(c.isMutacionX1() && c.isMutacionX2());   // X de la madre + X del padre
            } else {
                assertTrue(c.isMutacionX1() && c.isMutacionY());    // X de la madre + Y del padre
            }
        }
    }

    @Test
    void noAparecenMutacionesNuevas() {
        Simulador s = new Simulador(5);
        RatonSimulado padre = macho(0, false, false);
        RatonSimulado madre = hembra(1, false, false);
        boolean hayMacho = false;
        boolean hayHembra = false;
        for (int i = 0; i < 200; i++) {
            RatonSimulado cria = s.crearCria(padre, madre, 1);
            Cromosomas c = cria.getCromosomas();
            assertFalse(c.isMutacionX1() || c.isMutacionX2() || c.isMutacionY());
            if (cria.esMacho()) hayMacho = true; else hayHembra = true;
        }
        assertTrue(hayMacho && hayHembra);   // salen de los dos sexos
    }

    // ---------- Esterilidad y ausencia de reproductores ----------

    @Test
    void hembrasEsterilesNoTienenCrias() {
        List<RatonSimulado> inicial = new ArrayList<>();
        inicial.add(macho(0, false, false));
        inicial.add(hembra(1, true, true));
        assertEquals(2, tamanoFinal(inicial, 5, 3));
    }

    @Test
    void sinMachosFertilesNoHayCrias() {
        // macho estéril y ningún otro macho fértil: el caso C no puede dar padre
        List<RatonSimulado> inicial = new ArrayList<>();
        inicial.add(macho(0, true, false));
        inicial.add(hembra(1, false, false));
        assertEquals(2, tamanoFinal(inicial, 5, 3));
    }

    @Test
    void poblacionDeUnSoloSexoNoCrece() {
        List<RatonSimulado> inicial = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            inicial.add(hembra(i, false, false));
        }
        assertEquals(4, tamanoFinal(inicial, 3, 1));
    }

    @Test
    void poblacionVaciaDaEvolucionCero() {
        ResultadoRepeticion r = new Simulador(1).simular(new ArrayList<>(), 3, 1);
        assertEquals(4, r.getEstados().size());   // ciclos 0, 1, 2 y 3
        assertEquals(0, r.getTamanoFinal());
        assertFalse(r.isTruncada());
    }

    // ---------- Madurez ----------

    @Test
    void madurezDosCiclosDespuesDeNacer() {
        RatonSimulado inicial = macho(0, false, false);
        assertTrue(inicial.esAdulto(1));
        RatonSimulado cria = new RatonSimulado(1, 1, Ratones.Sexo.MACHO, false, false, false);
        assertFalse(cria.esAdulto(2));
        assertTrue(cria.esAdulto(3));
    }

    @Test
    void criasNoSeReproducenEnElCicloSiguiente() {
        // 1 pareja fértil: en el ciclo 2 solo se reproduce la pareja inicial (otra vez 2-9 crías)
        for (long semilla = 0; semilla < 100; semilla++) {
            List<RatonSimulado> inicial = new ArrayList<>();
            inicial.add(macho(0, false, false));
            inicial.add(hembra(1, false, false));
            List<EstadoCiclo> e = new Simulador(semilla).simular(inicial, 2, semilla).getEstados();
            int nacidasCiclo2 = e.get(2).getTotal() - e.get(1).getTotal();
            assertTrue(nacidasCiclo2 >= 2 && nacidasCiclo2 <= 9);
        }
    }

    // ---------- Límite de seguridad ----------

    @Test
    void seDetieneAlSuperarElLimite() {
        Simulador s = new Simulador(1);
        ResultadoRepeticion r = s.simular(s.generarPoblacion(new EscenarioVirtual(200, 50, 0, 100, 0, 630)), 14, 1);
        assertTrue(r.isTruncada());
        assertTrue(r.getTamanoFinal() <= Simulador.LIMITE_INDIVIDUOS);
        assertTrue(r.getEstados().size() < 15);   // no llega a los 14 ciclos
    }

    // ---------- La simulación no toca la población registrada ----------

    @Test
    void simularNoModificaLaPoblacionRegistrada() {
        Poblaciones p = new Poblaciones("A", "B", 90);
        p.aniadirRaton(new Ratones("R1", LocalDate.of(2026, 1, 1), 20, 37f, "",
                new Cromosomas(Ratones.Sexo.MACHO, false, false, false)));
        p.aniadirRaton(new Ratones("R2", LocalDate.of(2026, 1, 1), 20, 37f, "",
                new Cromosomas(Ratones.Sexo.HEMBRA, false, false, false)));
        Simulador s = new Simulador(1);
        s.simular(s.copiarPoblacion(p), 4, 1);
        assertEquals(2, p.getRatones().size());
    }

}