package com.sakila.controllers;

import com.sakila.data.ConexionDB;
import com.sakila.models.Film;
import com.sakila.models.Inventory;
import com.sakila.data.SchemaInfo;
import com.sakila.models.Store;
import com.sakila.data.Managers;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class InventoryController extends Controller<Inventory> {

    /** Crea el controlador enlazado al modelo de Inventory. */
    public InventoryController() {
        super(Managers.of(Inventory.class));
    }

    /**
     * Cuenta las copias activas de una película.
     *
     * @param filmId  id de la película
     * @param storeId id de la tienda, o null para todas
     * @return cantidad de copias
     */
    public int countCopies(Integer filmId, Integer storeId) {
        String sql = "SELECT COUNT(*) FROM inventory i WHERE i.film_id = ?"
                + (storeId == null ? "" : " AND i.store_id = ?") + SchemaInfo.activeCond("inventory", "i");
        try (PreparedStatement ps = ConexionDB.get().prepareStatement(sql)) {
            ps.setInt(1, filmId);
            if (storeId != null) {
                ps.setInt(2, storeId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException ex) {
            setMensaje(ex.getMessage());
            return 0;
        }
    }

    /**
     * Indica si una copia está disponible (no tiene una renta sin devolver).
     *
     * @param inventoryId id de la copia
     * @return true si está disponible
     */
    public boolean isAvailable(int inventoryId) {
        String sql = "SELECT COUNT(*) FROM rental WHERE inventory_id = ? AND return_date IS NULL";
        try (PreparedStatement ps = ConexionDB.get().prepareStatement(sql)) {
            ps.setInt(1, inventoryId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) == 0;
            }
        } catch (SQLException ex) {
            setMensaje(ex.getMessage());
            return false;
        }
    }

    /**
     * Copias disponibles de una película en una tienda.
     *
     * @param filmId  película
     * @param storeId tienda
     * @return copias que se pueden rentar ahora
     */
    public List<Inventory> availableCopies(int filmId, int storeId) {
        List<Inventory> out = new ArrayList<>();
        for (Inventory i : model.get("", storeId)) {
            if (i.getFilm() != null && i.getFilm().getFilmId() == filmId && isAvailable(i.getInventoryId())) {
                out.add(i);
            }
        }
        return out;
    }

    /**
     * Agrega copias de una película a una tienda.
     *
     * @param film  película
     * @param store tienda
     * @param n     cantidad de copias (1 a 50)
     * @return cantidad de copias creadas
     */
    public int addCopies(Film film, Store store, int n) {
        setMensaje("");
        if (n < 1 || n > 50) {
            setMensaje("La cantidad debe estar entre 1 y 50.");
            return 0;
        }
        int created = 0;
        for (int i = 0; i < n; i++) {
            if (model.post(new Inventory(null, film, store))) {
                created++;
            } else {
                setMensaje(model.getMessage());
                break;
            }
        }
        return created;
    }
}
