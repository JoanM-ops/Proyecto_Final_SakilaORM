package com.sakila.data;

import com.sakila.models.City;
import com.sakila.models.Country;
import java.sql.ResultSet;
import java.sql.SQLException;

public final class CityData extends DataContext<City> {

    /**
     * Constructor: describe la tabla <code>city</code>.
     */
    public CityData() {
        super(City.class, "city", new String[]{"city_id"}, true,
                new String[]{"city", "country_id"},
                new String[]{"city"},
                "country_id", "last_update", "country_id, city");
    }

    @Override
    protected City map(ResultSet rs) throws SQLException {
        City e = new City();
        e.setCityId(rs.getInt("city_id"));
        remember(e);
        e.setName(rs.getString("city"));
        e.setCountry(ref(Country.class, nint(rs, "country_id")));
        return e;
    }

    @Override
    protected Object[] values(City e) {
        return new Object[]{e.getName(), fkId(e.getCountry())};
    }

    @Override
    protected void assignKey(City e, long key) {
        e.setCityId((int) key);
    }
}
