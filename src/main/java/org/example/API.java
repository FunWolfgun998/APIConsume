package org.example;

import com.google.gson.Gson;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;


public class API {
    private final String urlBase = "https://pokeapi.co/api/v2/";
    private final HttpClient client;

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

    public Pokemon getPokemon(String nameOrId) throws IOException, InterruptedException {
        String input = nameOrId.toLowerCase().trim().replace(" ", "-");

        HttpRequest request = HttpRequest.newBuilder().GET().uri(URI.create(urlBase + "pokemon/" + input)).build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        if(response.statusCode() != 200){
            String message = "Failed! Error: " + response.statusCode();
            if(response.statusCode() == 404){
                message = "Pokemon not found: "+nameOrId;
            }
            throw new RuntimeException(message);
        }
        Gson gson = new Gson();
        return gson.fromJson(response.body(), Pokemon.class);
    }
}