package com.sakila.controllers;

import com.sakila.models.Customer;
import com.sakila.data.ConexionDB;
import com.sakila.models.Entity;
import com.sakila.models.Inventory;
import com.sakila.models.Payment;
import com.sakila.models.Rental;
import com.sakila.models.Staff;
import com.sakila.data.DataContext;
import com.sakila.data.Managers;
import com.sakila.util.Config;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

public class RentalController extends Controller<Rental> {

    /** Crea el controlador enlazado al modelo de Rental. */
    public RentalController() {
        super(Managers.of(Rental.class));
    }

    /**
     * Renta una copia a un cliente (la fecha de renta es el momento actual).
     *
     * @param customerId  id del cliente
     * @param inventoryId id de la copia
     * @param staffId     id del empleado que atiende
     * @return la renta creada o null si no se pudo (ver {@link #getMensaje()})
     */
    public Rental rent(int customerId, int inventoryId, int staffId) {
        setMensaje("");
        Customer c = Managers.of(Customer.class).find(customerId);
        Inventory i = Managers.of(Inventory.class).find(inventoryId);
        Staff s = Managers.of(Staff.class).find(staffId);
        String err = requireActive(c, "cliente", customerId);
        if (err == null) {
            err = requireActive(i, "copia de inventario", inventoryId);
        }
        if (err == null) {
            err = requireActive(s, "empleado", staffId);
        }
        if (err == null && !new InventoryController().isAvailable(inventoryId)) {
            err = "La copia #" + inventoryId + " ya está rentada y no ha sido devuelta.";
        }
        if (err != null) {
            setMensaje(err);
            return null;
        }
        Rental r = new Rental(null, LocalDateTime.now().withNano(0), i, c, null, s);
        if (!model.post(r)) {
            setMensaje(model.getMessage());
            return null;
        }
        return r;
    }

    /**
     * Registra la devolución de una renta (fecha de devolución = ahora).
     *
     * @param rentalId id de la renta
     * @return true si se registró
     */
    public boolean returnRental(int rentalId) {
        setMensaje("");
        Rental r = model.get(rentalId).stream().findFirst().orElse(null);
        if (r == null) {
            setMensaje("No existe la renta #" + rentalId + ".");
            return false;
        }
        if (r.getReturnDate() != null) {
            setMensaje("La renta #" + rentalId + " ya fue devuelta el " + r.getReturnDate() + ".");
            return false;
        }
        r.setReturnDate(LocalDateTime.now().withNano(0));
        boolean ok = model.put(r);
        setMensaje(model.getMessage());
        return ok;
    }

    /**
     * Calcula el monto a cobrar: tarifa de la película más mora por los días de atraso.
     *
     * @param r renta
     * @return monto con 2 decimales
     */
    public BigDecimal amountDue(Rental r) {
        BigDecimal rate = r.getInventory().getFilm().getRentalRate();
        LocalDateTime end = r.getReturnDate() == null ? LocalDateTime.now() : r.getReturnDate();
        LocalDateTime due = r.getRentalDate().plusDays(r.getInventory().getFilm().getRentalDuration());
        long late = Math.max(0, ChronoUnit.DAYS.between(due, end));
        BigDecimal fee = new BigDecimal(Config.get("late.fee.per.day", "1.00")).multiply(BigDecimal.valueOf(late));
        return rate.add(fee).setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Cobra una renta creando el pago correspondiente (una renta solo se cobra una vez).
     *
     * @param rentalId id de la renta
     * @param staffId  empleado que cobra
     * @return el pago creado o null si no se pudo
     */
    public Payment charge(int rentalId, int staffId) {
        setMensaje("");
        Rental r = model.get(rentalId).stream().findFirst().orElse(null);
        if (r == null) {
            setMensaje("No existe la renta #" + rentalId + ".");
            return null;
        }
        DataContext<Payment> pm = Managers.of(Payment.class);
        if (!pm.getBy("rental_id", rentalId).isEmpty()) {
            setMensaje("La renta #" + rentalId + " ya fue cobrada.");
            return null;
        }
        Staff s = Managers.of(Staff.class).find(staffId);
        String err = requireActive(s, "empleado", staffId);
        if (err != null) {
            setMensaje(err);
            return null;
        }
        Payment p = new Payment(null, r.getCustomer(), s, r, amountDue(r), LocalDateTime.now().withNano(0));
        if (!pm.post(p)) {
            setMensaje(pm.getMessage());
            return null;
        }
        return p;
    }

    /**
     * Rentas que aún no se han devuelto (las más recientes primero).
     *
     * @param limit máximo de filas
     * @return lista de rentas abiertas
     */
    public List<Rental> openRentals(int limit) {
        setMensaje("");
        List<Rental> out = new ArrayList<>();
        String sql = "SELECT rental_id FROM rental WHERE return_date IS NULL ORDER BY rental_date DESC LIMIT ?";
        try (PreparedStatement ps = ConexionDB.get().prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Rental r = model.find(rs.getInt(1));
                    if (r != null) {
                        out.add(r);
                    }
                }
            }
        } catch (SQLException ex) {
            setMensaje(ex.getMessage());
        }
        return out;
    }

    /**
     * Historial de rentas de un cliente.
     *
     * @param customerId id del cliente
     * @return rentas del cliente
     */
    public List<Rental> rentalsOf(int customerId) {
        return model.get("", customerId);
    }

    /**
     * Verifica que una entidad exista y esté activa.
     *
     * @param e    entidad (puede ser null)
     * @param what descripción para el mensaje
     * @param id   id buscado
     * @return mensaje de error o null si es válida
     */
    private static String requireActive(Entity e, String what, int id) {
        if (e == null) {
            return "No existe " + what + " con id " + id + ".";
        }
        return e.isActive() ? null : "El " + what + " #" + id + " está inactivo.";
    }
}
