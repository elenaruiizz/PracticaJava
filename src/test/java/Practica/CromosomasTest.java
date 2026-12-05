package Practica;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CromosomasTest {
    @Test
    void machoConXMutadoEsEsteril() {
        Cromosomas c = new Cromosomas(Ratones.Sexo.MACHO, true, false, false);
        assertTrue(c.esEsteril());
    }

    @Test
    void machoConXNormalNoEsEsteril() {
        Cromosomas c = new Cromosomas(Ratones.Sexo.MACHO, false, false, true);
        assertFalse(c.esEsteril());
    }

    @Test
    void hembraConUnSoloXMutadoNoEsEsteril() {
        assertFalse(new Cromosomas(Ratones.Sexo.HEMBRA, true, false, false).esEsteril());
        assertFalse(new Cromosomas(Ratones.Sexo.HEMBRA, false, true, false).esEsteril());
    }

    @Test
    void hembraConLosDosXMutadosEsEsteril() {
        assertTrue(new Cromosomas(Ratones.Sexo.HEMBRA, true, true, false).esEsteril());
    }

    @Test
    void hembraSinMutacionesNoEsEsteril() {
        assertFalse(new Cromosomas(Ratones.Sexo.HEMBRA, false, false, false).esEsteril());
    }

    @Test
    void poligamiaSoloEnMachosConYMutado() {
        assertTrue(new Cromosomas(Ratones.Sexo.MACHO, false, false, true).esPoligamo());
        assertFalse(new Cromosomas(Ratones.Sexo.MACHO, false, false, false).esPoligamo());
        assertFalse(new Cromosomas(Ratones.Sexo.HEMBRA, true, true, false).esPoligamo());
    }

    @Test
    void machoConDosXSeRechaza() {
        assertThrows(IllegalArgumentException.class,
                () -> new Cromosomas(Ratones.Sexo.MACHO, false, true, false));
    }

    @Test
    void hembraConYSeRechaza() {
        assertThrows(IllegalArgumentException.class,
                () -> new Cromosomas(Ratones.Sexo.HEMBRA, false, false, true));
    }

    @Test
    void sexoNuloSeRechaza() {
        assertThrows(IllegalArgumentException.class,
                () -> new Cromosomas(null, false, false, false));
    }

}