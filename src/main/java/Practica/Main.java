package Practica;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

public class Main {
    private static Poblaciones poblacionActiva = null;
    private static String rutaArchivo = null;
    private static boolean cambiosPendientes = false;
    private static EscenarioVirtual escenario=null;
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
                case "10":
                    modificarPoblacion();
                    break;
                case "11":
                    configurarEscenario();
                    break;
                case "12":
                    simular();
                    break;
                default:
                    System.out.println("Opcion incorrecta. Introduzca un numero del 0 al 12");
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
            Poblaciones cargado;
            boolean diasCorregidos = false;
            try {
                cargado = GestorCSV.cargar(ruta);
            } catch (DiasIncompatiblesException e) {
                // CSV de la Entrega 1 con días que ya no valen: pedimos un valor nuevo
                System.out.println(e.getMessage());
                int nuevos = leerDiasOCancelar();
                if (nuevos == 0) {
                    System.out.println("Carga cancelada. Se mantiene la poblacion que habia");
                    return;
                }
                cargado = GestorCSV.cargar(ruta, nuevos);
                diasCorregidos = true;
            }
            poblacionActiva=cargado;
            rutaArchivo=ruta;
            cambiosPendientes=diasCorregidos;   // el archivo no cambia hasta que se guarde
            System.out.println("Poblacion \""+ poblacionActiva.getNombre()+"\" cargada con "
                    +poblacionActiva.getRatones().size() + " ratones.");
        }catch (IOException e){
            System.out.println("Error al abrir: "+e.getMessage());
            System.out.println("Se mantiene la poblacion que habia");
        }
    }
    private static int leerDiasOCancelar(){
        while(true){
            int dias=leerEntero("Nuevos dias de permanencia(multiplo de 45, 45-630; 0 para cancelar):");
            if(dias==0||Poblaciones.diasValidos(dias)){
                return dias;
            }
            System.out.println("Valor no válido");
        }
    }
    private static void crearPoblacion(){
        if (!confirmarDescartarCambios()) {
            return;
        }
        String nombre = leerTexto("Nombre de la población: ");
        String responsable = leerTexto("Responsable: ");
        int dias = leerEntero("Días de permanencia (múltiplo de 45, 45-630):  ");
        try {
            poblacionActiva = new Poblaciones(nombre, responsable, dias);
            rutaArchivo = null;
            cambiosPendientes = true;
            System.out.println("Población creada.");
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
    /**  Añadir ratón. */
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

    /** Listar los códigos de los ratones. */
    private static void listarRatones() {
        if (!hayPoblacion()) {
            return;
        }
        if (poblacionActiva.estaVacia()) {
            System.out.println("La población no tiene ratones.");
            return;
        }
        System.out.println("Ordenar por: 1. Referencia  2. Nacimiento  3. Peso");
        int criterio = leerEntero("Criterio: ");
        while (criterio < 1 || criterio > 3) {
            System.out.println("Elija 1, 2 o 3.");
            criterio = leerEntero("Criterio: ");
        }
        System.out.println("Ratones de la población:");
        for (Ratones r : poblacionActiva.ratonesOrdenados(criterio)) {
            if (criterio == 2) {
                System.out.println("- " + r.getCodigoReferencia() + "  nacido el " + r.getFechaNacimiento());
            } else if (criterio == 3) {
                System.out.println("- " + r.getCodigoReferencia() + "  " + r.getPesoEnGramos() + " g");
            } else {
                System.out.println("- " + r.getCodigoReferencia());
            }
        }
    }

    /** Eliminar un ratón por su código. */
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

    /** Modificar un ratón.  */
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

    /** Mostrar todos los datos de un ratón, incluidas esterilidad y poligamia. */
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

    /** Guardar en el archivo asociado. Si no tiene, se comporta como "Guardar como". */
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

    /** Guardar en una ruta nueva, que pasa a ser el archivo asociado. */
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
    private static void modificarPoblacion(){
        if(!hayPoblacion()){
            return;
        }
        System.out.println("Si no quiere ningun cambio, pulse enter");
        String nombre= leerTexto("Nombre [" + poblacionActiva.getNombre() + "]: ");
        if (nombre.isEmpty()) {
            nombre = poblacionActiva.getNombre();
        }
        String responsable = leerTexto("Responsable [" + poblacionActiva.getResponsable() + "]: ");
        if (responsable.isEmpty()) {
            responsable = poblacionActiva.getResponsable();
        }
        int dias = poblacionActiva.getDiasPermanencia();
        String texto = leerTexto("Días de permanencia [" + dias + "]: ");
        if (!texto.isEmpty()) {
            try {
                dias = Integer.parseInt(texto);
            } catch (NumberFormatException e) {
                System.out.println("Número incorrecto. No se ha modificado la población.");
                return;
            }
        }
        try {
            poblacionActiva.modificarDatos(nombre, responsable, dias);
            cambiosPendientes = true;
            System.out.println("Población modificada.");
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage() + ". No se ha modificado la población.");
        }
    }
    /** Configurar escenario virtual. Se guarda en memoria para simularlo con la opción 12. */
    private static void configurarEscenario() {
        int nr = leerEntero("NR, número inicial de ratones (1-200): ");
        int m = leerEntero("M, % de machos (0-100): ");
        int me = leerEntero("ME, % de machos con X mutado / estériles (0-100): ");
        int mp = leerEntero("MP, % de machos con Y mutado / poligamia (0-100): ");
        int he = leerEntero("HE, % de que cada X de una hembra esté mutado (0-100): ");
        int dias = leerEntero("Días de simulación (múltiplo de 45, 45-630): ");
        try {
            escenario = new EscenarioVirtual(nr, m, me, mp, he, dias);
            System.out.println("Escenario guardado: " + escenario);
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage() + ". No se ha cambiado el escenario.");
        }
    }

    /** Simular la población registrada o el escenario virtual. */
    private static void simular() {
        System.out.println("Simular: 1. Población registrada  2. Escenario virtual");
        int fuente = leerEntero("Opción: ");
        int ciclos;
        if (fuente == 1) {
            if (!hayPoblacion()) {
                return;
            }
            ciclos = poblacionActiva.getDiasPermanencia() / Simulador.DIAS_POR_CICLO;
        } else if (fuente == 2) {
            if (escenario == null) {
                System.out.println("No hay escenario virtual. Configúrelo con la opción 11.");
                return;
            }
            ciclos = escenario.getDias() / Simulador.DIAS_POR_CICLO;
        } else {
            System.out.println("Opción incorrecta.");
            return;
        }
        int repeticiones = leerEntero("Número de repeticiones (1-100): ");
        if (repeticiones < 1 || repeticiones > 100) {
            System.out.println("Número de repeticiones no válido.");
            return;
        }
        long semillaBase = leerEntero("Semilla inicial (entero): ");

        // Lista nueva en cada ejecución: no se mezclan resultados de simulaciones anteriores
        ArrayList<ResultadoRepeticion> resultados = new ArrayList<>();
        for (int i = 0; i < repeticiones; i++) {
            long semilla = semillaBase + i;
            Simulador sim = new Simulador(semilla);
            List<RatonSimulado> inicial;
            if (fuente == 1) {
                inicial = sim.copiarPoblacion(poblacionActiva);   // copia: la registrada no cambia
            } else {
                inicial = sim.generarPoblacion(escenario);
            }
            resultados.add(sim.simular(inicial, ciclos, semilla));
        }
        mostrarResultados(resultados, ciclos);
    }

    private static void mostrarResultados(List<ResultadoRepeticion> resultados, int ciclos) {
        // Tabla de la primera repetición completa (si no hay ninguna, la primera truncada)
        ResultadoRepeticion primera = null;
        for (ResultadoRepeticion r : resultados) {
            if (!r.isTruncada()) {
                primera = r;
                break;
            }
        }
        if (primera == null) {
            primera = resultados.get(0);
        }
        System.out.println("\nEvolución por ciclo (" + ciclos + " ciclos de 45 días), semilla " + primera.getSemilla()
                + (primera.isTruncada() ? "  [TRUNCADA por el límite de " + Simulador.LIMITE_INDIVIDUOS + "]" : ""));
        System.out.printf("%5s %7s %15s %15s | %15s %15s %15s | %15s %15s %15s%n",
                "Ciclo", "Total", "Machos", "Hembras", "M estériles", "M fért. políg.", "M fért. no pol.",
                "H sin mutac.", "H un X mut.", "H dos X (est.)");
        for (EstadoCiclo e : primera.getEstados()) {
            System.out.printf("%5d %7d %15s %15s | %15s %15s %15s | %15s %15s %15s%n",
                    e.getCiclo(), e.getTotal(),
                    pct(e.getMachos(), e.getTotal()), pct(e.getHembras(), e.getTotal()),
                    pct(e.getMachosEsteriles(), e.getMachos()),
                    pct(e.getMachosFertilesPoligamos(), e.getMachos()),
                    pct(e.getMachosFertilesNoPoligamos(), e.getMachos()),
                    pct(e.getHembrasSinMutacion(), e.getHembras()),
                    pct(e.getHembrasUnXMutado(), e.getHembras()),
                    pct(e.getHembrasDosXMutados(), e.getHembras()));
            if (e.getMachos() == 0) {
                System.out.println("      (ciclo " + e.getCiclo() + ": no hay machos)");
            }
            if (e.getHembras() == 0) {
                System.out.println("      (ciclo " + e.getCiclo() + ": no hay hembras)");
            }
        }

        // Resumen de todas las repeticiones
        System.out.println("\nResumen de " + resultados.size() + " repeticiones:");
        int completadas = 0;
        int truncadas = 0;
        long suma = 0;
        int min = Integer.MAX_VALUE;
        int max = Integer.MIN_VALUE;
        for (ResultadoRepeticion r : resultados) {
            System.out.println("- Semilla " + r.getSemilla() + ": "
                    + (r.isTruncada() ? "truncada (límite de seguridad)" : r.getTamanoFinal() + " ratones al final"));
            if (r.isTruncada()) {
                truncadas++;
            } else {
                completadas++;
                suma += r.getTamanoFinal();
                min = Math.min(min, r.getTamanoFinal());
                max = Math.max(max, r.getTamanoFinal());
            }
        }
        System.out.println("Completadas: " + completadas + "   Truncadas: " + truncadas);
        if (completadas == 0) {
            System.out.println("Ninguna repetición ha terminado: no es posible ofrecer un resumen final completo.");
        } else {
            System.out.printf("Tamaño final: media %.1f, mínimo %d, máximo %d%n",
                    (double) suma / completadas, min, max);
        }
    }

    /** "n (x.x%)" sobre el denominador; si el denominador es 0 muestra 0 %. */
    private static String pct(int n, int denominador) {
        double p = denominador == 0 ? 0 : 100.0 * n / denominador;
        return String.format("%d (%.1f%%)", n, p);
    }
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
