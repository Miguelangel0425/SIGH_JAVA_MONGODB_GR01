package ec.edu.monster.modelo;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;

// Conexión única a MongoDB Atlas (el cliente ya administra su propio pool de conexiones).
public final class BaseMongo {
    // Cadena de Atlas: Connect > Drivers. Mejor como variable de entorno MONGODB_URI que escrita aquí.
    private static final String URI_POR_DEFECTO =
            "mongodb+srv://macaiza16_db_user:2IwlHSmcgYNOSpNO@cluster0.8vvhasv.mongodb.net/";
    private static final String BASE = "sigh_mongo";
    private static MongoClient cliente;

    private BaseMongo() {
    }

    public static synchronized MongoDatabase base() {
        if (cliente == null) {
            String uri = System.getenv("MONGODB_URI");
            if (uri == null || uri.isBlank()) {
                uri = System.getProperty("mongodb.uri", URI_POR_DEFECTO);
            }
            if (uri.contains("USUARIO:CLAVE")) {
                throw new IllegalStateException(
                        "Falta la cadena de conexión de Atlas: edita BaseMongo.URI_POR_DEFECTO o define MONGODB_URI.");
            }
            cliente = MongoClients.create(uri);
        }
        return cliente.getDatabase(BASE);
    }

    public static MongoCollection<Document> coleccion(String nombre) {
        return base().getCollection(nombre);
    }

    public static synchronized void cerrar() {
        if (cliente != null) {
            cliente.close();
            cliente = null;
        }
    }
}
