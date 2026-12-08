package com.sakila.data;

import com.sakila.models.Customer;
import com.sakila.models.Inventory;
import com.sakila.models.Rental;
import com.sakila.models.Staff;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;

public final class RentalData extends DataContext<Rental> {

    /**
     * Constructor: describe la tabla <code>rental</code>.
     */
    public RentalData() {
        super(Rental.class, "rental", new String[]{"rental_id"}, true,
                new String[]{"rental_date", "inventory_id", "customer_id", "return_date", "staff_id"},
                new String[]{"CAST(rental_id AS CHAR)"},
                "customer_id", "rental_date", "rental_date, rental_id");
    }

    @Override
    protected Rental map(ResultSet rs) throws SQLException {
        Rental e = new Rental();
        e.setRentalId(rs.getInt("rental_id"));
        remember(e);
        e.setRentalDate(ldt(rs, "rental_date"));
        e.setInventory(ref(Inventory.class, nint(rs, "inventory_id")));
        e.setCustomer(ref(Customer.class, nint(rs, "customer_id")));
        e.setReturnDate(ldt(rs, "return_date"));
        e.setStaff(ref(Staff.class, nint(rs, "staff_id")));
        return e;
    }

    @Override
    protected Object[] values(Rental e) {
        return new Object[]{e.getRentalDate() == null ? LocalDateTime.now() : e.getRentalDate(), fkId(e.getInventory()), fkId(e.getCustomer()), e.getReturnDate(), fkId(e.getStaff())};
    }

    @Override
    protected void assignKey(Rental e, long key) {
        e.setRentalId((int) key);
    }
}
