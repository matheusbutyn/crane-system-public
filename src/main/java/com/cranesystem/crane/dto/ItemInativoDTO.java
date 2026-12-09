package com.cranesystem.crane.dto;

public class ItemInativoDTO {
    public enum Categoria {
        TODOS("Todos", "/images/folder.png"),
        GUINDASTE("Guindaste", "/images/guindaste.png"),
        EQUIPAMENTO("Equipamento", "/images/equipamento.png"),
        EMPRESA("Empresa", "/images/empresa.png"),
        RESPONSAVEL("Responsável", "/images/responsavel.png"),
        SOLO("Solo", "/images/parametros.png");

        private final String rotulo;
        private final String iconePath;

        Categoria(String rotulo, String iconePath) {
            this.rotulo = rotulo;
            this.iconePath = iconePath;
        }

        public String getRotulo() {
            return rotulo;
        }

        public String getIconePath() {
            return iconePath;
        }
    }

    private final Categoria categoria;
    private final String tipoEspecifico;
    private final Integer id;
    private final String titulo;
    private final String subtitulo;
    private final String detalheExtra;
    private final Runnable reativarAcao;

    public ItemInativoDTO(Categoria categoria, String tipoEspecifico, Integer id, String titulo, String subtitulo, String detalheExtra, Runnable reativarAcao) {
        this.categoria = categoria;
        this.tipoEspecifico = tipoEspecifico;
        this.id = id;
        this.titulo = titulo != null ? titulo : "";
        this.subtitulo = subtitulo != null ? subtitulo : "";
        this.detalheExtra = detalheExtra != null ? detalheExtra : "";
        this.reativarAcao = reativarAcao;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public String getTipoEspecifico() {
        return tipoEspecifico;
    }

    public Integer getId() {
        return id;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getSubtitulo() {
        return subtitulo;
    }

    public String getDetalheExtra() {
        return detalheExtra;
    }

    public Runnable getReativarAcao() {
        return reativarAcao;
    }
}

