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