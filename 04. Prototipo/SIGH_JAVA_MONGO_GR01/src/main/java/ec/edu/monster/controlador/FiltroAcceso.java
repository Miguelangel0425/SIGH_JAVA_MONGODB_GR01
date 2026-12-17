package ec.edu.monster.controlador;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

// Todo exige sesión salvo el acceso (/, /acceso, /login, /salir) y los recursos estáticos.
@WebFilter("/*")
public final class FiltroAcceso implements Filter {
    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain cadena)
            throws IOException, ServletException {
        HttpServletRequest solicitud = (HttpServletRequest) req;
        HttpServletResponse respuesta = (HttpServletResponse) res;
        String ruta = solicitud.getServletPath();
        boolean publica = ruta.isEmpty() || ruta.equals("/") || ruta.equals("/acceso") || ruta.equals("/login")
                || ruta.equals("/salir") || ruta.equals("/favicon.ico") || ruta.startsWith("/css/")
                || ruta.startsWith("/js/") || ruta.startsWith("/resources/");
        if (publica || SesionAcceso.usuario(solicitud.getSession(false)) != null) {
            respuesta.setHeader("X-Content-Type-Options", "nosniff");
            cadena.doFilter(req, res);
        } else {
            respuesta.sendRedirect(solicitud.getContextPath() + "/acceso");
        }
    }
}
