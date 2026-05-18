/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.tortilleriadatos;

import com.mongodb.ConnectionString;
import com.mongodb.MongoClientSettings;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;
import java.util.concurrent.TimeUnit;

/**
 *
 * @author MoriTejo
 */
public class ConexionDB {
    private static ConexionDB instancia;
    private MongoClient mongoClient;
    private MongoDatabase database;

    private ConexionDB() {
        try {
            // Timeouts cortos: si la BD no responde, falla en segundos en
            // vez de bloquear ~30 s (evita que la UI se congele).
            MongoClientSettings settings = MongoClientSettings.builder()
                    .applyConnectionString(new ConnectionString("mongodb://localhost:27017"))
                    .applyToClusterSettings(b -> b.serverSelectionTimeout(3, TimeUnit.SECONDS))
                    .applyToSocketSettings(b -> b.connectTimeout(2, TimeUnit.SECONDS))
                    .build();
            this.mongoClient = MongoClients.create(settings);
            this.database = mongoClient.getDatabase("tortilleriaDB");
            System.out.println("Conexión a MongoDB exitosa (Singleton).");
        } catch (Exception e) {
            System.err.println("Error al conectar a MongoDB: " + e.getMessage());
        }
    }

    public static ConexionDB getInstance() {
        if (instancia == null) {
            instancia = new ConexionDB();
        }
        return instancia;
    }

    public MongoDatabase getDatabase() {
        return database;
    }
}
