package ec.edu.monster.modelo;

import static com.mongodb.client.model.Filters.eq;
import static com.mongodb.client.model.Updates.set;

import com.mongodb.ErrorCategory;
import com.mongodb.MongoWriteException;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Sorts;
import java.util.ArrayList;
import java.util.List;
import org.bson.Document;

public final class CatalogoDepartamentos {
    private MongoCollection<Document> col() {
        return BaseMongo.coleccion("departamentos");
    }

    private static Departamento aDepartamento(Document d) {
        return new Departamento(d.getString("_id"), d.getString("descripcion"));
    }

    public List<Departamento> listar() {
        List<Departamento> lista = new ArrayList<>();
        for (Document d : col().find().sort(Sorts.ascending("_id"))) {
            lista.add(aDepartamento(d));
        }
        return lista;
    }

    public Departamento buscar(String codigo) {
        Document d = col().find(eq("_id", codigo)).first();
        return d == null ? null : aDepartamento(d);
    }

    // false si el código ya existe.
    public boolean crear(Departamento d) {
        try {
            col().insertOne(new Document("_id", d.codigo()).append("descripcion", d.descripcion()));
            return true;
        } catch (MongoWriteException e) {
            if (e.getError().getCategory() == ErrorCategory.DUPLICATE_KEY) {
                return false;
            }
            throw e;
        }
    }

    public boolean editar(Departamento d) {
        return col().updateOne(eq("_id", d.codigo()), set("descripcion", d.descripcion())).getMatchedCount() > 0;
    }

    public boolean eliminar(String codigo) {
        return col().deleteOne(eq("_id", codigo)).getDeletedCount() > 0;
    }

}
