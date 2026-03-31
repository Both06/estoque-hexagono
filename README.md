# estoque-hexagono

Reorganização arquitetural do projeto `estoque-camadas` para **Arquitetura Hexagonal (Ports and Adapters)**.

> **Foco:** Demonstração conceitual da separação entre domínio, casos de uso, portas e adaptadores.  
> O sistema não precisa rodar — o objetivo é mostrar clareza arquitetural.

---

## O Problema do estoque-camadas

Na arquitetura em camadas tradicional, as dependências seguem uma linha reta:

```
Web (Controller) → Business (Service) → Data Access (Repository JPA)
```

**Problemas:**
- O `Service` (regra de negócio) depende diretamente do `Repository` (tecnologia JPA)
- A entidade `Produto` fica poluída com `@Entity`, `@Table`, `@Column`
- Trocar o banco de dados impacta diretamente o código de negócio

---

## A Solução: Arquitetura Hexagonal

O negócio é o **centro do universo**. Ele define o que precisa (Portas), e a infraestrutura se adapta (Adaptadores).

```
                    [ REST Controller ]  ← Adaptador de Entrada
                           ↓
              ┌────────────────────────┐
              │   PORTA DE ENTRADA     │  (ProdutoInputPort)
              ├────────────────────────┤
              │                        │
              │   CASO DE USO          │  (ProdutoService)
              │   + DOMÍNIO            │  (Produto.java)
              │                        │
              ├────────────────────────┤
              │   PORTA DE SAÍDA       │  (ProdutoRepositoryPort)
              └────────────────────────┘
                           ↓
                  [ JpaProdutoAdapter ]  ← Adaptador de Saída
                           ↓
                      [ Banco MySQL ]
```

---

## Estrutura de Pacotes

```
src/main/java/com/exemplo/
│
├── domain/
│   └── model/
│       └── Produto.java                      ← Entidade pura (sem @Entity)
│
├── application/
│   ├── ports/
│   │   ├── input/
│   │   │   └── ProdutoInputPort.java         ← O que o sistema OFERECE
│   │   └── output/
│   │       └── ProdutoRepositoryPort.java    ← O que o sistema PRECISA
│   └── usecase/
│       └── ProdutoService.java               ← Orquestra a lógica
│
└── infrastructure/
    └── adapters/
        ├── input/
        │   └── ProdutoController.java        ← Adaptador REST (entrada)
        └── output/
            ├── JpaProdutoAdapter.java        ← Adaptador JPA (saída)
            └── entity/
                └── ProdutoEntity.java        ← Entidade do banco de dados
```

---

## Comparação: Camadas × Hexagonal

| Conceito | estoque-camadas | estoque-hexagono |
|---|---|---|
| **Dependência** | O negócio depende do banco | O banco depende do negócio (via interface) |
| **Entidade** | Tabela do banco (`@Entity`) | Objeto puro com regras de negócio |
| **Troca de Tecnologia** | Difícil — impacta o `Service` | Fácil — cria novo `Adapter` |
| **Testes** | Precisa de banco subido | Testes unitários simples no domínio |
| **Anotações de infra** | Misturadas com o negócio | Confinadas nos `Adapters` |

---

## Os 3 Pilares do Hexágono

### A. Interior (Domínio + Casos de Uso)
É o "Coração". Aqui vivem as regras de ouro da empresa.
- **`domain/model/Produto.java`** — Entidade pura com regras (ex: `vender()`, `reabastecer()`)
- **`application/usecase/ProdutoService.java`** — Orquestra os casos de uso

### B. Portas (Interfaces)
São as "tomadas" — definem o contrato sem revelar implementação.
- **`ProdutoInputPort`** — O que o sistema oferece ao mundo (entrada)
- **`ProdutoRepositoryPort`** — O que o sistema precisa do mundo (saída)

### C. Adaptadores (Exterior)
São os "plugs" que conectam o hexágono ao mundo real.
- **`ProdutoController`** — Converte HTTP → chamada para porta de entrada
- **`JpaProdutoAdapter`** — Implementa a porta de saída usando JPA
- **`ProdutoEntity`** — Visão do banco, separada da entidade de domínio

---

## Fluxo de uma Requisição

```
1. Cliente faz POST /api/produtos
2. ProdutoController (Adaptador de Entrada) recebe a requisição
3. Controller chama produtoInputPort.salvar(produto)
4. ProdutoService (Caso de Uso) executa a lógica de negócio
5. Service chama repositoryPort.salvar(produto) — via interface
6. JpaProdutoAdapter (Adaptador de Saída) converte Produto → ProdutoEntity
7. JPA salva no banco de dados
8. Adaptador converte ProdutoEntity → Produto e retorna
9. Resposta volta ao cliente
```

---

## Por que "Ports and Adapters"?

- **Portas** = O *quê* deve ser feito (Interfaces — intenção)  
- **Adaptadores** = O *como* tecnicamente é feito (Implementações — detalhe)

---

## Resposta para possíveis perguntas

**"O que acontece se trocar MySQL por MongoDB?"**  
Crio um `MongoDBProdutoAdapter` que implementa `ProdutoRepositoryPort`. O `ProdutoService` e toda a lógica de negócio permanecem **intocados**.

**"Qual a principal vantagem de isolar o Domínio?"**  
Testabilidade e manutenção. O domínio fica livre de "ruído" tecnológico (JPA, JSON, Spring), focando exclusivamente nas regras de negócio.
