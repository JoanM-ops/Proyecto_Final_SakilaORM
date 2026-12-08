package com.sakila.data;

import com.sakila.models.Address;
import com.sakila.data.ConexionDB;
import com.sakila.models.Customer;
import com.sakila.models.Store;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;

public final class CustomerData extends DataContext<Customer> {

    /**
     * Constructor: describe la tabla <code>customer</code>.
     */
    public CustomerData() {
        super(Customer.class, "customer", new String[]{"customer_id"}, true,
                new String[]{"store_id", "first_name", "last_name", "email", "address_id", "create_date"},
                new String[]{"first_name", "last_name", "email"},
                "store_id", "create_date", "last_name, first_name");
    }

    @Override
    protected Customer map(ResultSet rs) throws SQLException {
        Customer e = new Customer();
        e.setCustomerId(rs.getInt("customer_id"));
        remember(e);
        e.setStore(ref(Store.class, nint(rs, "store_id")));
        e.setFirstName(rs.getString("first_name"));
        e.setLastName(rs.getString("last_name"));
        e.setEmail(rs.getString("email"));
        e.setAddress(ref(Address.class, nint(rs, "address_id")));
        e.setCreateDate(ldt(rs, "create_date"));
        return e;
    }

    @Override
    protected Object[] values(Customer e) {
        return new Object[]{fkId(e.getStore()), e.getFirstName(), e.getLastName(), e.getEmail(), fkId(e.getAddress()), e.getCreateDate() == null ? LocalDateTime.now() : e.getCreateDate()};
    }

    @Override
    protected void assignKey(Customer e, long key) {
        e.setCustomerId((int) key);
    }

    @Override
    protected String deleteRule(Customer e) throws SQLException {
        try (PreparedStatement ps = ConexionDB.get().prepareStatement("SELECT COUNT(*) FROM rental WHERE customer_id = ? AND return_date IS NULL")) {
            ps.setObject(1, e.getId());
            try (var rs = ps.executeQuery()) {
                if (rs.next() && rs.getInt(1) > 0) {
                    return String.format("El cliente tiene %d renta(s) sin devolver.", rs.getInt(1));
                }
            }
        }
        return null;
    }
}
