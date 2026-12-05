package br.com.mfcolecionaveis.inventory_service.infrastructure.mapper;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import br.com.mfcolecionaveis.inventory_service.infrastructure.persistence.entity.CaixaNumeradaEntity;
import br.com.mfcolecionaveis.inventory_service.infrastructure.persistence.entity.PosicaoEstoqueEntity;
import br.com.mfcolecionaveis.inventory_service.model.CaixaNumerada;
import org.springframework.stereotype.Component;


/**
 * Converte os dados de persistência para o agregado usado pelas regras de negócio.
 */
@Component
public class CaixaNumeradaMapper {

    public CaixaNumerada toDomain(
            CaixaNumeradaEntity caixaEntity,
            List<PosicaoEstoqueEntity> posicoesEntity) {

        // Posições sem produto ficam fora do mapa e serão reconstruídas como livres.
        Map<Integer, UUID> produtosPorPosicao = posicoesEntity.stream()
                .filter(posicao -> posicao.getProdutoId() != null)
                .collect(Collectors.toMap(
                        posicao -> posicao.getId()
                                .getNumeroPosicao()
                                .intValue(),
                        PosicaoEstoqueEntity::getProdutoId
                ));

        return CaixaNumerada.reconstituir(
                caixaEntity.getNumero(),
                produtosPorPosicao);
    }

    /**
     * Converte a caixa do domínio para a entidade que representa a tabela de caixas.
     */
    public CaixaNumeradaEntity toEntity(CaixaNumerada caixa) {
        return new CaixaNumeradaEntity(caixa.getNumero());
    }

    /**
     * Converte todas as posições da caixa, inclusive as livres.
     */
    public List<PosicaoEstoqueEntity> posicoesToEntity(
            CaixaNumerada caixa,
            CaixaNumeradaEntity caixaEntity) {

        return caixa.getPosicoes().stream()
                .map(posicao -> new PosicaoEstoqueEntity(
                        caixaEntity,
                        (short) posicao.getNumero(),
                        posicao.getProdutoId()))
                .toList();
    }

}