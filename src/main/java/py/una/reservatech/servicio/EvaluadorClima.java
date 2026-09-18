package py.una.reservatech.servicio;

import java.util.Locale;

import py.una.reservatech.entidad.Clima;

public final class EvaluadorClima {
    private EvaluadorClima() {
    }

    public static EvaluacionClima evaluar(Clima clima) {
        if (clima == null) {
            return new EvaluacionClima(false, "No se obtuvo informacion climatica");
        }
        if (clima.getProbabilidadLluvia() >= 60) {
            return new EvaluacionClima(false, "Probabilidad de lluvia igual o superior al 60 por ciento");
        }
        if (clima.getTemperatura() >= 40) {
            return new EvaluacionClima(false, "Temperatura igual o superior a 40 grados");
        }
        if (clima.getTemperatura() <= 5) {
            return new EvaluacionClima(false, "Temperatura igual o inferior a 5 grados");
        }
        String condicion = clima.getCondicion() == null ? "" : clima.getCondicion().toLowerCase(Locale.ROOT);
        if (condicion.contains("tormenta")) {
            return new EvaluacionClima(false, "Se detecto una condicion de tormenta");
        }
        return new EvaluacionClima(true, "Clima adecuado para alquilar");
    }
}
