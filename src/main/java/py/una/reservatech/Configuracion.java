package py.una.reservatech;

public final class Configuracion {
    private Configuracion() {
    }

    public static String valor(String nombre, String porDefecto) {
        String valor = System.getenv(nombre);
        return valor == null || valor.trim().isEmpty() ? porDefecto : valor.trim();
    }

    public static int entero(String nombre, int porDefecto) {
        return Integer.parseInt(valor(nombre, String.valueOf(porDefecto)));
    }
}

