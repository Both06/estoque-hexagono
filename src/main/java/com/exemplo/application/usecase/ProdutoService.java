package com.exemplo.application.usecase;

import com.exemplo.application.ports.input.ProdutoInputPort;
import com.exemplo.application.ports.output.ProdutoRepositoryPort;
import com.exemplo.domain.model.Produto;

/**
 * CASO DE USO (Use Case / Serviço de Aplicação) — Arquitetura Hexagonal
 *
 * Esta classe é o "Coração" do hexágono. Ela:
 *   1. Implementa a Porta de Entrada (ProdutoInputPort)
 *   2. Usa a Porta de Saída (ProdutoRepositoryPort) — sem saber quem implementa
 *   3. Contém a orquestração da lógica de negócio
 *
 * PONTO CHAVE: A dependência é injetada via INTERFACE (porta de saída),
 * não via implementação concreta (JPA). Isso é a Inversão de Dependência.
 *
 * Comparação com estoque-camadas:
 *   ANTES (Camadas): ProdutoService tinha @Service e dependia de ProdutoRepository
 *                    que era diretamente uma interface JPA (Spring Data).
 *                    Trocar o banco = mexer no Service.
 *
 *   AGORA (Hexagonal): ProdutoService depende de ProdutoRepositoryPort (nossa interface).
 *                      Trocar o banco = criar novo Adaptador. O Service não muda.
 */
public class ProdutoService implements ProdutoInputPort {

    // Depende da PORTA (interface), nunca do JPA diretamente!
    private final ProdutoRepositoryPort repositoryPort;

    // Injeção por construtor — sem @Autowired, sem Spring no domínio
    public ProdutoService(ProdutoRepositoryPort repositoryPort) {
        this.repositoryPort = repositoryPort;
    }

    @Override
    public Produto salvar(Produto produto) {
        // Aqui poderia haver validações de negócio antes de persistir
        return repositoryPort.salvar(produto);
    }

    @Override
    public Produto buscarPorId(Long id) {
        return repositoryPort.buscarPorId(id)
            .orElseThrow(() -> new RuntimeException("Produto não encontrado com id: " + id));
    }

    @Override
    public void registrarVenda(Long produtoId, int quantidade) {
        // 1. Busca o produto (regra de negócio: precisa existir)
        Produto produto = buscarPorId(produtoId);

        // 2. Delega a regra de negócio para o DOMÍNIO (classe Produto)
        //    A regra "não pode vender sem estoque" está no domínio, não aqui.
        produto.vender(quantidade);

        // 3. Persiste o estado atualizado via porta de saída
        repositoryPort.salvar(produto);
    }

    @Override
    public void reabastecer(Long produtoId, int quantidade) {
        Produto produto = buscarPorId(produtoId);
        produto.reabastecer(quantidade);
        repositoryPort.salvar(produto);
    }
}
