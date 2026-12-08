package com.sakila.views;

import com.sakila.controllers.Controller;
import com.sakila.models.Language;
import java.util.Scanner;

public final class LanguageView extends View<Language> {

    /**
     * Crea la vista.
     *
     * @param in  Scanner de la consola
     * @param ctl controlador de Language
     */
    public LanguageView(Scanner in, Controller<Language> ctl) {
        super(in, ctl);
    }

    @Override
    public String getName() {
        return "Idiomas";
    }

    @Override
    public Language capture(Language cur) {
        Language e = cur == null ? new Language() : cur;
        e.setName(Prompt.text(in, "Nombre", e.getName(), true, 20));
        return e;
    }
}
