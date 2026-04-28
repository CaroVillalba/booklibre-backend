--- Punto 1
CREATE FUNCTION current_year_booking_by_user (UserId INT)
RETURNS SETOF libro AS $$
  BEGIN
    RETURN QUERY
      SELECT public.libro.* FROM public.libro
        INNER JOIN public.reserva
        ON public.reserva.libro_id = public.libro.id
    WHERE public.reserva.lector_id = UserId
      AND EXTRACT(year FROM public.reserva.fecha_desde) = date_part('year', CURRENT_DATE)
    ORDER BY public.libro.id ASC;
  END;
$$ LANGUAGE plpgsql;


--- Punto 2

-- Tabla de auditoría
CREATE TABLE IF NOT EXISTS auditoria_rating_libro (
    id_auditoria SERIAL PRIMARY KEY,
    id_libro BIGINT NOT NULL,
    fecha_actualizacion TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    rating_anterior DOUBLE PRECISION,
    rating_nuevo DOUBLE PRECISION,
    FOREIGN KEY (id_libro) REFERENCES libro(id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_auditoria_rating_libro ON auditoria_rating_libro(id_libro);

-- Función del trigger
CREATE OR REPLACE FUNCTION registrar_cambio_rating()
RETURNS TRIGGER AS $$
BEGIN
    IF OLD.rating_promedio IS DISTINCT FROM NEW.rating_promedio THEN
        INSERT INTO auditoria_rating_libro (
            id_libro,
            fecha_actualizacion,
            rating_anterior,
            rating_nuevo
        ) VALUES (
            NEW.id,
            CURRENT_TIMESTAMP,
            OLD.rating_promedio,
            NEW.rating_promedio
        );
    END IF;

    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

-- Trigger
DROP TRIGGER IF EXISTS trigger_auditoria_rating ON libro;
CREATE TRIGGER trigger_auditoria_rating
AFTER UPDATE ON libro
FOR EACH ROW
EXECUTE FUNCTION registrar_cambio_rating();


--Punto3
CREATE FUNCTION usuariosConMuchasReservas(n_limite INT)
    RETURNS SETOF usuarios as $$
BEGIN
RETURN QUERY
SELECT u.* from usuarios u
                    JOIN reserva r ON r.lector_id = u.id
GROUP BY u.id
HAVING COUNT(r.id) > n_limite;
END;
$$ LANGUAGE plpgsql;


--Punto 4
ALTER TABLE usuarios
ALTER COLUMN biblio_karmas SET NOT NULL;

ALTER TABLE usuarios
ALTER COLUMN biblio_karmas SET DEFAULT 0;

ALTER TABLE usuarios
ADD CONSTRAINT chk_bibliokarmas_no_negativo
    CHECK (biblio_karmas >= 0);


--Punto 5
CREATE VIEW vista_usuarios_con_mas_de_2_reservas_devueltas AS
SELECT
    u.id,
    u.nombre,
    u.email,
    COUNT(r.id) AS cantidad_reservas_devueltas
FROM usuarios u
         JOIN reserva r ON r.lector_id = u.id
WHERE r.fecha_hasta < CURRENT_DATE
GROUP BY u.id, u.nombre, u.email
HAVING COUNT(r.id) > 2;