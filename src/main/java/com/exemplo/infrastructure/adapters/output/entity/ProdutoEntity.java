package com.exemplo.infrastructure.adapters.output.entity;

/**
 * ENTIDADE JPA — Exclusiva da Infraestrutura
 *
 * Esta classe representa a "visão do banco de dados" do Produto.
 * Ela existe SEPARADA da entidade de domínio (domain.model.Produto).
 *
 * PONTO CHAVE DA ARQUITETURA HEXAGONAL:
 * As anotações de infraestrutura (@Entity, @Table, @Id, @Column) ficam
 * confinadas aqui, na camada de infraestrutura. O domínio permanece limpo.
 *
 * Comparação com estoque-camadas:
 *   ANTES (Camadas): Havia UMA única classe Produto.java com @Entity + regras de negócio.
 *                    O domínio estava "poluído" com detalhes do banco.
 *
 *   AGORA (Hexagonal): Temos DUAS classes separadas:
 *                      → domain.model.Produto     = Regra de negócio pura
 *                      → output.entity.ProdutoEntity = Mapeamento do banco de dados
 *
 * O Adaptador de Saída (JpaProdutoAdapter) faz a conversão entre as duas.
 *
 * Com Spring Boot real, teria as anotações:
 * @Entity
 * @Table(name = "produtos")
 */
public class ProdutoEntity {

    // @Id
    // @GeneratedValue(strategy = GenerationType.IDENTITY)
    // @Column(name = "id")
    private Long id;

    // @Column(name = "nome", nullable = false)
    private String nome;

    // @Column(name = "descricao")
    private String descricao;

    // @Column(name = "quantidade", nullable = false)
    private int quantidade;

    // @Column(name = "preco", nullable = false)
    private double preco;

    // Construtor padrão exigido pelo JPA
    public ProdutoEntity() {}

    /**
     * Converte uma entidade de DOMÍNIO para uma entidade JPA.
     * Responsabilidade do Adaptador de Saída.
     */
    public static ProdutoEntity fromDomain(com.exemplo.domain.model.Produto produto) {
        ProdutoEntity entity = new ProdutoEntity();
        entity.id = produto.getId();
        entity.nome = produto.getNome();
        entity.descricao = produto.getDescricao();
        entity.quantidade = produto.getQuantidade();
        entity.preco = produto.getPreco();
        return entity;
    }

    /**
     * Converte uma entidade JPA para uma entidade de DOMÍNIO.
     * Responsabilidade do Adaptador de Saída.
     */
    public com.exemplo.domain.model.Produto toDomain() {
        return new com.exemplo.domain.model.Produto(
            this.id,
            this.nome,
            this.descricao,
            this.quantidade,
            this.preco
        );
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
