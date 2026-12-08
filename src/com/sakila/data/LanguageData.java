package com.sakila.data;

import com.sakila.models.Language;
import java.sql.ResultSet;
import java.sql.SQLException;

public final class LanguageData extends DataContext<Language> {

    /**
     * Constructor: describe la tabla <code>language</code>.
     */
    public LanguageData() {
        super(Language.class, "language", new String[]{"language_id"}, true,
                new String[]{"name"},
                new String[]{"name"},
                null, "last_update", "name");
    }

    @Override
    protected Language map(ResultSet rs) throws SQLException {
        Language e = new Language();
        e.setLanguageId(rs.getInt("language_id"));
        remember(e);
        e.setName(rs.getString("name"));
        return e;
    }

    @Override
    protected Object[] values(Language e) {
        return new Object[]{e.getName()};
    }

    @Override
    protected void assignKey(Language e, long key) {
        e.setLanguageId((int) key);
    }
}
