/* =====================================================================
   SIGH_GR01 - LOGIN y DEPARTAMENTOS con MongoDB Atlas
   Base de datos : sigh_mongo
   Ejecutar      : mongosh "mongodb+srv://<usuario>:<clave>@cluster0.8vvhasv.mongodb.net/" sigh_gr01_mongo.js
   ATENCION      : el script es destructivo, borra y vuelve a crear las
                   colecciones (drop) antes de insertar los datos semilla.
   Equivalencias con el modelo relacional (MySQL):
       XEUSU_USUAR  ->  usuarios       (_id = XEUSU_LOGIN)
       PEDEP_DEPAR  ->  departamentos  (_id = PEDEP_CODIGO)
   ===================================================================== */

const crypto = require('crypto');
db = db.getSiblingDB('sigh_mongo');

// Mismo formato que ec.edu.monster.modelo.Hash: PBKDF2-HMAC-SHA256, 210 000 iteraciones,
// 256 bits, sal aleatoria de 16 bytes; sal y hash se guardan en Base64.
function credencial(clave) {
    const sal = crypto.randomBytes(16);
    const hash = crypto.pbkdf2Sync(clave, sal, 210000, 32, 'sha256');
    return { sal: sal.toString('base64'), hash: hash.toString('base64') };
}

/* ---------- 1. Limpieza ---------- */
['usuarios', 'departamentos'].forEach(c => db.getCollection(c).drop());

/* ---------- 2. Colecciones con validacion ($jsonSchema) ---------- */
db.createCollection('usuarios', {
    validator: { $jsonSchema: {
        bsonType: 'object',
        required: ['_id', 'nombre', 'sal', 'hash', 'intentos'],
        properties: {
            _id: { bsonType: 'string', minLength: 1, maxLength: 64, description: 'login del usuario' },
            nombre: { bsonType: 'string', minLength: 1 },
            sal: { bsonType: 'string', minLength: 24, maxLength: 24, description: '16 bytes en Base64' },
            hash: { bsonType: 'string', minLength: 44, maxLength: 44, description: '32 bytes en Base64' },
            intentos: { bsonType: 'int', minimum: 0, maximum: 5 },
            bloqueadoHasta: { bsonType: ['date', 'null'] }
        }
    } }
});

db.createCollection('departamentos', {
    validator: { $jsonSchema: {
        bsonType: 'object',
        required: ['_id'],
        properties: {
            _id: { bsonType: 'string', pattern: '^[A-Z0-9]{1,3}$', description: 'codigo de 1 a 3 letras o numeros' },
            descripcion: { bsonType: ['string', 'null'], maxLength: 50 }
        }
    } }
});
// El _id ya es unico: no hacen falta indices adicionales para login ni para el codigo del departamento.

/* ---------- 3. Datos semilla ---------- */
db.usuarios.insertMany([
    { _id: 'sullivan', nombre: 'Sullivan James', clave: 'Sulley2026!' },
    { _id: 'prueba',   nombre: 'Usuario de Prueba', clave: 'Sulley2026!' }
].map(u => Object.assign({ _id: u._id, nombre: u.nombre }, credencial(u.clave),
    { intentos: NumberInt(0), bloqueadoHasta: null })));

db.departamentos.insertMany([
    { _id: 'DIR', descripcion: 'Dirección General y Médica' },
    { _id: 'ADM', descripcion: 'Admisión y Gestión de Pacientes' },
    { _id: 'MED', descripcion: 'Servicio Médico y Consulta Externa' },
    { _id: 'ENF', descripcion: 'Servicio de Enfermería' },
    { _id: 'LAB', descripcion: 'Laboratorio Clínico y Patología' },
    { _id: 'FAR', descripcion: 'Farmacia Hospitalaria y Almacén' },
    { _id: 'FIN', descripcion: 'Finanzas, Caja y Facturación' },
    { _id: 'SIS', descripcion: 'Tecnologías de la Información' }
]);

/* ---------- 4. Verificacion ---------- */
print('Base: ' + db.getName());
['usuarios', 'departamentos']
    .forEach(c => print('  ' + c.padEnd(15) + db.getCollection(c).countDocuments() + ' documentos'));
try {
    db.departamentos.insertOne({ _id: 'ABCD', descripcion: 'codigo invalido' });
    print('  ERROR: la validacion no rechazo el codigo ABCD');
} catch (e) {
    print('  Validacion OK: codigo ABCD rechazado (codigo ' + e.code + ')');
}
