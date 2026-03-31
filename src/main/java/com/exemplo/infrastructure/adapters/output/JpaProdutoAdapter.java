package com.exemplo.infrastructure.adapters.output;

import com.exemplo.application.ports.output.ProdutoRepositoryPort;
import com.exemplo.domain.model.Produto;
import com.exemplo.infrastructure.adapters.output.entity.ProdutoEntity;

import java.util.*;

/**
 * ADAPTADOR DE SAÍDA (Driven Adapter) — Arquitetura Hexagonal
 *
 * Esta classe é o "plug" que conecta a Porta de Saída ao banco de dados real.
 * Ela implementa ProdutoRepositoryPort usando a tecnologia JPA/Spring Data.
 *
 * Responsabilidades deste adaptador:
 *   1. Converter Produto (domínio) → ProdutoEntity (JPA) antes de salvar
 *   2. Converter ProdutoEntity (JPA) → Produto (domínio) depois de buscar
 *   3. Chamar o repositório Spring Data (SpringDataProdutoRepository)
 *
 * PONTO CHAVE: O domínio (ProdutoService) nunca sabe que existe JPA.
 * Se amanhã quisermos usar MongoDB, criamos um MongoDBProdutoAdapter
 * que implementa a mesma ProdutoRepositoryPort. O Service não muda nada.
 *
 * Comparação com estoque-camadas:
 *   ANTES (Camadas): ProdutoService chamava ProdutoRepository (Spring Data JPA) diretamente.
 *                    A lógica de negócio estava acoplada à tecnologia de persistência.
 *
 *   AGORA (Hexagonal): ProdutoService chama ProdutoRepositoryPort (nossa interface).
 *                      Este adaptador satisfaz essa porta usando JPA.
 *                      A troca de tecnologia não afeta o negócio.
 *
 * Com Spring Boot real, teria:
 * @Component
 */
public class JpaProdutoAdapter implements ProdutoRepositoryPort {

    /**
     * Interface do Spring Data JPA — fica confinada aqui, no adaptador.
     * O domínio nunca vê isso.
     *
     * Com Spring Boot real, seria injetado assim:
     * private final SpringDataProdutoRepository jpaRepository;
     *
     * public JpaProdutoAdapter(SpringDataProdutoRepository jpaRepository) {
     *     this.jpaRepository = jpaRepository;
     * }
     *
     * SpringDataProdutoRepository estenderia JpaRepository<ProdutoEntity, Long>
     */

    // Simulação em memória para fins didáticos
    private final Map<Long, ProdutoEntity> bancoDeDados = new HashMap<>();
    private Long proximoId = 1L;

    @Override
    public Produto salvar(Produto produto) {
        // PASSO 1: Converte o objeto de domínio para a entidade do banco
        ProdutoEntity entity = ProdutoEntity.fromDomain(produto);

        // PASSO 2: Gera ID se for novo registro
        if (entity.getId() == null) {
            entity.setId(proximoId++);
        }

        // PASSO 3: Persiste (simulação — num projeto real seria jpaRepository.save(entity))
        bancoDeDados.put(entity.getId(), entity);

        // PASSO 4: Converte de volta para objeto de domínio e retorna
        return entity.toDomain();
    }

    @Override
    public Optional<Produto> buscarPorId(Long id) {
        // Simulação — num projeto real seria:
        // return jpaRepository.findById(id).map(ProdutoEntity::toDomain);

        return Optional.ofNullable(bancoDeDados.get(id))
                       .map(ProdutoEntity::toDomain);
    }

    @Override
    public List<Produto> listarTodos() {
        // Simulação — num projeto real seria:
        // return jpaRepository.findAll().stream().map(ProdutoEntity::toDomain).toList();

        List<Produto> produtos = new ArrayList<>();
        for (ProdutoEntity entity : bancoDeDados.values()) {
            produtos.add(entity.toDomain());
        }
        return produtos;
    }

    @Override
    public void deletar(Long id) {
        // Simulação — num projeto real seria: jpaRepository.deleteById(id);
        bancoDeDados.remove(id);
    }
}
