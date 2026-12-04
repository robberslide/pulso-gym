package cl.duoc.pulsogym.excepcion;

// Se lanza cuando una acción no cumple una regla del gimnasio (ej: clase sin cupo)
public class ReglaNegocioException extends RuntimeException {

    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}
