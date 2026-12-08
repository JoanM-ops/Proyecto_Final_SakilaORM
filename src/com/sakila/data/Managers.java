package com.sakila.data;

import com.sakila.models.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

public final class Managers {

    /** Fábricas por clase de entidad. */
    private static final Map<Class<?>, Supplier<DataContext<?>>> FACTORY = new HashMap<>();
    /** Instancias creadas. */
    private static final Map<Class<?>, DataContext<?>> INSTANCES = new HashMap<>();

    static {
        FACTORY.put(Actor.class, ActorData::new);
        FACTORY.put(Address.class, AddressData::new);
        FACTORY.put(Category.class, CategoryData::new);
        FACTORY.put(City.class, CityData::new);
        FACTORY.put(Country.class, CountryData::new);
        FACTORY.put(Customer.class, CustomerData::new);
        FACTORY.put(Film.class, FilmData::new);
        FACTORY.put(FilmActor.class, FilmActorData::new);
        FACTORY.put(FilmCategory.class, FilmCategoryData::new);
        FACTORY.put(FilmText.class, FilmTextData::new);
        FACTORY.put(Inventory.class, InventoryData::new);
        FACTORY.put(Language.class, LanguageData::new);
        FACTORY.put(Payment.class, PaymentData::new);
        FACTORY.put(Rental.class, RentalData::new);
        FACTORY.put(Staff.class, StaffData::new);
        FACTORY.put(Store.class, StoreData::new);
    }

    /** Constructor privado: clase utilitaria. */
    private Managers() {
    }

    /**
     * Devuelve el gestor modelo de una entidad (lo crea la primera vez).
     *
     * @param <E> tipo de entidad
     * @param c   clase de la entidad
     * @return el modelo correspondiente
     */
    @SuppressWarnings("unchecked")
    public static synchronized <E extends Entity> DataContext<E> of(Class<E> c) {
        DataContext<?> m = INSTANCES.get(c);
        if (m == null) {
            Supplier<DataContext<?>> f = FACTORY.get(c);
            if (f == null) {
                throw new IllegalArgumentException("No hay modelo para " + c.getName());
            }
            m = f.get();
            INSTANCES.put(c, m);
        }
        return (DataContext<E>) m;
    }

    /**
     * Todos los modelos (uno por tabla) usando comodín genérico.
     *
     * @return lista de modelos ordenada por nombre de tabla
     */
    public static synchronized List<DataContext<?>> all() {
        List<DataContext<?>> out = new ArrayList<>();
        for (Class<?> c : FACTORY.keySet()) {
            out.add(of(c.asSubclass(Entity.class)));
        }
        out.sort((a, b) -> a.getTable().compareTo(b.getTable()));
        return out;
    }
}
