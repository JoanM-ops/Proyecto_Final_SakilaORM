package com.sakila.controllers;

import com.sakila.models.Actor;
import com.sakila.models.Category;
import com.sakila.data.ConexionDB;
import com.sakila.models.Film;
import com.sakila.models.FilmActor;
import com.sakila.models.FilmCategory;
import com.sakila.data.SchemaInfo;
import com.sakila.data.DataContext;
import com.sakila.data.Managers;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class FilmController extends Controller<Film> {

    /** Crea el controlador enlazado al modelo de Film. */
    public FilmController() {
        super(Managers.of(Film.class));
    }

    /**
     * Actores de una película (a través de la tabla film_actor).
     *
     * @param film película
     * @return lista de actores
     */
    public List<Actor> actorsOf(Film film) {
        List<Actor> out = new ArrayList<>();
        for (FilmActor fa : Managers.of(FilmActor.class).getBy("film_id", film.getFilmId())) {
            if (fa.getActor() != null) {
                out.add(fa.getActor());
            }
        }
        return out;
    }

    /**
     * Categorías de una película (a través de la tabla film_category).
     *
     * @param film película
     * @return lista de categorías
     */
    public List<Category> categoriesOf(Film film) {
        List<Category> out = new ArrayList<>();
        for (FilmCategory fc : Managers.of(FilmCategory.class).getBy("film_id", film.getFilmId())) {
            if (fc.getCategory() != null) {
                out.add(fc.getCategory());
            }
        }
        return out;
    }

    /**
     * Agrega un actor al reparto. Si el par existía eliminado lógicamente, lo reactiva.
     *
     * @param film  película
     * @param actor actor
     * @return true si quedó asignado
     */
    public boolean addActor(Film film, Actor actor) {
        setMensaje("");
        DataContext<FilmActor> m = Managers.of(FilmActor.class);
        FilmActor existing = m.get(new Object[]{actor.getActorId(), film.getFilmId()}).stream().findFirst().orElse(null);
        if (existing != null) {
            if (existing.isActive()) {
                setMensaje("El actor ya está en el reparto de esta película.");
                return false;
            }
            existing.setActive(true);
            boolean ok = m.put(existing);
            setMensaje(m.getMessage());
            return ok;
        }
        boolean ok = m.post(new FilmActor(actor, film));
        setMensaje(m.getMessage());
        return ok;
    }

    /**
     * Quita un actor del reparto (borrado lógico).
     *
     * @param film  película
     * @param actor actor
     * @return true si se quitó
     */
    public boolean removeActor(Film film, Actor actor) {
        setMensaje("");
        DataContext<FilmActor> m = Managers.of(FilmActor.class);
        FilmActor fa = m.find(new Object[]{actor.getActorId(), film.getFilmId()});
        if (fa == null || !fa.isActive()) {
            setMensaje("El actor no está en el reparto de esta película.");
            return false;
        }
        boolean ok = m.delete(fa);
        setMensaje(m.getMessage());
        return ok;
    }

    /**
     * Asigna una categoría a una película. Si el par existía eliminado lógicamente, lo reactiva.
     *
     * @param film     película
     * @param category categoría
     * @return true si quedó asignada
     */
    public boolean addCategory(Film film, Category category) {
        setMensaje("");
        DataContext<FilmCategory> m = Managers.of(FilmCategory.class);
        FilmCategory existing = m.get(new Object[]{film.getFilmId(), category.getCategoryId()}).stream().findFirst().orElse(null);
        if (existing != null) {
            if (existing.isActive()) {
                setMensaje("La película ya tiene esa categoría.");
                return false;
            }
            existing.setActive(true);
            boolean ok = m.put(existing);
            setMensaje(m.getMessage());
            return ok;
        }
        boolean ok = m.post(new FilmCategory(film, category));
        setMensaje(m.getMessage());
        return ok;
    }

    /**
     * Quita una categoría de una película (borrado lógico).
     *
     * @param film     película
     * @param category categoría
     * @return true si se quitó
     */
    public boolean removeCategory(Film film, Category category) {
        setMensaje("");
        DataContext<FilmCategory> m = Managers.of(FilmCategory.class);
        FilmCategory fc = m.find(new Object[]{film.getFilmId(), category.getCategoryId()});
        if (fc == null || !fc.isActive()) {
            setMensaje("La película no tiene esa categoría.");
            return false;
        }
        boolean ok = m.delete(fc);
        setMensaje(m.getMessage());
        return ok;
    }

    /**
     * Busca películas por nombre de actor.
     *
     * @param actorText parte del nombre o apellido del actor
     * @return películas en las que participa (máximo 200)
     */
    public List<Film> searchByActor(String actorText) {
        String sql = "SELECT DISTINCT f.film_id, f.title FROM film f "
                + "JOIN film_actor fa ON fa.film_id = f.film_id" + SchemaInfo.activeCond("film_actor", "fa")
                + " JOIN actor a ON a.actor_id = fa.actor_id" + SchemaInfo.activeCond("actor", "a")
                + " WHERE CONCAT(a.first_name, ' ', a.last_name) LIKE ?" + SchemaInfo.activeCond("film", "f")
                + " ORDER BY f.title LIMIT 200";
        return filmsFromQuery(sql, "%" + actorText.trim() + "%");
    }

    /**
     * Busca películas por nombre de categoría.
     *
     * @param categoryText parte del nombre de la categoría
     * @return películas de esa categoría (máximo 200)
     */
    public List<Film> searchByCategory(String categoryText) {
        String sql = "SELECT DISTINCT f.film_id, f.title FROM film f "
                + "JOIN film_category fc ON fc.film_id = f.film_id" + SchemaInfo.activeCond("film_category", "fc")
                + " JOIN category c ON c.category_id = fc.category_id" + SchemaInfo.activeCond("category", "c")
                + " WHERE c.name LIKE ?" + SchemaInfo.activeCond("film", "f")
                + " ORDER BY f.title LIMIT 200";
        return filmsFromQuery(sql, "%" + categoryText.trim() + "%");
    }

    /**
     * Ficha completa de una película: datos, reparto, categorías y copias en inventario.
     *
     * @param film película
     * @return mapa ordenado con la ficha
     */
    public Map<String, Object> detail(Film film) {
        Map<String, Object> m = new LinkedHashMap<>(film.toMap());
        List<String> actors = new ArrayList<>();
        for (Actor a : actorsOf(film)) {
            actors.add(a.getLabel());
        }
        List<String> cats = new ArrayList<>();
        for (Category c : categoriesOf(film)) {
            cats.add(c.getLabel());
        }
        m.put("actores", actors);
        m.put("categorias", cats);
        m.put("copias_en_inventario", new InventoryController().countCopies(film.getFilmId(), null));
        return m;
    }

    /**
     * Ejecuta una consulta que devuelve film_id y arma la lista de películas.
     *
     * @param sql   consulta con un parámetro
     * @param param valor del parámetro
     * @return películas encontradas
     */
    private List<Film> filmsFromQuery(String sql, String param) {
        setMensaje("");
        List<Film> out = new ArrayList<>();
        try (PreparedStatement ps = ConexionDB.get().prepareStatement(sql)) {
            ps.setString(1, param);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Film f = model.find(rs.getInt(1));
                    if (f != null) {
                        out.add(f);
                    }
                }
            }
        } catch (SQLException ex) {
            setMensaje(ex.getMessage());
        }
        return out;
    }
}
