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