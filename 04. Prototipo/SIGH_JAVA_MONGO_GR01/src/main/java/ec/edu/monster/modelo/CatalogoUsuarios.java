package ec.edu.monster.modelo;

import static com.mongodb.client.model.Filters.eq;
import static com.mongodb.client.model.Updates.combine;
import static com.mongodb.client.model.Updates.set;
import static com.mongodb.client.model.Updates.unset;

import com.mongodb.client.MongoCollection;
import java.util.Date;
import org.bson.Document;

// Colección "usuarios": { _id: login, nombre, sal, hash, intentos, bloqueadoHasta }.
public final class CatalogoUsuarios {
    public enum Resultado { OK, INVALIDO, BLOQUEADO }

    private static final int MAX_INTENTOS = 5;
    private static final long BLOQUEO_MS = 5 * 60 * 1000L;
    private static final String SAL_FALSA = Hash.nuevaSal();
    private static final String HASH_FALSO = Hash.derivar("no-existe", SAL_FALSA);

    private MongoCollection<Document> col() {
        return BaseMongo.coleccion("usuarios");
    }

    public void crearSiNoExiste(String login, String nombre, String clave) {
        if (col().countDocuments(eq("_id", login)) > 0) {
            return;
        }
        String sal = Hash.nuevaSal();
        col().insertOne(new Document("_id", login).append("nombre", nombre).append("sal", sal)
                .append("hash", Hash.derivar(clave, sal)).append("intentos", 0).append("bloqueadoHasta", null));
    }

    public Usuario buscar(String login) {
        Document u = col().find(eq("_id", login)).first();
        return u == null ? null : new Usuario(login, u.getString("nombre"));
    }

    public Resultado autenticar(String login, String clave) {
        Document u = col().find(eq("_id", login)).first();
        if (u == null) {
            Hash.coincide(clave, SAL_FALSA, HASH_FALSO); // mismo costo que un usuario real
            return Resultado.INVALIDO;
        }
        Date hasta = u.getDate("bloqueadoHasta");
        if (hasta != null && hasta.after(new Date())) {
            return Resultado.BLOQUEADO;
        }
        if (Hash.coincide(clave, u.getString("sal"), u.getString("hash"))) {
            col().updateOne(eq("_id", login), combine(set("intentos", 0), unset("bloqueadoHasta")));
            return Resultado.OK;
        }
        Number previos = u.get("intentos", Number.class);
        int intentos = (previos == null ? 0 : previos.intValue()) + 1;
        if (intentos >= MAX_INTENTOS) {
            col().updateOne(eq("_id", login), combine(set("intentos", 0),
                    set("bloqueadoHasta", new Date(System.currentTimeMillis() + BLOQUEO_MS))));
            return Resultado.BLOQUEADO;
        }
        col().updateOne(eq("_id", login), set("intentos", intentos));
        return Resultado.INVALIDO;
    }
}
