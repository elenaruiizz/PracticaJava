package Practica;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class Main {
    private static Poblaciones poblacionActiva = null;
    private static String rutaArchivo = null;
    private static boolean cambiosPendientes = false;
    private static BufferedReader teclado=new BufferedReader(new InputStreamReader(System.in));
    public static void main(String[] args) {
        Menu menu=new Menu();
        boolean salir=false;
        while(!salir){
            menu.mostrarMenu();
            String opcion=leerTexto("");
            switch (opcion){
                case "0":
                    salir=confirmarDescartarCambios();
                    break;
                case "1":
                    abrirPoblacion();
                    break;

                case "2":
                    crearPoblacion();
                    break;
                case "3":
                    aniadirRaton();
                    break;
                case "4":
                    listarRatones();
                    break;
                case "5":
                    eliminarRaton();
                    break;
                case "6":
                    modificarRaton();
                    break;
                case "7":
                    consultarRaton();
                    break;
                case "8":
                    guardar();
                    break;
                case "9":
                    guardarComo();
                    break;
                default:
                    System.out.println("Opcion incorrecta. Introduzca un numero del 0 al 9");
            }
        }
        System.out.println("Fin del programa :)");
    }

    /**
     * @param mensaje
     * @return lo que escribe el usuario sin espacios
     */
    private static String leerTexto(String mensaje){
        System.out.println(mensaje);
        try{
            String linea=teclado.readLine();
            if(linea==null){
                System.out.println("Entrada cerrada. Fin del programa");
                System.exit(0);
            }
            return linea.trim();
        }catch (IOException e){
            System.out.println("Error al leer del teclado");
            return "";
        }
    }
    private static int leerEntero(String mensaje){
        while (true){
            try{
                return Integer.parseInt(leerTexto(mensaje));
            } catch (NumberFormatException e) {
                System.out.println("Debe escribir un número entero.");
            }
        }
    }
    private static float leerDecimal(String mensaje) {
        while (true) {
            try {
                return Float.parseFloat(leerTexto(mensaje).replace(',', '.'));
            } catch (NumberFormatException e) {
                System.out.println("Debe escribir un número, por ejemplo 37.5");
            }
        }
    }
    private static LocalDate leerFecha(String mensaje) {
        while (true) {
            try {
                return LocalDate.parse(leerTexto(mensaje));
            } catch (DateTimeParseException e) {
                System.out.println("Fecha incorrecta. Use el formato AAAA-MM-DD, por ejemplo 2026-03-14");
            }
        }
    }
    private static boolean leerSiNo(String mensaje) {
        while (true) {
            String respuesta = leerTexto(mensaje).toLowerCase();
            if (respuesta.equals("s")) {
                return true;
            }
            if (respuesta.equals("n")) {
                return false;
            }
            System.out.println("Responda s o n.");
        }
    }
    private static Cromosomas leerCromosomas() {
        Ratones.Sexo sexo;
        while (true) {
            String texto = leerTexto("Sexo (MACHO/HEMBRA): ").toUpperCase();
            if (texto.equals("MACHO")) {
                sexo = Ratones.Sexo.MACHO;
                break;
            }
            if (texto.equals("HEMBRA")) {
                sexo = Ratones.Sexo.HEMBRA;
                break;
            }
            System.out.println("Solo se admite MACHO o HEMBRA.");
        }

        if (sexo == Ratones.Sexo.MACHO) {
            boolean x = leerSiNo("¿Su cromosoma X tiene la mutación de esterilidad? (s/n): ");
            boolean y = leerSiNo("¿Su cromosoma Y tiene la mutación de poligamia? (s/n): ");
            return new Cromosomas(sexo, x, false, y);
        } else {
            boolean x1 = leerSiNo("¿El primer cromosoma X tiene la mutación? (s/n): ");
            boolean x2 = leerSiNo("¿El segundo cromosoma X tiene la mutación? (s/n): ");
            return new Cromosomas(sexo, x1, x2, false);
        }
    }
    private static void abrirPoblacion (){
        if(!confirmarDescartarCambios()){
            return;
        }
        String ruta=leerTexto("Ruta del archivo CSV");
        try{
            Poblaciones cargado=GestorCSV.cargar(ruta);
            poblacionActiva=cargado;
            rutaArchivo=ruta;
            cambiosPendientes=false;
            System.out.println("Poblacion \""+ poblacionActiva.getNombre()+"\"cargada con"
                    +poblacionActiva.getRatones().size() + " ratones.");
        }catch (IOException e){
            System.out.println("Error al abrir: "+e.getMessage());
            System.out.println("Se mantiene la poblacion que habia");
        }
    }
    private static void crearPoblacion(){
        if (!confirmarDescartarCambios()) {
            return;
        }
        String nombre = leerTexto("Nombre de la población: ");
        String responsable = leerTexto("Responsable: ");
        int dias = leerEntero("Días de permanencia (1-269): ");
        try {
            poblacionActiva = new Poblaciones(nombre, responsable, dias);
            rutaArchivo = null;
            cambiosPendientes = true;
            System.out.println("Población creada.");
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
    /** 3. Añadir ratón. */
    private static void aniadirRaton() {
        if (!hayPoblacion()) {
            return;
        }
        String codigo = leerTexto("Código de referencia: ");
        if (poblacionActiva.buscarRatones(codigo) != null) {
            System.out.println("Error: ya existe un ratón con ese código.");
            return;
        }
        LocalDate fecha = leerFecha("Fecha de nacimiento (AAAA-MM-DD): ");
        int peso = leerEntero("Peso en gramos: ");
        float temperatura = leerDecimal("Temperatura corporal (30-45): ");
        String observaciones = leerTexto("Observaciones (puede quedar vacío): ");
        try {
            Cromosomas cromosomas = leerCromosomas();
            Ratones raton = new Ratones(codigo, fecha, peso, temperatura, observaciones, cromosomas);
            poblacionActiva.aniadirRaton(raton);
            cambiosPendientes = true;
            System.out.println("Ratón añadido.");
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage() + ". No se ha añadido el ratón.");
        }
    }

    /** 4. Listar los códigos de los ratones. */
    private static void listarRatones() {
        if (!hayPoblacion()) {
            return;
        }
        if (poblacionActiva.estaVacia()) {
            System.out.println("La población no tiene ratones.");
            return;
        }
        System.out.println("Ratones de la población:");
        for (Ratones r : poblacionActiva.getRatones()) {
            System.out.println("- " + r.getCodigoReferencia());
        }
    }

    /** 5. Eliminar un ratón por su código. */
    private static void eliminarRaton() {
        if (!hayPoblacion()) {
            return;
        }
        if (poblacionActiva.estaVacia()) {
            System.out.println("La población no tiene ratones.");
            return;
        }
        String codigo = leerTexto("Código del ratón a eliminar: ");
        if (poblacionActiva.eliminarRaton(codigo)) {
            cambiosPendientes = true;
            System.out.println("Ratón eliminado.");
        } else {
            System.out.println("No existe ningún ratón con ese código.");
        }
    }

    /** 6. Modificar un ratón. Pulsando Enter se mantiene el valor actual. */
    private static void modificarRaton() {
        if (!hayPoblacion()) {
            return;
        }
        if (poblacionActiva.estaVacia()) {
            System.out.println("La población no tiene ratones.");
            return;
        }
        String codigo = leerTexto("Código del ratón a modificar: ");
        Ratones r = poblacionActiva.buscarRatones(codigo);
        if (r == null) {
            System.out.println("No existe ningún ratón con ese código.");
            return;
        }

        System.out.println("Pulse Enter para mantener el valor actual.");

        String nuevoCodigo = leerTexto("Código [" + r.getCodigoReferencia() + "]: ");
        if (nuevoCodigo.isEmpty()) {
            nuevoCodigo = r.getCodigoReferencia();
        }

        LocalDate fecha = r.getFechaNacimiento();
        String texto = leerTexto("Fecha de nacimiento [" + fecha + "]: ");
        if (!texto.isEmpty()) {
            try {
                fecha = LocalDate.parse(texto);
            } catch (DateTimeParseException e) {
                System.out.println("Fecha incorrecta. No se ha modificado el ratón.");
                return;
            }
        }

        int peso = r.getPesoEnGramos();
        texto = leerTexto("Peso en gramos [" + peso + "]: ");
        if (!texto.isEmpty()) {
            try {
                peso = Integer.parseInt(texto);
            } catch (NumberFormatException e) {
                System.out.println("Peso incorrecto. No se ha modificado el ratón.");
                return;
            }
        }

        float temperatura = r.getTemperaturaCorporal();
        texto = leerTexto("Temperatura [" + temperatura + "]: ");
        if (!texto.isEmpty()) {
            try {
                temperatura = Float.parseFloat(texto.replace(',', '.'));
            } catch (NumberFormatException e) {
                System.out.println("Temperatura incorrecta. No se ha modificado el ratón.");
                return;
            }
        }

        String observaciones = leerTexto("Observaciones [" + r.getObservaciones() + "]: ");
        if (observaciones.isEmpty()) {
            observaciones = r.getObservaciones();
        }

        try {
            Cromosomas cromosomas = r.getCromosomas();
            System.out.println("Sexo y mutaciones actuales: " + r.getSexo() + ", " + cromosomas);
            if (leerSiNo("¿Modificar sexo y mutaciones? (s/n): ")) {
                cromosomas = leerCromosomas();
            }
            if (poblacionActiva.modificarRatones(r.getCodigoReferencia(), nuevoCodigo, fecha,
                    peso, temperatura, observaciones, cromosomas)) {
                cambiosPendientes = true;
                System.out.println("Ratón modificado.");
            }
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage() + ". No se ha modificado el ratón.");
        }
    }

    /** 7. Mostrar todos los datos de un ratón, incluidas esterilidad y poligamia. */
    private static void consultarRaton() {
        if (!hayPoblacion()) {
            return;
        }
        if (poblacionActiva.estaVacia()) {
            System.out.println("La población no tiene ratones.");
            return;
        }
        String codigo = leerTexto("Código del ratón: ");
        Ratones r = poblacionActiva.buscarRatones(codigo);
        if (r == null) {
            System.out.println("No existe ningún ratón con ese código.");
        } else {
            System.out.println(r);
        }
    }

    /** 8. Guardar en el archivo asociado. Si no tiene, se comporta como "Guardar como". */
    private static void guardar() {
        if (!hayPoblacion()) {
            return;
        }
        if (rutaArchivo == null) {
            guardarComo();
        } else {
            guardarEn(rutaArchivo);
        }
    }

    /** 9. Guardar en una ruta nueva, que pasa a ser el archivo asociado. */
    private static void guardarComo() {
        if (!hayPoblacion()) {
            return;
        }
        String ruta = leerTexto("Ruta y nombre del archivo (por ejemplo poblacion.csv): ");
        guardarEn(ruta);
    }

    private static void guardarEn(String ruta) {
        try {
            GestorCSV.guardar(poblacionActiva, ruta);
            rutaArchivo = ruta;          // solo cambia si se ha guardado bien
            cambiosPendientes = false;
            System.out.println("Población guardada en " + ruta);
        } catch (IOException e) {
            System.out.println("Error al guardar: " + e.getMessage());
        }
    }

    // =================== COMPROBACIONES ===================

    /** @return true si hay población activa; si no, avisa y devuelve false */
    private static boolean hayPoblacion() {
        if (poblacionActiva == null) {
            System.out.println("No hay ninguna población activa. Abra o cree una (opciones 1 o 2).");
            return false;
        }
        return true;
    }

    /**
     * Comprueba si se puede seguir sin perder nada.
     * Si no hay población activa o no hay cambios pendientes, deja continuar directamente.
     * Si hay cambios sin guardar, pregunta al usuario: si dice que sí, se continúa y los
     * cambios se pierden; si dice que no, se cancela y vuelve al menú para poder guardar (8 o 9).
     *
     * @return true si se puede continuar, false si el usuario cancela
     */
    private static boolean confirmarDescartarCambios() {
        if (poblacionActiva == null || !cambiosPendientes) {
            return true;
        } else {
            return leerSiNo("Hay cambios sin guardar que se perderán. ¿Desea continuar? (s/n): ");
        }
    }


}
