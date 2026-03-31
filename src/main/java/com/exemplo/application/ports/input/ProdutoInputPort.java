package com.exemplo.application.ports.input;

import com.exemplo.domain.model.Produto;

/**
 * PORTA DE ENTRADA (Driving Port) — Arquitetura Hexagonal
 *
 * Esta interface define o CONTRATO de como o mundo externo
 * pode interagir com o caso de uso de Produto.
 *
 * É como uma "tomada" que o sistema oferece para quem quiser usar.
 * O Controller REST (adaptador de entrada) se conecta aqui.
 *
 * Comparação com estoque-camadas:
 *   ANTES (Camadas): O Controller chamava ProdutoService diretamente (classe concreta).
 *   AGORA (Hexagonal): O Controller conhece apenas esta Interface (Porta), nunca a implementação.
 */
public interface ProdutoInputPort {

    /**
     * Caso de uso: Salvar um novo produto no sistema.
     */
    Produto salvar(Produto produto);

    /**
     * Caso de uso: Buscar um produto pelo seu ID.
     */
    Produto buscarPorId(Long id);

    /**
     * Caso de uso: Registrar uma venda, reduzindo o estoque.
     */
    void registrarVenda(Long produtoId, int quantidade);

    /**
     * Caso de uso: Reabastecer o estoque de um produto.
     */
    void reabastecer(Long produtoId, int quantidade);
}
