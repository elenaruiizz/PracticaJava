package Practica;
import java.io.IOException;

public class DiasIncompatiblesException extends IOException {

    private final int diasArchivo;

    public DiasIncompatiblesException(int diasArchivo) {
        super("Los días de permanencia del archivo (" + diasArchivo
                + ") no son un múltiplo de 45 entre 45 y 630");
        this.diasArchivo = diasArchivo;
    }

    /** @return los días que trae el archivo */
    public int getDiasArchivo() {
        return diasArchivo;
    }
}
