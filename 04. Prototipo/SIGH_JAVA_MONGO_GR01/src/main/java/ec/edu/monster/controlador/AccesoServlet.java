package ec.edu.monster.controlador;

import ec.edu.monster.modelo.CatalogoUsuarios;
import ec.edu.monster.modelo.Usuario;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Optional;

@WebServlet(urlPatterns = {"", "/acceso", "/login", "/inicio", "/salir"})
public final class AccesoServlet extends HttpServlet {
    private final CatalogoUsuarios usuarios = new CatalogoUsuarios();

    @Override
    protected void doGet(HttpServletRequest solicitud, HttpServletResponse respuesta)
            throws ServletException, IOException {
        HttpSession sesion = solicitud.getSession(false);
        Usuario usuario = SesionAcceso.usuario(sesion);
        switch (solicitud.getServletPath()) {
            case "", "/acceso" -> {
                if (usuario != null) {
                    redirigir(solicitud, respuesta, "/inicio");
                } else {
                    mostrarAcceso(solicitud, respuesta, "", "", 200);
                }
            }
            case "/inicio" -> {
                if (usuario == null) {
                    redirigir(solicitud, respuesta, "/");
                } else {
                    solicitud.setAttribute("nombre", usuario.nombre());
                    solicitud.setAttribute("token", SesionAcceso.token(sesion));
                    mostrar(solicitud, respuesta, "/WEB-INF/frminicio.jsp");
                }
            }
            default -> respuesta.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
        }
    }

    @Override
    protected void doPost(HttpServletRequest solicitud, HttpServletResponse respuesta)
            throws ServletException, IOException {
        String ruta = solicitud.getServletPath();
        if (!"/login".equals(ruta) && !"/salir".equals(ruta)) {
            respuesta.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
            return;
        }
        solicitud.setCharacterEncoding(StandardCharsets.UTF_8.name());
        HttpSession sesion = solicitud.getSession(false);
        if (solicitud.getContentLengthLong() > 4096
                || !SesionAcceso.tokenValido(sesion, solicitud.getParameter("token"))) {
            respuesta.sendError(HttpServletResponse.SC_BAD_REQUEST, "Formulario inválido o vencido.");
            return;
        }
        if ("/salir".equals(ruta)) {
            sesion.invalidate();
            redirigir(solicitud, respuesta, "/");
            return;
        }
        ingresar(solicitud, respuesta, sesion);
    }

    private void ingresar(HttpServletRequest solicitud, HttpServletResponse respuesta, HttpSession sesion)
            throws ServletException, IOException {
        String nombre = Optional.ofNullable(solicitud.getParameter("nombre")).orElse("").trim();
        String clave = Optional.ofNullable(solicitud.getParameter("clave")).orElse("");
        if (nombre.isEmpty() || nombre.length() > 64 || clave.isEmpty() || clave.length() > 128) {
            mostrarAcceso(solicitud, respuesta, nombre, "Ingresa un usuario y una contraseña válidos.", 400);
            return;
        }
        CatalogoUsuarios.Resultado r = usuarios.autenticar(nombre, clave);
        if (r == CatalogoUsuarios.Resultado.BLOQUEADO) {
            mostrarAcceso(solicitud, respuesta, nombre,
                    "Cuenta bloqueada por intentos fallidos. Espera 5 minutos.", 423);
            return;
        }
        if (r != CatalogoUsuarios.Resultado.OK) {
            mostrarAcceso(solicitud, respuesta, nombre, "Usuario o contraseña incorrectos.", 401);
            return;
        }
        solicitud.changeSessionId(); // evita la fijación de sesión
        SesionAcceso.iniciar(sesion, usuarios.buscar(nombre));
        sesion.removeAttribute("token");
        redirigir(solicitud, respuesta, "/inicio");
    }

    private void mostrarAcceso(HttpServletRequest solicitud, HttpServletResponse respuesta, String nombre,
                               String error, int estado) throws ServletException, IOException {
        solicitud.setAttribute("nombre", nombre);
        solicitud.setAttribute("error", error);
        solicitud.setAttribute("token", SesionAcceso.token(solicitud.getSession()));
        respuesta.setStatus(estado);
        mostrar(solicitud, respuesta, "/WEB-INF/frmlogin.jsp");
    }

    private static void mostrar(HttpServletRequest solicitud, HttpServletResponse respuesta, String vista)
            throws ServletException, IOException {
        respuesta.setHeader("Cache-Control", "no-store");
        solicitud.getRequestDispatcher(vista).forward(solicitud, respuesta);
    }

    private static void redirigir(HttpServletRequest solicitud, HttpServletResponse respuesta, String ruta) {
        respuesta.setHeader("Cache-Control", "no-store");
        respuesta.setStatus(HttpServletResponse.SC_SEE_OTHER);
        respuesta.setHeader("Location", solicitud.getContextPath() + ruta);
    }
}
