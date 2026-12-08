package com.sakila.data;

import com.sakila.models.Customer;
import com.sakila.models.Payment;
import com.sakila.models.Rental;
import com.sakila.models.Staff;
import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;

public final class PaymentData extends DataContext<Payment> {

    /**
     * Constructor: describe la tabla <code>payment</code>.
     */
    public PaymentData() {
        super(Payment.class, "payment", new String[]{"payment_id"}, true,
                new String[]{"customer_id", "staff_id", "rental_id", "amount", "payment_date"},
                new String[]{"CAST(payment_id AS CHAR)"},
                "customer_id", "payment_date", "payment_date, payment_id");
    }

    @Override
    protected Payment map(ResultSet rs) throws SQLException {
        Payment e = new Payment();
        e.setPaymentId(rs.getInt("payment_id"));
        remember(e);
        e.setCustomer(ref(Customer.class, nint(rs, "customer_id")));
        e.setStaff(ref(Staff.class, nint(rs, "staff_id")));
        e.setRental(ref(Rental.class, nint(rs, "rental_id")));
        e.setAmount(dec(rs, "amount"));
        e.setPaymentDate(ldt(rs, "payment_date"));
        return e;
    }

    @Override
    protected Object[] values(Payment e) {
        return new Object[]{fkId(e.getCustomer()), fkId(e.getStaff()), fkId(e.getRental()), e.getAmount(), e.getPaymentDate() == null ? LocalDateTime.now() : e.getPaymentDate()};
    }

    @Override
    protected void assignKey(Payment e, long key) {
        e.setPaymentId((int) key);
    }
}
