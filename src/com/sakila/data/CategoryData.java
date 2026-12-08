package com.sakila.data;

import com.sakila.models.Category;
import java.sql.ResultSet;
import java.sql.SQLException;

public final class CategoryData extends DataContext<Category> {

    /**
     * Constructor: describe la tabla <code>category</code>.
     */
    public CategoryData() {
        super(Category.class, "category", new String[]{"category_id"}, true,
                new String[]{"name"},
                new String[]{"name"},
                null, "last_update", "name");
    }

    @Override
    protected Category map(ResultSet rs) throws SQLException {
        Category e = new Category();
        e.setCategoryId(rs.getInt("category_id"));
        remember(e);
        e.setName(rs.getString("name"));
        return e;
    }

    @Override
    protected Object[] values(Category e) {
        return new Object[]{e.getName()};
    }

    @Override
    protected void assignKey(Category e, long key) {
        e.setCategoryId((int) key);
    }
}
