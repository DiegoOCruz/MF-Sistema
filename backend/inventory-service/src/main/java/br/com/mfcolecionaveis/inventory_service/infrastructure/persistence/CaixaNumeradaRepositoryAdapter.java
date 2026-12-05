package br.com.mfcolecionaveis.inventory_service.infrastructure.persistence;

import br.com.mfcolecionaveis.inventory_service.infrastructure.mapper.CaixaNumeradaMapper;
import br.com.mfcolecionaveis.inventory_service.infrastructure.persistence.entity.CaixaNumeradaEntity;
import br.com.mfcolecionaveis.inventory_service.infrastructure.persistence.entity.PosicaoEstoqueEntity;
import br.com.mfcolecionaveis.inventory_service.infrastructure.persistence.repository.CaixaNumeradaJpaRepository;
import br.com.mfcolecionaveis.inventory_service.infrastructure.persistence.repository.PosicaoEstoqueJpaRepository;
import br.com.mfcolecionaveis.inventory_service.model.CaixaNumerada;

import org.springframework.stereotype.Repository;

import br.com.mfcolecionaveis.inventory_service.repository.CaixaNumeradaRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Implementa o contrato do domínio usando a persistência JPA.
 */
@Repository
public class CaixaNumeradaRepositoryAdapter implements CaixaNumeradaRepository {
    private final CaixaNumeradaJpaRepository caixaJpaRepository;
    private final PosicaoEstoqueJpaRepository posicaoJpaRepository;
    private final CaixaNumeradaMapper caixaNumeradaMapper;

    /**
     * O Spring fornece os repositórios JPA e o mapper ao criar o adapter.
     */
    public CaixaNumeradaRepositoryAdapter(
            CaixaNumeradaJpaRepository caixaJpaRepository,
            PosicaoEstoqueJpaRepository posicaoJpaRepository,
            CaixaNumeradaMapper caixaNumeradaMapper) {
        this.caixaJpaRepository = caixaJpaRepository;
        this.posicaoJpaRepository = posicaoJpaRepository;
        this.caixaNumeradaMapper = caixaNumeradaMapper;
    }


    @Override
    @Transactional
    public List<CaixaNumerada> salvarTodas(List<CaixaNumerada> caixas) {
        Objects.requireNonNull(caixas, "Lista de caixas não pode ser nula");

        List<CaixaNumerada> caixasSalvas = new ArrayList<>();

        for (CaixaNumerada caixa : caixas) {
            CaixaNumeradaEntity caixaEntity =
                    caixaJpaRepository.save(caixaNumeradaMapper.toEntity(caixa));

            // A caixa é salva antes porque as posições dependem dela.
            List<PosicaoEstoqueEntity> posicoes =
                    caixaNumeradaMapper.posicoesToEntity(caixa, caixaEntity);
            List<PosicaoEstoqueEntity> posicoesSalvas =
                    posicaoJpaRepository.saveAll(posicoes);

            caixasSalvas.add(
                    caixaNumeradaMapper.toDomain(caixaEntity, posicoesSalvas));
        }

        return List.copyOf(caixasSalvas);
    }
    @Override
    public List<CaixaNumerada> listarTodas() {
        List<CaixaNumeradaEntity> caixas = caixaJpaRepository.findAll();

        // Agrupar evita consultar o banco separadamente para cada caixa.
        Map<Integer, List<PosicaoEstoqueEntity>> posicoesPorCaixa =
                posicaoJpaRepository.findAll().stream()
                        .collect(Collectors.groupingBy(
                                posicao -> posicao.getId().getCaixaNumero()
                        ));

        return caixas.stream()
                .map(caixa -> caixaNumeradaMapper.toDomain(
                        caixa,
                        posicoesPorCaixa.getOrDefault(caixa.getNumero(), List.of())
                ))
                .toList();
    }
}