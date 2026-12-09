package com.cranesystem.crane.utils;

import javafx.scene.image.Image;

public class CacheImagensUtils {
    // serve para carregar as imagens uma só vez na memória
    public static final Image LIXEIRA = new Image(CacheImagensUtils.class.getResourceAsStream("/images/trash_can.png"));
    public static final Image LAPIS = new Image(CacheImagensUtils.class.getResourceAsStream("/images/pencil.png"));
    public static final Image FLECHA = new Image(CacheImagensUtils.class.getResourceAsStream("/images/ponta_flecha.png"));
    public static final Image PASTA = new Image(CacheImagensUtils.class.getResourceAsStream("/images/folder.png"));
    public static final Image PLUS_PRETO = new Image(CacheImagensUtils.class.getResourceAsStream("/images/plus_preto.png"));
    public static final Image PLUS_BRANCO = new Image(CacheImagensUtils.class.getResourceAsStream("/images/plus.png"));
    public static final Image CONTINUAR = new Image(CacheImagensUtils.class.getResourceAsStream("/images/continuar.png"));
    public static final Image LUA = new Image(CacheImagensUtils.class.getResourceAsStream("/images/moon.png"));
    public static final Image SOL = new Image(CacheImagensUtils.class.getResourceAsStream("/images/sun.png"));
    public static final Image COPIAR = new Image(CacheImagensUtils.class.getResourceAsStream("/images/copiar.png"));
    public static final Image DUPLICAR = new Image(CacheImagensUtils.class.getResourceAsStream("/images/duplicar.png"));
}
