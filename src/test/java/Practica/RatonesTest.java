package Practica;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class RatonesTest {
    private final LocalDate fecha = LocalDate.of(2026, 3, 14);
    private final Cromosomas macho = new Cromosomas(Ratones.Sexo.MACHO, false, false, true);

    @Test
    void ratonValidoSeCreaConSusDatos() {
        Ratones r = new Ratones("R001", fecha, 25, 37.2f, "sano", macho);
        assertEquals("R001", r.getCodigoReferencia());
        assertEquals(fecha, r.getFechaNacimiento());
        assertEquals(25, r.getPesoEnGramos());
        assertEquals(37.2f, r.getTemperaturaCorporal());
        assertEquals("sano", r.getObservaciones());
        assertEquals(Ratones.Sexo.MACHO, r.getSexo());
        assertTrue(r.esPoligamo());
        assertFalse(r.esEsteril());
    }

    @Test
    void observacionesPuedenEstarVacias() {
        Ratones r = new Ratones("R001", fecha, 25, 37.2f, null, macho);
        assertEquals("", r.getObservaciones());
    }

    @Test
    void temperaturasLimiteSeAceptan() {
        assertDoesNotThrow(() -> new Ratones("A", fecha, 25, 30.0f, "", macho));
        assertDoesNotThrow(() -> new Ratones("B", fecha, 25, 45.0f, "", macho));
    }

    @Test
    void codigoVacioSeRechaza() {
        assertThrows(IllegalArgumentException.class, () -> new Ratones("", fecha, 25, 37f, "", macho));
        assertThrows(IllegalArgumentException.class, () -> new Ratones(null, fecha, 25, 37f, "", macho));
    }

    @Test
    void fechaNulaOFuturaSeRechaza() {
        assertThrows(IllegalArgumentException.class, () -> new Ratones("R", null, 25, 37f, "", macho));
        assertThrows(IllegalArgumentException.class,
                () -> new Ratones("R", LocalDate.now().plusDays(1), 25, 37f, "", macho));
    }

    @Test
    void pesoNoPositivoSeRechaza() {
        assertThrows(IllegalArgumentException.class, () -> new Ratones("R", fecha, 0, 37f, "", macho));
        assertThrows(IllegalArgumentException.class, () -> new Ratones("R", fecha, -5, 37f, "", macho));
    }

    @Test
    void temperaturaFueraDeRangoSeRechaza() {
        assertThrows(IllegalArgumentException.class, () -> new Ratones("R", fecha, 25, 29.9f, "", macho));
        assertThrows(IllegalArgumentException.class, () -> new Ratones("R", fecha, 25, 45.1f, "", macho));
        assertThrows(IllegalArgumentException.class, () -> new Ratones("R", fecha, 25, Float.NaN, "", macho));
    }

    @Test
    void cromosomasNulosSeRechazan() {
        assertThrows(IllegalArgumentException.class, () -> new Ratones("R", fecha, 25, 37f, "", null));
    }

}