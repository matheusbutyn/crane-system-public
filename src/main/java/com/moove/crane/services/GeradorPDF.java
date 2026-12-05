package com.moove.crane.services;

import java.io.File;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.moove.crane.dao.EngenheiroDAO;
import com.moove.crane.dao.EquipamentoDAO;
import com.moove.crane.dao.ExecutorDAO;
import com.moove.crane.dao.FabricanteDAO;
import com.moove.crane.dao.GuindasteDAO;
import com.moove.crane.dao.ImagemPlanoDAO;
import com.moove.crane.dao.RiggerDAO;
import com.moove.crane.dao.SolicitanteDAO;
import com.moove.crane.dao.TipoEquipamentoDAO;
import com.moove.crane.dao.TipoSoloDAO;
import com.moove.crane.dto.SessaoPlanoDTO;
import com.moove.crane.entity.EngenheiroEntity;
import com.moove.crane.entity.EquipamentoEntity;
import com.moove.crane.entity.ExecutorEntity;
import com.moove.crane.entity.FabricanteEntity;
import com.moove.crane.entity.GuindasteEntity;
import com.moove.crane.entity.ImagemPlanoEntity;
import com.moove.crane.entity.PlanoEquipamentoEntity;
import com.moove.crane.entity.PlanoRiggingEntity;
import com.moove.crane.entity.RiggerEntity;
import com.moove.crane.entity.SolicitanteEntity;
import com.moove.crane.entity.TipoEquipamentoEntity;
import com.moove.crane.entity.TipoSoloEntity;
import com.moove.crane.model.TextosPadrao;
import com.moove.crane.services.pdf.PdfGraficoHelper;
import com.moove.crane.services.pdf.PdfRenderizadorHtml;
import com.moove.crane.services.pdf.PlanoPdfContexto;
import com.moove.crane.services.pdf.PlanoPdfContexto.ImagensPdfBytes;
import com.moove.crane.services.pdf.PlanoPdfContexto.ItemCatalogoEquipamento;
import com.moove.crane.services.pdf.PlanoPdfMapper;
import com.moove.crane.utils.GerenciadorArquivosUtils;
import com.moove.crane.utils.LogUtils;

import javafx.scene.image.Image;

/**
 * Orquestrador de emissão do PDF do Plano de Rigging:
 * coleta entidades e imagens do banco/disco para um {@link PlanoPdfContexto},
 * delega o mapeamento HTML para {@link PlanoPdfMapper} e a renderização para {@link PdfRenderizadorHtml}.
 */
public class GeradorPDF {

    static {
        PdfRenderizadorHtml.desativarLogsOpenHtmlToPdf();
    }

    public static void gerarPDF(SessaoPlanoDTO sessao, File destinoPdf) throws Exception {
        if (sessao == null) {
            throw new IllegalArgumentException("A sessão do plano de rigging não pode ser nula.");
        }
        if (destinoPdf == null) {
            throw new IllegalArgumentException("O arquivo de destino do PDF não pode ser nulo.");
        }

        PlanoPdfContexto contexto = coletarContextoDoBancoEDisco(sessao);
        gerarPDF(contexto, destinoPdf);
    }

    public static void gerarPDF(PlanoPdfContexto contexto, File destinoPdf) throws Exception {
        if (contexto == null) {
            throw new IllegalArgumentException("O contexto do PDF não pode ser nulo.");
        }
        if (destinoPdf == null) {
            throw new IllegalArgumentException("O arquivo de destino do PDF não pode ser nulo.");
        }

        File arquivoFinalPdf = destinoPdf;
        if (!arquivoFinalPdf.getName().toLowerCase().endsWith(".pdf")) {
            arquivoFinalPdf = new File(arquivoFinalPdf.getParentFile(), arquivoFinalPdf.getName() + ".pdf");
        }

        String htmlFinal = PlanoPdfMapper.montarHtmlCompleto(contexto);
        PdfRenderizadorHtml.renderizarHtmlParaArquivo(htmlFinal, arquivoFinalPdf);
    }

    public static PlanoPdfContexto coletarContextoDoBancoEDisco(SessaoPlanoDTO sessao) {
        PlanoRiggingEntity plano = sessao.getPlano() != null ? sessao.getPlano() : new PlanoRiggingEntity();

        SolicitanteEntity solicitante = null;
        if (plano.getCodSolicit() != null) {
            try {
                solicitante = new SolicitanteDAO().buscarPorId(plano.getCodSolicit());
            } catch (Exception falhaPdf) {
                LogUtils.logger().warning("GeradorPDF: falha ao carregar solicitante: " + falhaPdf);
            }
        }

        ExecutorEntity executora = null;
        if (plano.getCodExec() != null) {
            try {
                executora = new ExecutorDAO().buscarPorId(plano.getCodExec());
            } catch (Exception falhaPdf) {
                LogUtils.logger().warning("GeradorPDF: falha ao carregar executora: " + falhaPdf);
            }
        }

        RiggerEntity rigger = null;
        if (sessao.getRiggerTerceiro() != null
                && sessao.getRiggerTerceiro().getNome() != null
                && !sessao.getRiggerTerceiro().getNome().trim().isEmpty()) {
            rigger = sessao.getRiggerTerceiro();
        } else if (plano.getCodRigger() != null) {
            try {
                rigger = new RiggerDAO().buscarPorId(plano.getCodRigger());
            } catch (Exception falhaPdf) {
                LogUtils.logger().warning("GeradorPDF: falha ao carregar rigger: " + falhaPdf);
            }
        }

        EngenheiroEntity engenheiro = null;
        if (plano.getCodEng() != null) {
            try {
                engenheiro = new EngenheiroDAO().buscarPorId(plano.getCodEng());
            } catch (Exception falhaPdf) {
                LogUtils.logger().warning("GeradorPDF: falha ao carregar engenheiro: " + falhaPdf);
            }
        }

        GuindasteEntity guindaste = null;
        String nomeFabricante = "";
        if (plano.getCodGuind() != null) {
            try {
                guindaste = new GuindasteDAO().buscarPorId(plano.getCodGuind());
                if (guindaste != null && guindaste.getCodFabric() != null) {
                    FabricanteEntity fab = new FabricanteDAO().buscarPorId(guindaste.getCodFabric());
                    if (fab != null && fab.getNome() != null) {
                        nomeFabricante = fab.getNome();
                    }
                }
            } catch (Exception falhaPdf) {
                LogUtils.logger().warning("GeradorPDF: falha ao carregar guindaste: " + falhaPdf);
            }
        }

        Map<Integer, ItemCatalogoEquipamento> catalogoEquipamentos = new HashMap<>();
        List<PlanoEquipamentoEntity> todosEquips = sessao.getEquipamentosPlano() != null
            ? sessao.getEquipamentosPlano()
            : Collections.emptyList();
        if (!todosEquips.isEmpty()) {
            EquipamentoDAO equipDao = new EquipamentoDAO();
            TipoEquipamentoDAO tipoEqDao = new TipoEquipamentoDAO();
            for (PlanoEquipamentoEntity eqPlano : todosEquips) {
                Integer codEq = eqPlano.getCodEquip();
                if (codEq != null && !catalogoEquipamentos.containsKey(codEq)) {
                    try {
                        EquipamentoEntity eq = equipDao.buscarPorId(codEq);
                        if (eq != null) {
                            String tipoDesc = "";
                            if (eq.getCodTipoEq() != null) {
                                TipoEquipamentoEntity te = tipoEqDao.buscarPorId(eq.getCodTipoEq());
                                if (te != null && te.getDescricao() != null) {
                                    tipoDesc = te.getDescricao();
                                }
                            }
                            catalogoEquipamentos.put(codEq, new ItemCatalogoEquipamento(tipoDesc, eq.getDescricao()));
                        }
                    } catch (Exception falhaPdf) {
                        LogUtils.logger().warning("GeradorPDF: falha ao carregar equipamento: " + falhaPdf);
                    }
                }
            }
        }

        List<TipoSoloEntity> listaSolos = new ArrayList<>();
        try {
            TipoSoloDAO soloDao = new TipoSoloDAO();
            List<TipoSoloEntity> ativos = soloDao.listarTodosOrdenadosPorResistenciaMinima();
            if (ativos != null) {
                listaSolos.addAll(ativos);
            }
            Integer codSoloPlano = plano.getCodTipoSolo();
            if (codSoloPlano != null && listaSolos.stream().noneMatch(s -> codSoloPlano.equals(s.getCodTipoSolo()))) {
                TipoSoloEntity soloInativo = soloDao.buscarPorId(codSoloPlano);
                if (soloInativo != null) {
                    listaSolos.add(soloInativo);
                }
            }
        } catch (Exception falhaPdf) {
            LogUtils.logger().warning("GeradorPDF: falha ao carregar tipos de solo: " + falhaPdf);
        }

        TextosPadrao textos = null;
        try {
            textos = new TextosPadraoServices().carregarTudo();
        } catch (Exception falhaPdf) {
            LogUtils.logger().warning("GeradorPDF: falha ao carregar textos padrão: " + falhaPdf);
        }

        Integer codPlano = plano.getCodPlano();
        String nomeImagExec = executora != null ? executora.getNomeImag() : null;
        String nomeImagGuind = guindaste != null ? guindaste.getNomeImag() : null;
        String nomeImagRigger = rigger != null ? rigger.getNomeImag() : null;
        String nomeImagEng = engenheiro != null ? engenheiro.getNomeImag() : null;

        ImagensPdfBytes imagens = new ImagensPdfBytes(
            PdfGraficoHelper.converterImagemParaPngBytes(carregarImagemEmpresaExecutora(nomeImagExec)),
            PdfGraficoHelper.converterImagemGuindasteParaPngBytes(carregarImagemGuindaste(nomeImagGuind)),
            PdfGraficoHelper.converterImagemParaPngBytes(carregarImagemTabelaSeNecessario(sessao.getImagemTabelaTemp(), codPlano)),
            PdfGraficoHelper.converterImagemParaPngBytes(carregarImagemDiscoSeNecessario(sessao.getImagemAereaTemp(), "AEREA", codPlano)),
            PdfGraficoHelper.converterImagemParaPngBytes(carregarImagemDiscoSeNecessario(sessao.getImagemLateralTemp(), "LATERAL", codPlano)),
            PdfGraficoHelper.converterImagemParaPngBytes(carregarImagemDiscoSeNecessario(sessao.getImagemFrontalTemp(), "FRONTAL", codPlano)),
            PdfGraficoHelper.converterImagemParaPngBytes(carregarImagemDiscoSeNecessario(sessao.getImagem3DTemp(), "3D", codPlano)),
            PdfGraficoHelper.converterImagemAssinaturaParaPngBytes(carregarImagemAssinatura(nomeImagRigger)),
            PdfGraficoHelper.converterImagemAssinaturaParaPngBytes(carregarImagemAssinatura(nomeImagEng))
        );

        return new PlanoPdfContexto(
            sessao,
            solicitante,
            executora,
            rigger,
            engenheiro,
            guindaste,
            nomeFabricante,
            catalogoEquipamentos,
            listaSolos,
            textos,
            LocalDate.now(),
            LocalTime.now(),
            imagens
        );
    }

    public static String gerarImagemMedidorLimiar(double limiarSeguranca) {
        return PdfGraficoHelper.gerarImagemMedidorLimiar(limiarSeguranca);
    }

    private static Image carregarImagemEmpresaExecutora(String nomeImagem) {
        if (nomeImagem == null || nomeImagem.isBlank()) {
            return null;
        }
        try {
            File arquivo = GerenciadorArquivosUtils.obterArquivoImagemExistente(GerenciadorArquivosUtils.CAMINHO_EMPRESAS, nomeImagem);
            if (arquivo != null && arquivo.exists()) {
                return new Image(arquivo.toURI().toString());
            }
            LogUtils.logger().warning("GeradorPDF: imagem de empresa executora não encontrada no disco: " + nomeImagem);
        } catch (Exception falhaPdf) {
            LogUtils.logger().warning("GeradorPDF: falha ao carregar dados/imagem: " + falhaPdf);
        }
        return null;
    }

    private static Image carregarImagemGuindaste(String nomeImagem) {
        if (nomeImagem == null || nomeImagem.isBlank()) {
            return null;
        }
        try {
            File arquivo = GerenciadorArquivosUtils.obterArquivoImagemExistente(GerenciadorArquivosUtils.CAMINHO_GUINDASTES, nomeImagem);
            if (arquivo != null && arquivo.exists()) {
                return new Image(arquivo.toURI().toString());
            }
            LogUtils.logger().warning("GeradorPDF: imagem de guindaste não encontrada no disco: " + nomeImagem);
        } catch (Exception falhaPdf) {
            LogUtils.logger().warning("GeradorPDF: falha ao carregar dados/imagem: " + falhaPdf);
        }
        return null;
    }

    private static Image carregarImagemAssinatura(String nomeImagem) {
        if (nomeImagem == null || nomeImagem.isBlank()) {
            return null;
        }
        try {
            File arquivo = GerenciadorArquivosUtils.obterArquivoImagemExistente(GerenciadorArquivosUtils.CAMINHO_ASSINATURAS, nomeImagem);
            if (arquivo != null && arquivo.exists()) {
                return new Image(arquivo.toURI().toString());
            }
            LogUtils.logger().warning("GeradorPDF: imagem de assinatura não encontrada no disco: " + nomeImagem);
        } catch (Exception falhaPdf) {
            LogUtils.logger().warning("GeradorPDF: falha ao carregar dados/imagem: " + falhaPdf);
        }
        return null;
    }

    private static Image carregarImagemDiscoSeNecessario(Image atual, String categoria, Integer codPlano) {
        if (atual != null || codPlano == null) return atual;
        try {
            ImagemPlanoDAO dao = new ImagemPlanoDAO();
            for (ImagemPlanoEntity imgPlano : dao.listarPorPlano(codPlano)) {
                if (categoria.equalsIgnoreCase(imgPlano.getCategoria())) {
                    File arquivo = new File(GerenciadorArquivosUtils.CAMINHO_PLANOS.toString(), imgPlano.getNomeImag());
                    if (arquivo.exists()) {
                        return new Image(arquivo.toURI().toString());
                    }
                }
            }
        } catch (Exception falhaPdf) {
            LogUtils.logger().warning("GeradorPDF: falha ao carregar dados/imagem: " + falhaPdf);
        }
        return null;
    }

    private static Image carregarImagemTabelaSeNecessario(Image atual, Integer codPlano) {
        if (atual != null || codPlano == null) return atual;
        try {
            ImagemPlanoDAO dao = new ImagemPlanoDAO();
            for (ImagemPlanoEntity imgPlano : dao.listarPorPlano(codPlano)) {
                if ("TABELA DE CARGA".equalsIgnoreCase(imgPlano.getCategoria())) {
                    File arquivo = new File(GerenciadorArquivosUtils.CAMINHO_PLANOS.toString(), imgPlano.getNomeImag());
                    if (arquivo.exists()) {
                        return new Image(arquivo.toURI().toString());
                    }
                }
            }
        } catch (Exception falhaPdf) {
            LogUtils.logger().warning("GeradorPDF: falha ao carregar dados/imagem: " + falhaPdf);
        }
        return null;
    }
}
