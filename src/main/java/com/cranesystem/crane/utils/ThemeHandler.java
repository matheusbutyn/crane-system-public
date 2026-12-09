package com.cranesystem.crane.utils;

import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.cranesystem.crane.state.ContextoApp;

public class ThemeHandler {
    public final static String arquivoConfigPath = GerenciadorArquivosUtils.CAMINHO_BASE.resolve("configs").resolve("config.json").toString();

    private static void diretorioExiste(Path filePath) {
        Path parentDir = filePath.getParent();
        if (parentDir != null && !Files.exists(parentDir)) {
            try {
                Files.createDirectories(parentDir);
            } catch (IOException e) {
                e.printStackTrace();
                ExceptionHandler.setException(e);
            }
        }
    }

    private static void criarConfigJson(String filePath, JsonObject jsonObject){
        if(jsonObject == null){
            jsonObject = new JsonObject();
        }
        Path path = Paths.get(filePath);
        diretorioExiste(path);
        jsonObject.addProperty("inDarkMode", ContextoApp.darkTheme);
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        try (FileWriter writer = new FileWriter(filePath)) {
            gson.toJson(jsonObject, writer);
        } catch (IOException e) {
            e.printStackTrace();
            ExceptionHandler.setException(e);
        }
    }

    public static void lerConfigJson(String filePath) {
        Path path = Paths.get(filePath);
        diretorioExiste(path);
        if (!Files.exists(path)) {            
            criarConfigJson(filePath,null);
        } 
        else{
            try (FileReader reader = new FileReader(filePath)) {
                JsonObject jsonObject = JsonParser.parseReader(reader).getAsJsonObject();
                if (jsonObject != null && jsonObject.has("inDarkMode") && !jsonObject.get("inDarkMode").isJsonNull()) {
                    boolean inDarkMode = jsonObject.get("inDarkMode").getAsBoolean();
                    ContextoApp.darkTheme = inDarkMode;
                }
            } catch (IOException e) {
                e.printStackTrace();
                ExceptionHandler.setException(e);
            }
        }
    }

    private static JsonObject lerJson(String filePath) {
        Path path = Paths.get(filePath);
        diretorioExiste(path);
        if (!Files.exists(path)) {            
            return null;
        } 
        try (FileReader reader = new FileReader(filePath)) {
            return JsonParser.parseReader(reader).getAsJsonObject();
        } catch (IOException e) {
            e.printStackTrace();
            ExceptionHandler.setException(e);
            return null;
        }
    }

    public static void editarConfigJson(String filePath) {
        Path path = Paths.get(filePath);
        diretorioExiste(path);
        if (!Files.exists(path)) {            
            criarConfigJson(filePath,null);
        } else {
            JsonObject jsonObject = lerJson(filePath);
            if (jsonObject != null) {
                jsonObject.addProperty("inDarkMode", ContextoApp.darkTheme);
                criarConfigJson(filePath, jsonObject);
            }
        }
    }

}
