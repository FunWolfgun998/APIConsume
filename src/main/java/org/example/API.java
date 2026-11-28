package org.example;

import com.google.gson.Gson;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;

public class API {
    private final String urlBase = "https://pokeapi.co/api/v2/";
    private HttpClient client;

    private static API instance = null;

    private API(){
        client = HttpClient.newHttpClient();
    }

    public static API getInstance() {
        if(instance == null){
            instance = new API();
        }
        return instance;
    }

    public Pokemon getpokemonByName(String name) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder().GET().uri(URI.create(urlBase + "pokemon/" + name)).build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        if(response.statusCode() != 200){
            throw new RuntimeException("Failed : " + response.statusCode());
        }
        Gson gson = new Gson();
        Pokemon requestedPokemon = gson.fromJson(response.body(), Pokemon.class);
        return requestedPokemon;
    }
}