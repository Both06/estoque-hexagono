package com.exemplo.infrastructure.adapters.input;

import com.exemplo.application.ports.input.ProdutoInputPort;
import com.exemplo.domain.model.Produto;

/**
 * ADAPTADOR DE ENTRADA (Driving Adapter) — Arquitetura Hexagonal
 *
 * O Controller REST é o "plug" que se conecta à Porta de Entrada.
 * Ele converte uma requisição HTTP (JSON) em uma chamada ao caso de uso.
 *
 * Este adaptador:
 *   - CONHECE: A Porta de Entrada (ProdutoInputPort)
 *   - NÃO CONHECE: Como o caso de uso funciona por dentro
 *   - NÃO CONHECE: Como os dados são persistidos
 *
 * Comparação com estoque-camadas:
 *   ANTES (Camadas): ProdutoController dependia de ProdutoService (classe concreta).
 *                    Estava acoplado à implementação.
 *
 *   AGORA (Hexagonal): ProdutoController depende de ProdutoInputPort (interface/porta).
 *                      Podemos trocar a implementação do caso de uso sem mudar o Controller.
 *
 * NOTA: As anotações @RestController, @RequestMapping, @PostMapping do Spring
 * ficam AQUI, na camada de infraestrutura — e não poluem o domínio.
 *
 * Exemplo de como ficaria com Spring Boot real:
 *
 * @RestController
 * @RequestMapping("/api/produtos")
 */
public class ProdutoController {

    // Depende da PORTA (interface), nunca do Service diretamente!
    private final ProdutoInputPort produtoInputPort;

    public ProdutoController(ProdutoInputPort produtoInputPort) {
        this.produtoInputPort = produtoInputPort;
    }

    /**
     * POST /api/produtos
     * Adaptador converte a requisição HTTP → chama a porta de entrada.
     *
     * Com Spring Boot real seria:
     * @PostMapping
     * public ResponseEntity<Produto> criar(@RequestBody Produto produto) { ... }
     */
    public Produto criar(Produto produto) {
        return produtoInputPort.salvar(produto);
    }

    /**
     * GET /api/produtos/{id}
     * Adaptador converte o path variable → chama a porta de entrada.
     *
     * Com Spring Boot real seria:
     * @GetMapping("/{id}")
     * public ResponseEntity<Produto> buscar(@PathVariable Long id) { ... }
     */
    public Produto buscar(Long id) {
        return produtoInputPort.buscarPorId(id);
    }

    /**
     * POST /api/produtos/{id}/venda
     * Registra uma venda para o produto.
     *
     * Com Spring Boot real seria:
     * @PostMapping("/{id}/venda")
     * public ResponseEntity<Void> vender(@PathVariable Long id, @RequestParam int quantidade) { ... }
     */
    public void vender(Long id, int quantidade) {
        produtoInputPort.registrarVenda(id, quantidade);
    }

    /**
     * POST /api/produtos/{id}/reabastecimento
     * Reabastece o estoque de um produto.
     */
    public void reabastecer(Long id, int quantidade) {
        produtoInputPort.reabastecer(id, quantidade);
    }
}
