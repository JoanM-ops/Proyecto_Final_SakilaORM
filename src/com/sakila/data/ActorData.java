package com.sakila.data;

import com.sakila.models.Actor;
import java.sql.ResultSet;
import java.sql.SQLException;

public final class ActorData extends DataContext<Actor> {

    /**
     * Constructor: describe la tabla <code>actor</code>.
     */
    public ActorData() {
        super(Actor.class, "actor", new String[]{"actor_id"}, true,
                new String[]{"first_name", "last_name"},
                new String[]{"first_name", "last_name"},
                null, "last_update", "last_name, first_name");
    }

    @Override
    protected Actor map(ResultSet rs) throws SQLException {
        Actor e = new Actor();
        e.setActorId(rs.getInt("actor_id"));
        remember(e);
        e.setFirstName(rs.getString("first_name"));
        e.setLastName(rs.getString("last_name"));
        return e;
    }

    @Override
    protected Object[] values(Actor e) {
        return new Object[]{e.getFirstName(), e.getLastName()};
    }

    @Override
    protected void assignKey(Actor e, long key) {
        e.setActorId((int) key);
    }
}
