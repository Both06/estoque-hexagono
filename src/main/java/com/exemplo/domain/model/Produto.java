package com.exemplo.domain.model;

/**
 * DOMÍNIO PURO — Arquitetura Hexagonal
 *
 * Esta classe representa a entidade de negócio Produto.
 * Note que NÃO há nenhuma anotação de infraestrutura aqui:
 *   - Sem @Entity (JPA)
 *   - Sem @Table (JPA)
 *   - Sem @JsonProperty (Jackson)
 *
 * Isso é o princípio central da Arquitetura Hexagonal:
 * o domínio não conhece nenhuma tecnologia externa.
 *
 * Comparação com estoque-camadas:
 *   ANTES (Camadas): Produto.java tinha @Entity, @Table, @Id, @Column...
 *   AGORA (Hexagonal): Produto.java é um POJO puro com regras de negócio.
 */
public class Produto {

    private Long id;
    private String nome;
    private String descricao;
    private int quantidade;
    private double preco;

    public Produto(Long id, String nome, String descricao, int quantidade, double preco) {
        this.id = id;
        this.nome = nome;
        this.descricao = descricao;
        this.quantidade = quantidade;
        this.preco = preco;
    }

    // -------------------------------------------------------
    // REGRAS DE NEGÓCIO ficam aqui, no coração do hexágono
    // -------------------------------------------------------

    /**
     * Regra: Não pode vender produto sem estoque.
     */
    public boolean temEstoqueDisponivel(int quantidadeDesejada) {
        return this.quantidade >= quantidadeDesejada;
    }

    /**
     * Regra: Reduz o estoque após uma venda confirmada.
     */
    public void vender(int quantidadeVendida) {
        if (!temEstoqueDisponivel(quantidadeVendida)) {
            throw new IllegalStateException(
                "Estoque insuficiente para o produto: " + this.nome
            );
        }
        this.quantidade -= quantidadeVendida;
    }

    /**
     * Regra: Reabastece o estoque.
     */
    public void reabastecer(int quantidadeAdicionada) {
        if (quantidadeAdicionada <= 0) {
            throw new IllegalArgumentException("Quantidade para reabastecimento deve ser positiva.");
        }
        this.quantidade += quantidadeAdicionada;
    }

    // Getters e Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }

    public int getQuantidade() { return quantidade; }
    public void setQuantidade(int quantidade) { this.quantidade = quantidade; }

    public double getPreco() { return preco; }
    public void setPreco(double preco) { this.preco = preco; }
}
