package cl.duoc.pulsogym.excepcion;

import java.util.Map;

// Error de validación de un campo que no se puede expresar con anotaciones (ej: contraseña al crear)
public class DatosInvalidosException extends RuntimeException {

    private final Map<String, String> errores;

    public DatosInvalidosException(String campo, String mensaje) {
        super(mensaje);
        this.errores = Map.of(campo, mensaje);
    }

    public Map<String, String> getErrores() {
        return errores;
    }
}
