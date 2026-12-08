package com.sakila.controllers;

import com.sakila.models.Category;
import com.sakila.data.Managers;

public class CategoryController extends Controller<Category> {

    /** Crea el controlador enlazado al modelo de Category. */
    public CategoryController() {
        super(Managers.of(Category.class));
    }
}
