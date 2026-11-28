package org.example;

import static java.lang.IO.println;
import static java.lang.IO.readln;

public class Main {
    public static void main(String[] args) {
        API api = API.getInstance();
        String pokemon = readln("Inserisci il pokemon: ");
        try{

            println(api.getpokemonByName(pokemon));
        }
        catch(Exception e)
        {
            System.err.println(e.getMessage());
        }
    }

}
