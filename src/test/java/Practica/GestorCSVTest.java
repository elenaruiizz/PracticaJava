package Practica;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class GestorCSVTest {
    private static final String CABECERA =
            "tipo;nombrePoblacion;responsable;dias;codigo;fechaNacimiento;peso;sexo;"
                    + "temperatura;observaciones;mutacionX1;mutacionX2;mutacionY";
    private static final String FILA_POBLACION = "POBLACION;Pob;Ana;10;;;;;;;;;";

    private Path archivo;

    @BeforeEach
    void crearArchivoTemporal() throws IOException {
        archivo = Files.createTempFile("poblacion", ".csv");
    }

    @AfterEach
    void borrarArchivoTemporal() throws IOException {
        Files.deleteIfExists(archivo);
    }

    private void escribir(String contenido) throws IOException {
        Files.writeString(archivo, contenido, StandardCharsets.UTF_8);
    }

    // ---------- Guardar y cargar ----------

    @Test
    void guardarYCargarPoblacionConRatones() throws IOException {
        Poblaciones original = new Poblaciones("Población A", "Ana García", 120);
        original.aniadirRaton(new Ratones("R001", LocalDate.of(2026, 3, 14), 25, 37.2f, "",
                new Cromosomas(Ratones.Sexo.MACHO, false, false, true)));
        original.aniadirRaton(new Ratones("R002", LocalDate.of(2026, 4, 2), 22, 36.8f,
                "Revisar; dijo \"ok\"",
                new Cromosomas(Ratones.Sexo.HEMBRA, true, true, false)));

        GestorCSV.guardar(original, archivo.toString());
        Poblaciones cargada = GestorCSV.cargar(archivo.toString());

        assertEquals("Población A", cargada.getNombre());
        assertEquals("Ana García", cargada.getResponsable());
        assertEquals(120, cargada.getDiasPermanencia());
        assertEquals(2, cargada.getRatones().size());

        Ratones m = cargada.buscarRatones("R001");
        assertEquals(LocalDate.of(2026, 3, 14), m.getFechaNacimiento());
        assertEquals(25, m.getPesoEnGramos());
        assertEquals(37.2f, m.getTemperaturaCorporal());
        assertEquals(Ratones.Sexo.MACHO, m.getSexo());
        assertTrue(m.esPoligamo());     // la mutación Y del macho se conserva
        assertFalse(m.esEsteril());

        Ratones h = cargada.buscarRatones("R002");
        assertEquals("Revisar; dijo \"ok\"", h.getObservaciones());   // ; y comillas
        assertEquals(Ratones.Sexo.HEMBRA, h.getSexo());
        assertTrue(h.esEsteril());
    }

    @Test
    void guardarYCargarPoblacionVacia() throws IOException {
        GestorCSV.guardar(new Poblaciones("Vacía", "Luis", 1), archivo.toString());
        Poblaciones cargada = GestorCSV.cargar(archivo.toString());
        assertEquals("Vacía", cargada.getNombre());
        assertTrue(cargada.estaVacia());
    }

    @Test
    void observacionesConSaltoDeLinea() throws IOException {
        Poblaciones p = new Poblaciones("A", "B", 10);
        p.aniadirRaton(new Ratones("R1", LocalDate.of(2026, 1, 1), 20, 37f, "línea 1\nlínea 2",
                new Cromosomas(Ratones.Sexo.MACHO, false, false, false)));
        GestorCSV.guardar(p, archivo.toString());
        Poblaciones cargada = GestorCSV.cargar(archivo.toString());
        assertEquals("línea 1\nlínea 2", cargada.buscarRatones("R1").getObservaciones());
    }

    @Test
    void formatoDelArchivoGuardado() throws IOException {
        Poblaciones p = new Poblaciones("A", "B", 10);
        p.aniadirRaton(new Ratones("M", LocalDate.of(2026, 1, 1), 20, 37.5f, "",
                new Cromosomas(Ratones.Sexo.MACHO, true, false, false)));
        p.aniadirRaton(new Ratones("H", LocalDate.of(2026, 1, 1), 20, 37.5f, "",
                new Cromosomas(Ratones.Sexo.HEMBRA, false, true, false)));
        GestorCSV.guardar(p, archivo.toString());

        String[] lineas = Files.readString(archivo, StandardCharsets.UTF_8).split("\\R");
        assertEquals(CABECERA, lineas[0]);
        assertEquals("POBLACION;A;B;10;;;;;;;;;", lineas[1]);
        assertEquals("RATON;;;;M;2026-01-01;20;MACHO;37.5;;true;;false", lineas[2]);   // macho: X2 vacío
        assertEquals("RATON;;;;H;2026-01-01;20;HEMBRA;37.5;;false;true;", lineas[3]);  // hembra: Y vacío
    }

    // ---------- Archivos incorrectos ----------

    @Test
    void archivoInexistenteSeRechaza() {
        assertThrows(IOException.class, () -> GestorCSV.cargar("no_existe_este_archivo.csv"));
    }

    @Test
    void cabeceraIncorrectaSeRechaza() throws IOException {
        escribir("tipo;nombre\n" + FILA_POBLACION + "\n");
        assertThrows(IOException.class, () -> GestorCSV.cargar(archivo.toString()));
    }

    @Test
    void faltaFilaPoblacionSeRechaza() throws IOException {
        escribir(CABECERA + "\n");
        assertThrows(IOException.class, () -> GestorCSV.cargar(archivo.toString()));
    }

    @Test
    void diasFueraDeRangoSeRechaza() throws IOException {
        escribir(CABECERA + "\nPOBLACION;Pob;Ana;300;;;;;;;;;\n");
        assertThrows(IOException.class, () -> GestorCSV.cargar(archivo.toString()));
    }

    @Test
    void codigoDuplicadoSeRechaza() throws IOException {
        escribir(CABECERA + "\n" + FILA_POBLACION + "\n"
                + "RATON;;;;R1;2026-01-01;20;MACHO;37;;false;;false\n"
                + "RATON;;;;R1;2026-01-02;21;MACHO;37;;false;;false\n");
        assertThrows(IOException.class, () -> GestorCSV.cargar(archivo.toString()));
    }

    @Test
    void machoConSegundoXSeRechaza() throws IOException {
        escribir(CABECERA + "\n" + FILA_POBLACION + "\n"
                + "RATON;;;;R1;2026-01-01;20;MACHO;37;;false;false;false\n");
        assertThrows(IOException.class, () -> GestorCSV.cargar(archivo.toString()));
    }

    @Test
    void hembraConYSeRechaza() throws IOException {
        escribir(CABECERA + "\n" + FILA_POBLACION + "\n"
                + "RATON;;;;R1;2026-01-01;20;HEMBRA;37;;false;false;true\n");
        assertThrows(IOException.class, () -> GestorCSV.cargar(archivo.toString()));
    }

    @Test
    void datosInvalidosDelRatonSeRechazan() throws IOException {
        String[] filasMalas = {
                "RATON;;;;R1;14-03-2026;20;MACHO;37;;false;;false",   // fecha con formato incorrecto
                "RATON;;;;R1;2026-01-01;veinte;MACHO;37;;false;;false", // peso no numérico
                "RATON;;;;R1;2026-01-01;20;MACHO;50;;false;;false",   // temperatura fuera de rango
                "RATON;;;;R1;2026-01-01;20;GATO;37;;false;;false",    // sexo inválido
                "RATON;;;;R1;2026-01-01;20;MACHO;37;;si;;false",      // booleano inválido
                "RATON;;;;R1;2026-01-01;20;MACHO;37",                 // faltan columnas
        };
        for (String fila : filasMalas) {
            escribir(CABECERA + "\n" + FILA_POBLACION + "\n" + fila + "\n");
            assertThrows(IOException.class, () -> GestorCSV.cargar(archivo.toString()), fila);
        }
    }

    /**
     * La carga fallida no altera la población activa: cargar() solo devuelve
     * la población si todo va bien; si falla lanza IOException y la variable
     * que tenía la población anterior no se toca.
     */
    @Test
    void cargaFallidaNoAlteraLaPoblacionActiva() throws IOException {
        Poblaciones activa = new Poblaciones("Activa", "Ana", 10);
        activa.aniadirRaton(new Ratones("R1", LocalDate.of(2026, 1, 1), 20, 37f, "",
                new Cromosomas(Ratones.Sexo.MACHO, false, false, false)));

        escribir(CABECERA + "\n" + FILA_POBLACION + "\n"
                + "RATON;;;;X1;2026-01-01;20;MACHO;37;;false;;false\n"
                + "RATON;;;;X1;2026-01-01;20;MACHO;37;;false;;false\n");   // duplicado

        try {
            activa = GestorCSV.cargar(archivo.toString());
            fail("Debería haber lanzado IOException");
        } catch (IOException e) {
            // esperado
        }
        assertEquals("Activa", activa.getNombre());
        assertEquals(1, activa.getRatones().size());
        assertNotNull(activa.buscarRatones("R1"));
    }

    @Test
    void csvDeEntrega1ConDiasIncompatiblesPideCorreccion() throws IOException {
        escribir(CABECERA + "\nPOBLACION;Pob;Ana;34;;;;;;;;;\n"
                + "RATON;;;;R1;2026-01-01;20;MACHO;37;;false;;true\n");
        DiasIncompatiblesException e = assertThrows(DiasIncompatiblesException.class,
                () -> GestorCSV.cargar(archivo.toString()));
        assertEquals(34, e.getDiasArchivo());

        Poblaciones cargada = GestorCSV.cargar(archivo.toString(), 90);   // días corregidos
        assertEquals(90, cargada.getDiasPermanencia());
        assertEquals(1, cargada.getRatones().size());                     // no se pierden ratones
        assertTrue(Files.readString(archivo, StandardCharsets.UTF_8).contains("POBLACION;Pob;Ana;34;"));  // archivo sin tocar
    }

}