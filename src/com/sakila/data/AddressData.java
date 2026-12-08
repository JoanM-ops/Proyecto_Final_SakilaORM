package com.sakila.data;

import com.sakila.models.Address;
import com.sakila.models.City;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Map;

public final class AddressData extends DataContext<Address> {

    /**
     * Constructor: describe la tabla <code>address</code>.
     */
    public AddressData() {
        super(Address.class, "address", new String[]{"address_id"}, true,
                new String[]{"address", "address2", "district", "city_id", "postal_code", "phone"},
                new String[]{"address", "district", "phone", "postal_code"},
                "city_id", "last_update", "address");
    }

    @Override
    protected Address map(ResultSet rs) throws SQLException {
        Address e = new Address();
        e.setAddressId(rs.getInt("address_id"));
        remember(e);
        e.setAddress(rs.getString("address"));
        e.setAddress2(rs.getString("address2"));
        e.setDistrict(rs.getString("district"));
        e.setCity(ref(City.class, nint(rs, "city_id")));
        e.setPostalCode(rs.getString("postal_code"));
        e.setPhone(rs.getString("phone"));
        return e;
    }

    @Override
    protected Object[] values(Address e) {
        return new Object[]{e.getAddress(), e.getAddress2(), e.getDistrict(), fkId(e.getCity()), e.getPostalCode(), e.getPhone()};
    }

    @Override
    protected void assignKey(Address e, long key) {
        e.setAddressId((int) key);
    }

    @Override
    protected Map<String, String> extraInsertExpressions() {
        return Map.of("location", "ST_GeomFromText('POINT(0 0)')");
    }
}
