package com.sakila.data;

import com.sakila.data.ConexionDB;
import com.sakila.models.Film;
import com.sakila.models.Inventory;
import com.sakila.models.Store;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public final class InventoryData extends DataContext<Inventory> {

    /**
     * Constructor: describe la tabla <code>inventory</code>.
     */
    public InventoryData() {
        super(Inventory.class, "inventory", new String[]{"inventory_id"}, true,
                new String[]{"film_id", "store_id"},
                new String[]{"CAST(inventory_id AS CHAR)"},
                "store_id", "last_update", "inventory_id");
    }

    @Override
    protected Inventory map(ResultSet rs) throws SQLException {
        Inventory e = new Inventory();
        e.setInventoryId(rs.getInt("inventory_id"));
        remember(e);
        e.setFilm(ref(Film.class, nint(rs, "film_id")));
        e.setStore(ref(Store.class, nint(rs, "store_id")));
        return e;
    }

    @Override
    protected Object[] values(Inventory e) {
        return new Object[]{fkId(e.getFilm()), fkId(e.getStore())};
    }

    @Override
    protected void assignKey(Inventory e, long key) {
        e.setInventoryId((int) key);
    }

    @Override
    protected String deleteRule(Inventory e) throws SQLException {
        try (PreparedStatement ps = ConexionDB.get().prepareStatement("SELECT COUNT(*) FROM rental WHERE inventory_id = ? AND return_date IS NULL")) {
            ps.setObject(1, e.getId());
            try (var rs = ps.executeQuery()) {
                if (rs.next() && rs.getInt(1) > 0) {
                    return String.format("La copia está rentada actualmente (%d renta(s) sin devolver).", rs.getInt(1));
                }
            }
        }
        return null;
    }
}
