package py.una.reservatech.entidad;

public class Clima {
    private String idEstacion;
    private String ubicacion;
    private String fechaHoraMedicion;
    private double temperatura;
    private double sensacionTermica;
    private String condicion;
    private int probabilidadLluvia;

    public String getIdEstacion() {
        return idEstacion;
    }

    public void setIdEstacion(String idEstacion) {
        this.idEstacion = idEstacion;
    }

    public String getUbicacion() {
        return ubicacion;
    }

    public void setUbicacion(String ubicacion) {
        this.ubicacion = ubicacion;
    }

    public String getFechaHoraMedicion() {
        return fechaHoraMedicion;
    }

    public void setFechaHoraMedicion(String fechaHoraMedicion) {
        this.fechaHoraMedicion = fechaHoraMedicion;
    }

    public double getTemperatura() {
        return temperatura;
    }

    public void setTemperatura(double temperatura) {
        this.temperatura = temperatura;
    }

    public double getSensacionTermica() {
        return sensacionTermica;
    }

    public void setSensacionTermica(double sensacionTermica) {
        this.sensacionTermica = sensacionTermica;
    }

    public String getCondicion() {
        return condicion;
    }

    public void setCondicion(String condicion) {
        this.condicion = condicion;
    }

    public int getProbabilidadLluvia() {
        return probabilidadLluvia;
    }

    public void setProbabilidadLluvia(int probabilidadLluvia) {
        this.probabilidadLluvia = probabilidadLluvia;
    }
}

