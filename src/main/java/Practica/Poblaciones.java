package Practica;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;

public class Poblaciones {

    private ArrayList <Ratones> ratones=new ArrayList<>();
    private String nombre;
    private String responsable;
    private int diasPermanencia;


    /**
     * @param nombre
     * @param responsable
     * @param diasPermanencia
     * Creacion de una poblacion (INICIALMENTE SIN RATON)
     * Lanzamos excepción si algun dato no es valido
     */
    public Poblaciones (String nombre, String responsable, int diasPermanencia){
        modificarDatos(nombre, responsable, diasPermanencia);
    }

    /**
     * @param dias
     * @return si los dias son validos o no
     */
    public static boolean diasValidos(int dias) {
        return dias >= 45 && dias <= 630 && dias % 45 == 0;
    }
    public final void modificarDatos(String nombre, String responsable, int diasPermanencia) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre no puede estar vacio");
        }
        if (responsable == null || responsable.isBlank()) {
            throw new IllegalArgumentException("El nombre del responsable no puede estar vacio");
        }
        if (!diasValidos(diasPermanencia)) {
            throw new IllegalArgumentException("Los días de permanencia deben ser un múltiplo de 45 entre 45 y 630");
        }
        this.nombre = nombre;
        this.responsable = responsable;
        this.diasPermanencia = diasPermanencia;
    }
    public String getNombre() {
        return nombre;
    }

    public String getResponsable() {
        return responsable;
    }

    public int getDiasPermanencia() {
        return diasPermanencia;
    }

    public ArrayList<Ratones> getRatones() {
        return ratones;
    }

    /**
     * @param codigoReferencia
     * @return el raton con ese código, o null si  no existe
     */
    public Ratones buscarRatones(String codigoReferencia){
        for(Ratones e:ratones){
            if(e.getCodigoReferencia().equals(codigoReferencia)){
                return e;
            }
        }
        return null;
    }
    /**
     * @param nuevo
     * @return true si se ha añadido; false si es null o su código ya existe
     */
    public boolean aniadirRaton(Ratones nuevo){
        if(nuevo==null||buscarRatones(nuevo.getCodigoReferencia()) != null){
            return false;
        }
        ratones.add(nuevo);
        return true;
    }

    /**
     * @param codigoReferencia
     * @return true si existía y se ha eliminado; false si no exisitia.
     */
    public boolean eliminarRaton(String codigoReferencia) {
        Ratones e=buscarRatones(codigoReferencia);

        if (e != null) {
            ratones.remove(e);
            return true;
        }

        return false;
    }


    /** Modifico los datos de un ratón incluido su código
     * @param codigoReferencia
     * @param codigoNuevo
     * @param fecha
     * @param peso
     * @param temperatura
     * @param observaciones
     * @param cromosomas
     * @return false si no existe ningun ratón con ese código
     * Lanzamos excepcion si el codigo nuevo ya lo tiene otro raton o si algun dato no es válido
     */
    public boolean modificarRatones(String codigoReferencia, String codigoNuevo, LocalDate fecha,
                                    int peso, float temperatura, String observaciones,
                                    Cromosomas cromosomas) {
        Ratones e = buscarRatones(codigoReferencia);
        if (e == null) {
            return false;
        }
        if (codigoNuevo !=null && !codigoNuevo.equals(codigoReferencia) && buscarRatones(codigoNuevo) != null) {
            throw new IllegalArgumentException("Ya exisite un ratón con el codigo:"+codigoNuevo);
        }
        e.modificarDatos(codigoNuevo, fecha, peso, temperatura, observaciones, cromosomas);
        return true;
    }

    /** Devuelve una copia de la lista ordenada según el criterio.
     * La lista original no cambia.
     * @param criterio
     * @return
     */
    public ArrayList<Ratones> ratonesOrdenados(int criterio) {
        ArrayList<Ratones> copia = new ArrayList<>(ratones);
        Comparator<Ratones> porReferencia = Comparator.comparing(Ratones::getCodigoReferencia);
        if (criterio == 1) {
            copia.sort(porReferencia);
        } else if (criterio == 2) {
            copia.sort(Comparator.comparing(Ratones::getFechaNacimiento).thenComparing(porReferencia));
        } else if (criterio == 3) {
            copia.sort(Comparator.comparingInt(Ratones::getPesoEnGramos).reversed().thenComparing(porReferencia));
        } else {
            throw new IllegalArgumentException("Criterio de ordenación inválido: " + criterio);
        }
        return copia;
    }

    /**
     * @return true si esta vacia
     */
    public boolean estaVacia(){
        return ratones.isEmpty();
    }

}