package com.sakila.data;

import com.sakila.models.Country;
import java.sql.ResultSet;
import java.sql.SQLException;

public final class CountryData extends DataContext<Country> {

    /**
     * Constructor: describe la tabla <code>country</code>.
     */
    public CountryData() {
        super(Country.class, "country", new String[]{"country_id"}, true,
                new String[]{"country"},
                new String[]{"country"},
                null, "last_update", "country");
    }

    @Override
    protected Country map(ResultSet rs) throws SQLException {
        Country e = new Country();
        e.setCountryId(rs.getInt("country_id"));
        remember(e);
        e.setName(rs.getString("country"));
        return e;
    }

    @Override
    protected Object[] values(Country e) {
        return new Object[]{e.getName()};
    }

    @Override
    protected void assignKey(Country e, long key) {
        e.setCountryId((int) key);
    }
}
