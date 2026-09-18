package py.una.reservatech.entidad;

public class ResultadoConsulta {
    private boolean puedeAlquilar;
    private boolean disponible;
    private boolean climaAdecuado;
    private String motivo;
    private Cancha cancha;
    private Disponibilidad disponibilidad;
    private Clima clima;
    private long idConsultaClima;
    private Long idReserva;

    public boolean isPuedeAlquilar() {
        return puedeAlquilar;
    }

    public void setPuedeAlquilar(boolean puedeAlquilar) {
        this.puedeAlquilar = puedeAlquilar;
    }

    public boolean isDisponible() {
        return disponible;
    }

    public void setDisponible(boolean disponible) {
        this.disponible = disponible;
    }

    public boolean isClimaAdecuado() {
        return climaAdecuado;
    }

    public void setClimaAdecuado(boolean climaAdecuado) {
        this.climaAdecuado = climaAdecuado;
    }

    public String getMotivo() {
        return motivo;
    }

    public void setMotivo(String motivo) {
        this.motivo = motivo;
    }

    public Cancha getCancha() {
        return cancha;
    }

    public void setCancha(Cancha cancha) {
        this.cancha = cancha;
    }

    public Disponibilidad getDisponibilidad() {
        return disponibilidad;
    }

    public void setDisponibilidad(Disponibilidad disponibilidad) {
        this.disponibilidad = disponibilidad;
    }

    public Clima getClima() {
        return clima;
    }

    public void setClima(Clima clima) {
        this.clima = clima;
    }

    public long getIdConsultaClima() {
        return idConsultaClima;
    }

    public void setIdConsultaClima(long idConsultaClima) {
        this.idConsultaClima = idConsultaClima;
    }

    public Long getIdReserva() {
        return idReserva;
    }

    public void setIdReserva(Long idReserva) {
        this.idReserva = idReserva;
    }

    public String comoRespuesta() {
        StringBuilder respuesta = new StringBuilder("OK");
        if (idReserva != null) {
            respuesta.append("|RESERVA_ID=").append(idReserva);
            respuesta.append("|RESERVADA=true");
        }
        if (cancha != null) {
            respuesta.append("|CANCHA=").append(limpio(cancha.getNombre()));
        }
        respuesta.append("|DISPONIBLE=").append(disponible);
        if (clima != null) {
            respuesta.append("|UBICACION_CLIMA=").append(limpio(clima.getUbicacion()));
            respuesta.append("|FECHA_MEDICION=").append(limpio(clima.getFechaHoraMedicion()));
            respuesta.append("|TEMPERATURA=").append(clima.getTemperatura());
            respuesta.append("|SENSACION_TERMICA=").append(clima.getSensacionTermica());
            respuesta.append("|CONDICION=").append(limpio(clima.getCondicion()));
            respuesta.append("|LLUVIA=").append(clima.getProbabilidadLluvia());
        }
        respuesta.append("|CLIMA_ADECUADO=").append(climaAdecuado);
        respuesta.append("|PUEDE_ALQUILAR=").append(puedeAlquilar);
        respuesta.append("|MOTIVO=").append(limpio(motivo));
        return respuesta.toString();
    }

    private String limpio(String valor) {
        return valor == null ? "" : valor.replace('|', '/').replace('\n', ' ').replace('\r', ' ');
    }
}
