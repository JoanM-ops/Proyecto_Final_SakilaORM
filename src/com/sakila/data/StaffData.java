package com.sakila.data;

import com.sakila.models.Address;
import com.sakila.models.Staff;
import com.sakila.models.Store;
import java.sql.ResultSet;
import java.sql.SQLException;

public final class StaffData extends DataContext<Staff> {

    /**
     * Constructor: describe la tabla <code>staff</code>.
     */
    public StaffData() {
        super(Staff.class, "staff", new String[]{"staff_id"}, true,
                new String[]{"first_name", "last_name", "address_id", "email", "store_id", "username", "password"},
                new String[]{"first_name", "last_name", "username", "email"},
                "store_id", "last_update", "last_name, first_name");
    }

    @Override
    protected Staff map(ResultSet rs) throws SQLException {
        Staff e = new Staff();
        e.setStaffId(rs.getInt("staff_id"));
        remember(e);
        e.setFirstName(rs.getString("first_name"));
        e.setLastName(rs.getString("last_name"));
        e.setAddress(ref(Address.class, nint(rs, "address_id")));
        e.setEmail(rs.getString("email"));
        e.setStore(ref(Store.class, nint(rs, "store_id")));
        e.setUsername(rs.getString("username"));
        e.setPassword(rs.getString("password"));
        return e;
    }

    @Override
    protected Object[] values(Staff e) {
        return new Object[]{e.getFirstName(), e.getLastName(), fkId(e.getAddress()), e.getEmail(), fkId(e.getStore()), e.getUsername(), e.getPassword()};
    }

    @Override
    protected void assignKey(Staff e, long key) {
        e.setStaffId((int) key);
    }
}
