package org.example;

import java.sql.SQLException;

import static java.lang.IO.println;
import static java.lang.IO.readln;

public class Main {
    public static void main(String[] args) {
        String pokemon = readln("Inserisci il pokemon: ");
        Database db = Database.getInstance();
        String input = pokemon.toLowerCase().trim();
        if (input.isBlank()) {
            println("Inserisci un nome o un ID valido.");
            return;
        }
        Pokemon retrievedPokemon;
        try{
            retrievedPokemon = db.getPokemon(input);
            if(retrievedPokemon != null) {
                println("Found on the local database!");
                println(retrievedPokemon);
                return;
            }else{
                println("Missing in the local database. Trying retrieving from the web...");
            }
        }catch (SQLException e){
            println("Database not working for some reason: " + e.getMessage() + "\nTrying retrieving from the web... ");
        }
        API api = API.getInstance();
        try{
            Pokemon pokemonDownloaded = api.getPokemon(input);
            println(pokemonDownloaded);
            db.insertPokemon(pokemonDownloaded);
        }
        catch(Exception e)
        {
            System.err.println(e.getMessage());
        }
    }

}
