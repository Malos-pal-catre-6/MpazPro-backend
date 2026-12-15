-- ============================================================================
-- Migración: Materia como entidad real (reemplaza Contenido.asignatura)
-- ----------------------------------------------------------------------------
-- IMPORTANTE: spring.jpa.hibernate.ddl-auto=update NO elimina columnas ni
-- quita restricciones NOT NULL de columnas viejas. Por eso este script se
-- ejecuta a mano, UNA SOLA VEZ, en el SQL editor de Neon (o con psql),
-- ANTES de levantar el backend nuevo.
--
-- Orden sugerido:
--   1) Corre los pasos 1-4 de este script.
--   2) Elige la OPCION A o la OPCION B segun si quieres conservar o no el
--      contenido de prueba que ya creaste.
--   3) Corre los pasos 6 y 7.
--   4) Recien ahi levanta el backend nuevo (el DataSeeder va a completar
--      cualquier materia del catalogo que falte).
-- ============================================================================

-- 1) Tabla de materias (catalogo). Si Hibernate ya la creo al probar el
--    backend nuevo, este CREATE no hace nada (IF NOT EXISTS).
CREATE TABLE IF NOT EXISTS materias (
    id BIGSERIAL PRIMARY KEY,
    tipo VARCHAR(50) NOT NULL UNIQUE,
    nombre VARCHAR(100) NOT NULL,
    activa BOOLEAN NOT NULL DEFAULT TRUE
);

-- 2) Tabla intermedia docente <-> materia (quien dicta que materia)
CREATE TABLE IF NOT EXISTS materia_docente (
    materia_id BIGINT NOT NULL REFERENCES materias (id),
    docente_id BIGINT NOT NULL REFERENCES usuarios (id),
    PRIMARY KEY (materia_id, docente_id)
);

-- 3) Catalogo por defecto (el backend tambien lo crea solo al iniciar via
--    DataSeeder, pero lo dejamos aqui por si quieres dejarlo listo de una).
INSERT INTO materias (tipo, nombre) VALUES
    ('MATEMATICAS', 'Matemáticas'),
    ('LENGUAJE', 'Lenguaje y Comunicación'),
    ('INGLES', 'Inglés'),
    ('HISTORIA', 'Historia, Geografía y Ciencias Sociales'),
    ('CIENCIAS_NATURALES', 'Ciencias Naturales'),
    ('EDUCACION_FISICA', 'Educación Física y Salud'),
    ('ARTES_VISUALES', 'Artes Visuales'),
    ('MUSICA', 'Música'),
    ('TECNOLOGIA', 'Tecnología'),
    ('RELIGION', 'Religión'),
    ('ORIENTACION', 'Orientación')
ON CONFLICT (tipo) DO NOTHING;

-- 4) Agrega la columna nueva a contenidos, SIN exigir NOT NULL todavia
--    (porque las filas que ya existen no tienen materia_id).
ALTER TABLE contenidos ADD COLUMN IF NOT EXISTS materia_id BIGINT REFERENCES materias (id);


-- ============================================================================
-- OPCION A (recomendada si lo de "contenidos" es solo prueba/desarrollo):
-- borra todo el contenido viejo y arranca limpio con el flujo nuevo
-- (Docente entra, UTP ya le asigno una materia, crea la unidad eligiendola
-- de un selector). OJO: esto borra tambien preguntas e intentos asociados.
-- Descomenta las 3 lineas si es tu caso.
-- ============================================================================
-- DELETE FROM intentos;
-- DELETE FROM preguntas;
-- DELETE FROM contenidos;


-- ============================================================================
-- OPCION B (si quieres conservar el contenido ya creado):
-- mapea cada "asignatura" de texto libre a la materia real mas parecida.
-- Ajusta/agrega estos UPDATE segun los nombres que realmente usaste.
-- ============================================================================
-- UPDATE contenidos SET materia_id = (SELECT id FROM materias WHERE tipo = 'MATEMATICAS')
--   WHERE LOWER(asignatura) LIKE '%matemat%';
-- UPDATE contenidos SET materia_id = (SELECT id FROM materias WHERE tipo = 'LENGUAJE')
--   WHERE LOWER(asignatura) LIKE '%lenguaje%' OR LOWER(asignatura) LIKE '%comunicacion%';
-- UPDATE contenidos SET materia_id = (SELECT id FROM materias WHERE tipo = 'INGLES')
--   WHERE LOWER(asignatura) LIKE '%ingles%';
-- -- repite para el resto de materias que hayas usado (historia, ciencias, etc.)

-- Revisa que no haya quedado ninguna fila sin materia_id:
-- SELECT id, asignatura FROM contenidos WHERE materia_id IS NULL;
-- Si queda alguna, asignale una materia a mano:
-- UPDATE contenidos SET materia_id = <id_de_materia> WHERE id = <id_de_contenido>;


-- ============================================================================
-- 6) Una vez que TODAS las filas de contenidos tengan materia_id (opcion A
--    la deja vacia de filas, opcion B las deja todas con materia_id), hazla
--    obligatoria y elimina la columna vieja de texto libre.
-- ============================================================================
ALTER TABLE contenidos ALTER COLUMN materia_id SET NOT NULL;
ALTER TABLE contenidos DROP COLUMN IF EXISTS asignatura;

-- 7) Si seguiste la OPCION B (conservaste contenido), asigna a cada docente
--    que ya tenia contenido creado la materia correspondiente, para que
--    pueda seguir creando unidades ahi (si no, el backend le va a decir
--    "no tienes asignada esa materia").
-- INSERT INTO materia_docente (materia_id, docente_id)
--   SELECT DISTINCT c.materia_id, c.docente_id FROM contenidos c
--   ON CONFLICT DO NOTHING;
