package com.sakila.views;

import com.sakila.controllers.Controller;
import com.sakila.models.Category;
import java.util.Scanner;

public final class CategoryView extends View<Category> {

    /**
     * Crea la vista.
     *
     * @param in  Scanner de la consola
     * @param ctl controlador de Category
     */
    public CategoryView(Scanner in, Controller<Category> ctl) {
        super(in, ctl);
    }

    @Override
    public String getName() {
        return "Categorías";
    }

    @Override
    public Category capture(Category cur) {
        Category e = cur == null ? new Category() : cur;
        e.setName(Prompt.text(in, "Nombre", e.getName(), true, 25));
        return e;
    }
}
