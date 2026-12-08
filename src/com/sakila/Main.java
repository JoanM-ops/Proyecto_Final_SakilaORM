package com.sakila;

import com.sakila.controllers.MenuControl;
import com.sakila.data.ConexionDB;
import com.sakila.views.Prompt;

import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

/**
 * Punto de entrada de la aplicación SakilaORM (ORM/CRUD de la base de datos mysql.sakila).
 *
 * @author Joan Manuel Pérez Tejeda - 100228758
 */
public final class Main {

    /** Constructor privado: clase de arranque. */
    private Main() {
    }

    public static void main(String[] args) {
        System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));
        String err = MenuControl.checkConnection();
        if (err != null) {
            System.out.println("No se pudo conectar a la base de datos sakila:\n  " + err);
            System.out.println("Revise config.properties (db.url, db.user, db.password) y que el driver JDBC esté en lib/.");
            return;
        }
        System.out.println("Conectado a la base de datos sakila.");
        try (Scanner in = new Scanner(System.in, "UTF-8")) {
            new MenuControl(in).show();
        } catch (Prompt.EndOfInput ex) {
            System.out.println("\n(fin de la entrada)");
        } finally {
            ConexionDB.close();
        }
        System.out.println("Hasta luego.");
    }
}
