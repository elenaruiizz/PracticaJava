package Practica;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class GestorCSV {
    private static final String CABECERA =
            "tipo;nombrePoblacion;responsable;dias;codigo;" +
                    "fechaNacimiento;peso;sexo;temperatura;observaciones;" +
                    "mutacionX1;mutacionX2;mutacionY";
    private static final int NUM_COLUMNAS = 13;
    //GUARDAR
    public static void guardar(Poblaciones poblacion, String ruta) throws IOException{
        File archivo=new File (ruta);
        PrintWriter pw=null;
        try{
            pw=new PrintWriter(archivo,StandardCharsets.UTF_8);
            pw.println(CABECERA);
            //FILA POBLACION (RATON VACIO)
            pw.println("POBLACION;"+ escapar(poblacion.getNombre()) + ";"
                    + escapar(poblacion.getResponsable()) + ";"
                    + poblacion.getDiasPermanencia()
                    + ";;;;;;;;;");
            //Fila por cada raton
            for(Ratones r:poblacion.getRatones()){
                Cromosomas c=r.getCromosomas();
                boolean macho=r.getSexo() ==Ratones.Sexo.MACHO;
                String mutX2= macho ? "" : String.valueOf(c.isMutacionX2());
                String mutY= macho ? String.valueOf(c.isMutacionY()):"";
                pw.println("RATON;;;;"
                        + escapar(r.getCodigoReferencia()) + ";"
                        + r.getFechaNacimiento() + ";"
                        + r.getPesoEnGramos() + ";"
                        + r.getSexo() + ";"
                        + r.getTemperaturaCorporal() + ";"
                        + escapar(r.getObservaciones()) + ";"
                        + c.isMutacionX1() + ";"
                        + mutX2 + ";"
                        + mutY);
            }
        }finally {
            if(pw!=null){
                pw.close();
            }
        }
    }

    /**
     * @param texto
     * @return De esta forma evitamos que si el texto tiene ";" o comillas , no partiria.
     */
    private static String escapar(String texto){
        if (texto == null) {
            return "";
        }
        if (texto.contains(";") || texto.contains("\"")||texto.contains("\n")||texto.contains("\r")) {
            return "\"" + texto.replace("\"", "\"\"") + "\"";
        }
        return texto;
    }

    //CARGAR
    public static Poblaciones cargar(String ruta) throws IOException{
        return cargar(ruta, 0);
    }
    public static Poblaciones cargar(String ruta,int diasCorregidos) throws IOException{
        if(ruta==null||ruta.isBlank()){
            throw new IOException("La ruta no puede estar vacia");
        }
        File archivo=new File(ruta);
        if(!archivo.exists()){
            throw new IOException("El archivo " +ruta+ " no existe");
        }
        BufferedReader bufferedReader=null;
        try{
            bufferedReader=new BufferedReader(new InputStreamReader(new FileInputStream(archivo)));
            //Cabecera
            String linea = leerFila(bufferedReader);
            if (linea == null || !linea.equals(CABECERA)) {
                throw new IOException("Cabecera incorrecta");
            }
            //Poblacion
            linea=leerFila(bufferedReader);
            if(linea==null){
                throw new IOException("Falta la fila poblacion");
            }
            Poblaciones poblacion=leerPoblacion(separar(linea,2),2,diasCorregidos);
            int numLinea = 3;
            while ((linea = leerFila(bufferedReader)) != null) {
                if (!linea.isEmpty()) {          // ignora líneas en blanco
                    Ratones raton = leerRaton(separar(linea, numLinea), numLinea);
                    if (!poblacion.aniadirRaton(raton)) {     // false = código repetido
                        throw new IOException("Línea " + numLinea
                                + ": el código " + raton.getCodigoReferencia() + " está repetido");
                    }
                }
                numLinea++;
            }
            return poblacion;
        } catch (RuntimeException e) {
            throw new IOException("Contenido del CSV inválido"+e.getMessage(),e);
        }finally {
            if(bufferedReader!=null){
                bufferedReader.close();
            }
        }
    }
    private static String  leerFila(BufferedReader br) throws IOException{
        String fila=br.readLine();
        if(fila==null){
            return null;
        }
        while (contarComillas(fila)%2!=0){
            String siguiente= br.readLine();
            if(siguiente==null){
                throw new IOException("Comillas sin cerrar al final del archivo");
            }
            fila=fila+"\n"+siguiente;
        }
        return fila;
    }
    private static int contarComillas(String texto){
        int n=0;
        for (int i=0;i<texto.length();i++){
            if(texto.charAt(i)=='"'){
                n++;
            }
        }
        return n;
    }
    //---------------------------------------
    /** Crea la población a partir de las columnas de la fila POBLACION. */
    private static Poblaciones leerPoblacion(String[] col, int numLinea, int diasCorregidos) throws IOException {
        if (!col[0].equals("POBLACION")) {
            throw new IOException("Línea " + numLinea + ": se esperaba POBLACION");
        }
        String nombre = col[1];
        String responsable = col[2];
        int dias = Integer.parseInt(col[3]);
        if (diasCorregidos > 0) {
            dias = diasCorregidos;                       // el usuario ya dio un valor nuevo
        } else if (!Poblaciones.diasValidos(dias) && dias >= 1 && dias <= 269) {
            throw new DiasIncompatiblesException(dias);  // válido en la Entrega 1, no en la 2
        }
        return new Poblaciones(nombre, responsable, dias);
    }

    /** Crea un ratón a partir de las columnas de una fila RATON. */
    private static Ratones leerRaton(String[] col, int numLinea) throws IOException {
        if (!col[0].equals("RATON")) {
            throw new IOException("Línea " + numLinea + ": se esperaba RATON");
        }
        String codigo = col[4];
        LocalDate fecha = LocalDate.parse(col[5]);
        int peso = Integer.parseInt(col[6]);
        Ratones.Sexo sexo = Ratones.Sexo.valueOf(col[7]);   // "MACHO" -> Sexo.MACHO
        float temperatura = Float.parseFloat(col[8]);
        String observaciones = col[9];
        boolean x1 = leerBoolean(col[10], numLinea);
        boolean x2;
        boolean y;
        if (sexo == Ratones.Sexo.MACHO) {
            if (!col[11].isEmpty()) {
                throw new IOException("Línea " + numLinea + ": un macho no puede tener mutacionX2");
            }
            x2 = false;
            y = leerBoolean(col[12], numLinea);
        } else {
            x2 = leerBoolean(col[11], numLinea);
            if (!col[12].isEmpty()) {
                throw new IOException("Línea " + numLinea + ": una hembra no puede tener mutacionY");
            }
            y = false;
        }
        Cromosomas cromosomas = new Cromosomas(sexo, x1, x2, y);
        return new Ratones(codigo, fecha, peso,temperatura, observaciones, cromosomas);
    }

    /**
     * Boolean.parseBoolean("hola") devuelve false sin dar error,
     * así que comprobamos a mano que sea "true" o "false".
     */
    private static boolean leerBoolean(String texto, int numLinea) throws IOException {
        if (texto.equals("true")) return true;
        if (texto.equals("false")) return false;
        throw new IOException("Línea " + numLinea + ": se esperaba true o false y hay \"" + texto + "\"");
    }

    /**
     * Separa una línea en columnas por ';', respetando lo que va entre comillas
     * (lo contrario de escapar). Comprueba que salgan exactamente 13 columnas.
     */
    private static String[] separar(String linea, int numLinea) throws IOException {
        String[] columnas = new String[NUM_COLUMNAS];
        int n = 0;                          // columnas encontradas
        String campo = "";                  // columna que estamos leyendo
        boolean entreComillas = false;

        for (int i = 0; i < linea.length(); i++) {
            char c = linea.charAt(i);

            if (entreComillas) {
                if (c == '"') {
                    // "" dentro de comillas es una comilla de verdad
                    if (i + 1 < linea.length() && linea.charAt(i + 1) == '"') {
                        campo += '"';
                        i++;                // saltamos la segunda comilla
                    } else {
                        entreComillas = false;   // comilla de cierre
                    }
                } else {
                    campo += c;             // dentro de comillas, el ';' es texto normal
                }
            } else if (c == '"') {
                entreComillas = true;       // comilla de apertura
            } else if (c == ';') {
                if (n == NUM_COLUMNAS) {
                    throw new IOException("Línea " + numLinea + ": hay más de 13 columnas");
                }
                columnas[n] = campo;        // termina una columna
                n++;
                campo = "";
            } else {
                campo += c;
            }
        }

        if (entreComillas) {
            throw new IOException("Línea " + numLinea + ": comillas sin cerrar");
        }
        if (n == NUM_COLUMNAS) {
            throw new IOException("Línea " + numLinea + ": hay más de 13 columnas");
        }
        columnas[n] = campo;                // la última columna no acaba en ';'
        n++;

        if (n != NUM_COLUMNAS) {
            throw new IOException("Línea " + numLinea + ": tiene " + n + " columnas y deben ser 13");
        }
        return columnas;
    }


}
