package Practica;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class PoblacionesTest {
    private Poblaciones poblacion;
    private final LocalDate fecha = LocalDate.of(2026, 3, 14);
    private final Cromosomas macho = new Cromosomas(Ratones.Sexo.MACHO, false, false, false);
    private final Cromosomas hembra = new Cromosomas(Ratones.Sexo.HEMBRA, true, true, false);

    @BeforeEach
    void preparar() {
        poblacion = new Poblaciones("Población A", "Ana", 135);
    }

    private Ratones raton(String codigo) {
        return new Ratones(codigo, fecha, 25, 37f, "", macho);
    }

    // ---------- Creación ----------

    @Test
    void poblacionNuevaEmpiezaVacia() {
        assertEquals("Población A", poblacion.getNombre());
        assertEquals("Ana", poblacion.getResponsable());
        assertEquals(135, poblacion.getDiasPermanencia());
        assertTrue(poblacion.estaVacia());
    }

    @Test
    void diasLimiteSeAceptan() {
        assertDoesNotThrow(() -> new Poblaciones("A", "B", 45));
        assertDoesNotThrow(() -> new Poblaciones("A", "B", 630));
    }

    @Test
    void diasFueraDeRangoSeRechazan() {
        assertThrows(IllegalArgumentException.class, () -> new Poblaciones("A", "B", 0));
        assertThrows(IllegalArgumentException.class, () -> new Poblaciones("A", "B", 46));
        assertThrows(IllegalArgumentException.class, () -> new Poblaciones("A", "B", 675));
    }

    @Test
    void nombreOResponsableVacioSeRechaza() {
        assertThrows(IllegalArgumentException.class, () -> new Poblaciones("", "B", 45));
        assertThrows(IllegalArgumentException.class, () -> new Poblaciones("A", " ", 45));
        assertThrows(IllegalArgumentException.class, () -> new Poblaciones(null, "B", 45));
    }

    // ---------- Añadir y duplicados ----------

    @Test
    void anadirRatonNuevo() {
        assertTrue(poblacion.aniadirRaton(raton("R1")));
        assertEquals(1, poblacion.getRatones().size());
    }

    @Test
    void codigoRepetidoSeRechaza() {
        poblacion.aniadirRaton(raton("R1"));
        assertFalse(poblacion.aniadirRaton(raton("R1")));
        assertEquals(1, poblacion.getRatones().size());
    }

    // ---------- Buscar ----------

    @Test
    void buscarRatonExistente() {
        Ratones r = raton("R1");
        poblacion.aniadirRaton(r);
        assertSame(r, poblacion.buscarRatones("R1"));
    }

    @Test
    void buscarRatonInexistenteDevuelveNull() {
        poblacion.aniadirRaton(raton("R1"));
        assertNull(poblacion.buscarRatones("R99"));
    }

    // ---------- Eliminar ----------

    @Test
    void eliminarRatonExistente() {
        poblacion.aniadirRaton(raton("R1"));
        assertTrue(poblacion.eliminarRaton("R1"));
        assertTrue(poblacion.estaVacia());
    }

    @Test
    void eliminarRatonInexistenteNoCambiaNada() {
        poblacion.aniadirRaton(raton("R1"));
        assertFalse(poblacion.eliminarRaton("R99"));
        assertEquals(1, poblacion.getRatones().size());
    }

    // ---------- Modificar ----------

    @Test
    void modificarDatosYCodigo() {
        poblacion.aniadirRaton(raton("R1"));
        assertTrue(poblacion.modificarRatones("R1", "R9", fecha, 30, 38f, "nota", macho));
        assertNull(poblacion.buscarRatones("R1"));
        Ratones r = poblacion.buscarRatones("R9");
        assertNotNull(r);
        assertEquals(30, r.getPesoEnGramos());
        assertEquals("nota", r.getObservaciones());
    }

    @Test
    void modificarSexoConCromosomasValidos() {
        poblacion.aniadirRaton(raton("R1"));
        poblacion.modificarRatones("R1", "R1", fecha, 25, 37f, "", hembra);
        Ratones r = poblacion.buscarRatones("R1");
        assertEquals(Ratones.Sexo.HEMBRA, r.getSexo());
        assertTrue(r.esEsteril());
    }

    @Test
    void modificarRatonInexistenteDevuelveFalse() {
        assertFalse(poblacion.modificarRatones("R99", "R99", fecha, 25, 37f, "", macho));
    }

    @Test
    void modificarACodigoDeOtroRatonSeRechaza() {
        poblacion.aniadirRaton(raton("R1"));
        poblacion.aniadirRaton(raton("R2"));
        assertThrows(IllegalArgumentException.class,
                () -> poblacion.modificarRatones("R1", "R2", fecha, 25, 37f, "", macho));
        assertNotNull(poblacion.buscarRatones("R1"));   // R1 sigue igual
    }

    @Test
    void modificacionInvalidaNoCambiaElRaton() {
        poblacion.aniadirRaton(raton("R1"));
        assertThrows(IllegalArgumentException.class,
                () -> poblacion.modificarRatones("R1", "R1", fecha, -3, 37f, "", hembra));
        Ratones r = poblacion.buscarRatones("R1");
        assertEquals(25, r.getPesoEnGramos());           // el peso no ha cambiado
        assertEquals(Ratones.Sexo.MACHO, r.getSexo());   // el sexo tampoco
    }
    // ---------- Entrega 2: ordenación ----------

    private Ratones raton(String codigo, LocalDate nacimiento, int peso) {
        return new Ratones(codigo, nacimiento, peso, 37f, "", macho);
    }

    private void anadirParaOrdenar() {
        poblacion.aniadirRaton(raton("R3", LocalDate.of(2026, 1, 10), 20));
        poblacion.aniadirRaton(raton("R1", LocalDate.of(2026, 2, 1), 30));
        poblacion.aniadirRaton(raton("R2", LocalDate.of(2026, 1, 10), 30));   // misma fecha que R3, mismo peso que R1
    }

    private String codigos(java.util.List<Ratones> lista) {
        StringBuilder sb = new StringBuilder();
        for (Ratones r : lista) {
            sb.append(r.getCodigoReferencia()).append(' ');
        }
        return sb.toString().trim();
    }

    @Test
    void ordenarPorReferencia() {
        anadirParaOrdenar();
        assertEquals("R1 R2 R3", codigos(poblacion.ratonesOrdenados(1)));
    }

    @Test
    void ordenarPorNacimientoDesempataPorReferencia() {
        anadirParaOrdenar();
        assertEquals("R2 R3 R1", codigos(poblacion.ratonesOrdenados(2)));   // R2 y R3 misma fecha
    }

    @Test
    void ordenarPorPesoDeMayorAMenorDesempataPorReferencia() {
        anadirParaOrdenar();
        assertEquals("R1 R2 R3", codigos(poblacion.ratonesOrdenados(3)));   // R1 y R2 pesan 30
    }

    @Test
    void ordenarNoCambiaLaListaOriginal() {
        anadirParaOrdenar();
        poblacion.ratonesOrdenados(1);
        assertEquals("R3 R1 R2", codigos(poblacion.getRatones()));   // sigue en orden de inserción
    }

    @Test
    void criterioDeOrdenacionInvalidoSeRechaza() {
        assertThrows(IllegalArgumentException.class, () -> poblacion.ratonesOrdenados(4));
    }


    @Test
    void modificarDatosDeLaPoblacion() {
        poblacion.modificarDatos("Nueva", "Luis", 90);
        assertEquals("Nueva", poblacion.getNombre());
        assertEquals("Luis", poblacion.getResponsable());
        assertEquals(90, poblacion.getDiasPermanencia());
    }

    @Test
    void modificacionInvalidaDeLaPoblacionNoCambiaNada() {
        assertThrows(IllegalArgumentException.class, () -> poblacion.modificarDatos("Nueva", "Luis", 100));
        assertEquals("Población A", poblacion.getNombre());
        assertEquals(135, poblacion.getDiasPermanencia());
    }

}