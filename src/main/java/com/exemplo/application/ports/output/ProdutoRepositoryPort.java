package com.exemplo.application.ports.output;

import com.exemplo.domain.model.Produto;
import java.util.List;
import java.util.Optional;

/**
 * PORTA DE SAÍDA (Driven Port) — Arquitetura Hexagonal
 *
 * Esta interface define o CONTRATO do que o sistema PRECISA
 * do mundo externo para funcionar (ex: persistência de dados).
 *
 * O domínio diz: "Eu preciso que alguém salve um Produto. 
 * Não me importa se é MySQL, MongoDB ou um arquivo Excel."
 *
 * Quem implementa essa interface é o ADAPTADOR DE SAÍDA
 * (ex: JpaProdutoAdapter na camada de infraestrutura).
 *
 * Comparação com estoque-camadas:
 *   ANTES (Camadas): ProdutoService dependia de ProdutoRepository (interface do Spring Data JPA).
 *                    O negócio estava acoplado à tecnologia JPA.
 *   AGORA (Hexagonal): ProdutoService depende desta porta (definida pelo DOMÍNIO).
 *                      O JPA é apenas um detalhe de implementação lá fora.
 */
public interface ProdutoRepositoryPort {

    /**
     * Persiste um produto. O "como" é responsabilidade do adaptador.
     */
    Produto salvar(Produto produto);

    /**
     * Busca um produto pelo ID. Retorna Optional para forçar tratamento de ausência.
     */
    Optional<Produto> buscarPorId(Long id);

    /**
     * Retorna todos os produtos cadastrados.
     */
    List<Produto> listarTodos();

    /**
     * Remove um produto pelo ID.
     */
    void deletar(Long id);
}
