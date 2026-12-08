package Practica;

import java.time.LocalDate;


/**
 * Representa Un ratón. Guarda sus datos y comprueba que son válidos.
 *
 */
public class Ratones {
    private String codigoReferencia;
    private LocalDate fechaNacimiento;
    private int pesoEnGramos;
    public enum Sexo{
        MACHO,
        HEMBRA
    }

    private float temperaturaCorporal;
    private String observaciones;
    private Cromosomas cromosoma;

    /** Crea un ratón y comprueba que todo los datos son validos
     * @param codigoReferencia
     * @param fechaNacimiento
     * @param pesoEnGramos
     * @param temperaturaCorporal
     * @param observaciones
     * @param cromosomas
     *
     * Lanzamos excepcion si alguno de los datos no es valido
     */
    public Ratones(String codigoReferencia,LocalDate fechaNacimiento, int pesoEnGramos,
                   float temperaturaCorporal, String observaciones, Cromosomas cromosomas ){
        modificarDatos(codigoReferencia, fechaNacimiento, pesoEnGramos, temperaturaCorporal, observaciones, cromosomas);
    }
    /** @return el sexo, que viene de los cromosomas */
    public Sexo getSexo() {
        return cromosoma.getSexo();
    }

    /** @return true si el ratón es estéril según sus cromosomas */
    public boolean esEsteril() {
        return cromosoma.esEsteril();
    }

    /** @return true si el ratón es polígamo según sus cromosomas */
    public boolean esPoligamo() {
        return cromosoma.esPoligamo();
    }

    public String getCodigoReferencia() { return codigoReferencia; }
    public LocalDate getFechaNacimiento() { return fechaNacimiento; }
    public int getPesoEnGramos() { return pesoEnGramos; }
    public float getTemperaturaCorporal() { return temperaturaCorporal; }
    public String getObservaciones(){
        return observaciones;
    }
    public Cromosomas getCromosomas() { return cromosoma; }

    /**
     * @param codigoReferencia
     * @param fechaNacimiento
     * @param pesoEnGramos
     * @param temperaturaCorporal
     * @param observaciones
     * @param cromosomas
     * Modfica los datos que hemos metido, seria como un Setter
     */
    public final void modificarDatos(String codigoReferencia, LocalDate fechaNacimiento, int pesoEnGramos,
                               float temperaturaCorporal, String observaciones, Cromosomas cromosomas){
        if (codigoReferencia==null||codigoReferencia.isBlank()){
            throw new IllegalArgumentException("No puede estar vacia");
        }
        if(fechaNacimiento==null){
            throw new IllegalArgumentException("No puede estar vacio");
        }
        if (fechaNacimiento.isAfter(LocalDate.now())){
            throw new IllegalArgumentException("No puede ser una fecha futura");
        }
        if (pesoEnGramos<=0){
            throw new IllegalArgumentException("No puede ser un peso negativo o igual a 0");
        }
        if(temperaturaCorporal<30||temperaturaCorporal>45||!Float.isFinite(temperaturaCorporal)){
            throw new IllegalArgumentException("La temperatura debe de estar entre 30ºC y 45ªC");
        }
        if (cromosomas == null) {
            throw new IllegalArgumentException("Los cromosomas no pueden estar vacíos");
        }

        this.codigoReferencia = codigoReferencia;
        this.fechaNacimiento = fechaNacimiento;
        this.pesoEnGramos = pesoEnGramos;
        this.temperaturaCorporal = temperaturaCorporal;
        if(observaciones==null){
            this.observaciones = "";
        }else{
            this.observaciones = observaciones;
        }
        this.cromosoma=cromosomas;

    }


    @Override
    public String toString() {
        return "Codigo:" +codigoReferencia
                +"\nFecha de nacimiento: "+fechaNacimiento
                +"\nPeso:"+pesoEnGramos +"g"
                +"\nSexo:"+getSexo()
                +"\nTemperatura:"+ temperaturaCorporal+"ºC"
                +"\nObservaciones:"+observaciones
                +"\nCromosomas:"+cromosoma
                +"\nEsteril:"+(esEsteril()?"si":"no")
                +"\nPoligamos:"+(esPoligamo()?"si":"no");
    }

}
