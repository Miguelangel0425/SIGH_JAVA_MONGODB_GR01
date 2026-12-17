package ec.edu.monster.modelo;

public record Usuario(String login, String nombre) {
    public String getLogin() {
        return login;
    }

    public String getNombre() {
        return nombre;
    }
}
