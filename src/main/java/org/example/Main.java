package org.example;

import org.example.console.ConsoleMenu;
import org.example.db.JsonDatabase;

public class Main {

    private static final String DB_PATH = "data/dummy_db.json";

    public static void main(String[] args) {
        JsonDatabase db = new JsonDatabase(DB_PATH);
        new ConsoleMenu(db).run();
    }
}
