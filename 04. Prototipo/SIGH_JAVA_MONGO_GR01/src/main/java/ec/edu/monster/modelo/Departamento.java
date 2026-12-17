package ec.edu.monster.modelo;

import java.util.Locale;

// Colección "departamentos": { _id: código (1 a 3 letras o números), descripcion }.
public record Departamento(String codigo, String descripcion) {
    public static String normalizarCodigo(String codigo) {
        return codigo == null ? "" : codigo.strip().toUpperCase(Locale.ROOT);
    }

    public static boolean codigoValido(String codigo) {
        return codigo.matches("[A-Z0-9]{1,3}");
    }

    public String getCodigo() {
        return codigo;
    }

    public String getDescripcion() {
        return descripcion;
    }
}
