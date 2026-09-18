package py.una.reservatech.entidad;

public class Cancha {
    private int idCancha;
    private String nombre;
    private String ubicacion;
    private String idEstacionClima;
    private double latitud;
    private double longitud;
    private boolean activa;

    public int getIdCancha() {
        return idCancha;
    }

    public void setIdCancha(int idCancha) {
        this.idCancha = idCancha;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getUbicacion() {
        return ubicacion;
    }

    public void setUbicacion(String ubicacion) {
        this.ubicacion = ubicacion;
    }

    public String getIdEstacionClima() {
        return idEstacionClima;
    }

    public void setIdEstacionClima(String idEstacionClima) {
        this.idEstacionClima = idEstacionClima;
    }

    public double getLatitud() {
        return latitud;
    }

    public void setLatitud(double latitud) {
        this.latitud = latitud;
    }

    public double getLongitud() {
        return longitud;
    }

    public void setLongitud(double longitud) {
        this.longitud = longitud;
    }

    public boolean isActiva() {
        return activa;
    }

    public void setActiva(boolean activa) {
        this.activa = activa;
    }
}

