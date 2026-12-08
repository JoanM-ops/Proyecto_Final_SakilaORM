package com.sakila.data;

import com.sakila.models.Address;
import com.sakila.models.Staff;
import com.sakila.models.Store;
import java.sql.ResultSet;
import java.sql.SQLException;

public final class StoreData extends DataContext<Store> {

    /**
     * Constructor: describe la tabla <code>store</code>.
     */
    public StoreData() {
        super(Store.class, "store", new String[]{"store_id"}, true,
                new String[]{"manager_staff_id", "address_id"},
                new String[]{"CAST(store_id AS CHAR)"},
                "address_id", "last_update", "store_id");
    }

    @Override
    protected Store map(ResultSet rs) throws SQLException {
        Store e = new Store();
        e.setStoreId(rs.getInt("store_id"));
        remember(e);
        e.setManager(ref(Staff.class, nint(rs, "manager_staff_id")));
        e.setAddress(ref(Address.class, nint(rs, "address_id")));
        return e;
    }

    @Override
    protected Object[] values(Store e) {
        return new Object[]{fkId(e.getManager()), fkId(e.getAddress())};
    }

    @Override
    protected void assignKey(Store e, long key) {
        e.setStoreId((int) key);
    }
}
