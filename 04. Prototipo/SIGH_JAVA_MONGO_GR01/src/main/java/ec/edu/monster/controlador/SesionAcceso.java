package ec.edu.monster.controlador;

import ec.edu.monster.modelo.Usuario;
import jakarta.servlet.http.HttpSession;
import java.security.SecureRandom;
import java.util.Base64;

// Usuario autenticado y token CSRF guardados en la sesión.
public final class SesionAcceso {
    private static final String USUARIO = "usuario";
    private static final String TOKEN = "token";
    private static final SecureRandom AZAR = new SecureRandom();

    private SesionAcceso() {
    }

    public static Usuario usuario(HttpSession sesion) {
        return sesion == null ? null : (Usuario) sesion.getAttribute(USUARIO);
    }

    public static void iniciar(HttpSession sesion, Usuario usuario) {
        sesion.setAttribute(USUARIO, usuario);
    }

    public static String token(HttpSession sesion) {
        String t = (String) sesion.getAttribute(TOKEN);
        if (t == null) {
            byte[] b = new byte[24];
            AZAR.nextBytes(b);
            t = Base64.getUrlEncoder().withoutPadding().encodeToString(b);
            sesion.setAttribute(TOKEN, t);
        }
        return t;
    }

    public static boolean tokenValido(HttpSession sesion, String recibido) {
        return sesion != null && recibido != null && token(sesion).equals(recibido);
    }
}
