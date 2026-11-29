package org.example;

import java.sql.*;
import java.util.ArrayList;

import static java.lang.IO.println;

public class Database {
    private static Database instance;
    private Connection connection;

    private Database(){
        try {
            connection = DriverManager.getConnection("jdbc:sqlite:database.db");
            createTable();
        }catch (SQLException e){
            throw new RuntimeException(e);
        }
    }

    public static Database getInstance(){
        if (instance == null){
            instance = new Database();
        }
        return instance;
    }

    private void createTable() throws SQLException{
        String sql = "CREATE TABLE IF NOT EXISTS pokemon ( id INTEGER PRIMARY KEY, name TEXT UNIQUE NOT NULL, type1 TEXT NOT NULL, type2 TEXT);";
        try(Statement stmt = connection.createStatement()){
            stmt.execute(sql);
        }
    }

    public boolean testConnection() throws SQLException{
        return connection != null && connection.isValid(5);
    }

    public Pokemon getPokemon(String input) throws SQLException{
        if(!testConnection()){
            println("Error on connection to database.");
            return null;
        }
        input = input.toLowerCase().trim().replace(" ", "-");

        String sql = input.matches("\\d+")? "SELECT * FROM pokemon WHERE id = ?" : "SELECT * FROM pokemon WHERE LOWER(name) = ?";
        try(PreparedStatement stmt = connection.prepareStatement(sql)) {
            if (input.matches("\\d+")) {
                stmt.setInt(1, Integer.parseInt(input));
            } else {
                stmt.setString(1, input);
            }
            ResultSet result = stmt.executeQuery();
            if (result.next()) {
                Pokemon pk = new Pokemon(result.getInt("id"), result.getString("name"), new ArrayList<>());
                pk.types().add(new Type(new TypeInfo(result.getString("type1"))));
                String type2 = result.getString("type2");
                if (type2 != null && !type2.isBlank()) {
                    pk.types().add(new Type(new TypeInfo(type2)));
                }
                return pk;
            }
        }
        return null;
    }

    public boolean insertPokemon(Pokemon pk) throws SQLException{
        if(!testConnection()){
            println("Error on connection to database.");
            return false;
        }

        String query = "INSERT OR IGNORE INTO pokemon (id,name,type1,type2) VALUES (?,?,?,?)";
        try(PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setInt(1, pk.id());
            stmt.setString(2, pk.name());
            stmt.setString(3, pk.types().getFirst().type().name());
            if (pk.types().size() > 1) {
                stmt.setString(4, pk.types().get(1).type().name());
            } else {
                stmt.setString(4, null);
            }
            stmt.executeUpdate();
        }
        return true;
    }
}