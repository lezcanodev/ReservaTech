package py.una.reservatech.servicio;

public class EvaluacionClima {
    private final boolean adecuado;
    private final String motivo;

    public EvaluacionClima(boolean adecuado, String motivo) {
        this.adecuado = adecuado;
        this.motivo = motivo;
    }

    public boolean isAdecuado() {
        return adecuado;
    }

    public String getMotivo() {
        return motivo;
    }
}

