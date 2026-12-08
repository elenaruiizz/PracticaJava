package Practica;

import java.util.ArrayList;
import java.util.List;

public class ResultadoRepeticion {
    private final long semilla;
    private final ArrayList<EstadoCiclo> estados = new ArrayList<>();
    private boolean truncada = false;

    public ResultadoRepeticion(long semilla) {
        this.semilla = semilla;
    }

    void anadirEstado(EstadoCiclo estado) { estados.add(estado); }
    void marcarTruncada() { truncada = true; }

    public long getSemilla() { return semilla; }
    public List<EstadoCiclo> getEstados() { return estados; }
    public boolean isTruncada() { return truncada; }

    /** @return el número de ratones en el último ciclo calculado */
    public int getTamanoFinal() {
        return estados.get(estados.size() - 1).getTotal();
    }
}
