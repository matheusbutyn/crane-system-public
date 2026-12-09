package com.cranesystem.crane.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import com.cranesystem.crane.config.CriacaoDeConexoes;
import com.cranesystem.crane.entity.ImagemPlanoEntity;
import com.cranesystem.crane.state.SQLstate;

public class ImagemPlanoDAO implements ICrudDAO<ImagemPlanoEntity,Integer>{
    @Override
    public Integer salvar(ImagemPlanoEntity imagemPlano) {
        String sql = "INSERT INTO Imagem_Plano (desc_adic, categoria, nome_imag, cod_plano) VALUES (?, ?, ?, ?)";

        try (Connection conn = CriacaoDeConexoes.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, imagemPlano.getDescAdic());
            stmt.setString(2, imagemPlano.getCategoria());
            stmt.setString(3, imagemPlano.getNomeImag());
            stmt.setObject(4, imagemPlano.getCodPlano(), java.sql.Types.INTEGER);

            int linhasAfetadas = stmt.executeUpdate();
            if (linhasAfetadas > 0) {
                try (ResultSet rs = stmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        return rs.getObject(1, Integer.class);
                    }
                }
            }


        } catch (SQLException e) {
            SQLstate.setException(e);
            System.err.println("Erro ao salvar: " + e.getMessage());
            return null;
        }
        return null;
    }

    @Override
    public ImagemPlanoEntity buscarPorId(Integer codImgPlano) {
        String sql = "SELECT * FROM Imagem_Plano WHERE cod_imagpl = ?";
        ImagemPlanoEntity imagemPlano = null;

        try (Connection conn = CriacaoDeConexoes.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setObject(1, codImgPlano, java.sql.Types.INTEGER);
            
            try (ResultSet rs = stmt.executeQuery()) { // ResultSet é a "tabela" virtual que o banco devolve
                if (rs.next()) {
                    imagemPlano = new ImagemPlanoEntity((Integer)rs.getObject("cod_imagpl"), rs.getString("desc_adic"), rs.getString("categoria"),
                    rs.getString("nome_imag"), (Integer)rs.getObject("cod_plano"));
                }
            }
        } catch (SQLException e) {
            SQLstate.setException(e);
            System.err.println("Erro ao listar: " + e.getMessage());
        }
        return imagemPlano;
    }

    @Override
    public List<ImagemPlanoEntity> listarTodos() {
        String sql = "SELECT * FROM Imagem_Plano";
        List<ImagemPlanoEntity> lista = new ArrayList<>();
        ImagemPlanoEntity imagemPlano = null;

        try (Connection conn = CriacaoDeConexoes.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            // fica em loop enquanto tiver linhas no banco
            while (rs.next()) {
                imagemPlano = new ImagemPlanoEntity((Integer)rs.getObject("cod_imagpl"), rs.getString("desc_adic"), rs.getString("categoria"),
                rs.getString("nome_imag"), (Integer)rs.getObject("cod_plano"));
                lista.add(imagemPlano);
            }
        } catch (SQLException e) {
            SQLstate.setException(e);
            System.err.println("Erro ao listar: " + e.getMessage());
        }
        return lista;
    }

    @Override
    public boolean atualizar(ImagemPlanoEntity imagemPlano) {
        String sql = "UPDATE Imagem_Plano SET desc_adic = ?, categoria = ?, nome_imag = ?, cod_plano = ? WHERE cod_imagpl = ?";

        try (Connection conn = CriacaoDeConexoes.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, imagemPlano.getDescAdic());
            stmt.setString(2, imagemPlano.getCategoria());
            stmt.setString(3, imagemPlano.getNomeImag());
            stmt.setObject(4, imagemPlano.getCodPlano(), java.sql.Types.INTEGER);
            stmt.setObject(5, imagemPlano.getCodImagPl(), java.sql.Types.INTEGER);

            int linhasAfetadas = stmt.executeUpdate();
            return linhasAfetadas > 0;

        } catch (SQLException e) {
            SQLstate.setException(e);
            System.err.println("Erro ao atualizar: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean deletar(Integer cod) {
        return deletarBase(cod, "Imagem_Plano", "cod_imagpl");
    }

    public List<ImagemPlanoEntity> listarPorPlano(Integer codPlano) {
        List<ImagemPlanoEntity> lista = new ArrayList<>();
        if (codPlano == null) {
            return lista;
        }
        String sql = "SELECT * FROM Imagem_Plano WHERE cod_plano = ?";
        try (Connection conn = CriacaoDeConexoes.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, codPlano);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    lista.add(new ImagemPlanoEntity(
                        (Integer) rs.getObject("cod_imagpl"),
                        rs.getString("desc_adic"),
                        rs.getString("categoria"),
                        rs.getString("nome_imag"),
                        (Integer) rs.getObject("cod_plano")
                    ));
                }
            }
        } catch (SQLException e) {
            SQLstate.setException(e);
            System.err.println("Erro ao listar por plano: " + e.getMessage());
        }
        return lista;
    }
}
