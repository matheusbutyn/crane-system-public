package com.moove.crane.services.pdf;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import com.moove.crane.dto.SessaoPlanoDTO;
import com.moove.crane.entity.EngenheiroEntity;
import com.moove.crane.entity.ExecutorEntity;
import com.moove.crane.entity.GuindasteEntity;
import com.moove.crane.entity.RiggerEntity;
import com.moove.crane.entity.SolicitanteEntity;
import com.moove.crane.entity.TipoSoloEntity;
import com.moove.crane.model.TextosPadrao;

/**
 * Dados desacoplados de banco de dados e de toolkit JavaFX necessários para montar
 * o HTML e renderizar o relatório PDF de um Plano de Rigging.
 */
public record PlanoPdfContexto(
    SessaoPlanoDTO sessao,
    SolicitanteEntity solicitante,
    ExecutorEntity executora,
    RiggerEntity rigger,
    EngenheiroEntity engenheiro,
    GuindasteEntity guindaste,
    String nomeFabricanteGuindaste,
    Map<Integer, ItemCatalogoEquipamento> catalogoEquipamentos,
    List<TipoSoloEntity> tiposSolo,
    TextosPadrao textosPadrao,
    LocalDate dataGeracao,
    LocalTime horaGeracao,
    ImagensPdfBytes imagens
) {
    public record ItemCatalogoEquipamento(String tipoDescricao, String descricao) {}

    public record ImagensPdfBytes(
        byte[] bytesEmpresaExecutora,
        byte[] bytesGuindaste,
        byte[] bytesTabela,
        byte[] bytesAerea,
        byte[] bytesLateral,
        byte[] bytesFrontal,
        byte[] bytes3D,
        byte[] bytesAssinaturaRigger,
        byte[] bytesAssinaturaEngenheiro
    ) {
        public static ImagensPdfBytes vazias() {
            return new ImagensPdfBytes(null, null, null, null, null, null, null, null, null);
        }
    }

    public PlanoPdfContexto {
        if (catalogoEquipamentos == null) catalogoEquipamentos = Collections.emptyMap();
        if (tiposSolo == null) tiposSolo = Collections.emptyList();
        if (dataGeracao == null) dataGeracao = LocalDate.now();
        if (horaGeracao == null) horaGeracao = LocalTime.now();
        if (imagens == null) imagens = ImagensPdfBytes.vazias();
    }
}
