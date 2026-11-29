package org.example;

import java.sql.SQLException;

import static java.lang.IO.println;
import static java.lang.IO.readln;

public class Main {
    public void main(String[] args) {
        Database db = Database.getInstance();
        API api = API.getInstance();

        while (true) {
            String pokemon = readln("\nInsert a pokemon name or id (or 'exit' to terminate): ");

            if (pokemon == null) {
                break;
            }
            String input = pokemon.toLowerCase().trim();
            if (input.equals("exit")) {
                println("Exiting program...");
                break;
            }
            if (input.isBlank()) {
                println("Insert a name or a ID valid.");
                continue;
            }

            try {
                Pokemon retrievedPokemon = db.getPokemon(input);
                if (retrievedPokemon != null) {
                    println("Found on the local database!");
                    printPokemon(retrievedPokemon);
                    continue;
                } else {
                    println("Missing in the local database. Trying retrieving from the web...");
                }
            } catch (SQLException e) {
                println("Database not working for some reason: " + e.getMessage() + "\nTrying retrieving from the web... ");
            }

            try {
                Pokemon pokemonDownloaded = api.getPokemon(input);
                printPokemon(pokemonDownloaded);
                db.insertPokemon(pokemonDownloaded);
            } catch (Exception e) {
                System.err.println(e.getMessage());
            }
        }
    }

    private void printPokemon(Pokemon pk) {
        println("ID: " + pk.id());
        println("Name: " + pk.name());
        println("Type 1: " + pk.types().getFirst().type().name());
        if (pk.types().size() > 1) {
            println("Type 2: " + pk.types().get(1).type().name());
        }
    }
}
