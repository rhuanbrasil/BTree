# Árvores B — Trabalho de Estruturas de Dados 2

**Unipê — Centro Universitário de João Pessoa**
**Disciplina:** Estruturas de Dados 2 · **Professor:** Edkallenn (Ed)

**Dupla:** Rhuan Brasil e Carlos Eduardo

🎥 **Vídeo:** https://youtu.be/98THDAM2kHI

---

## Sobre o tema

A **Árvore B** é uma árvore de busca **balanceada** e **multivias**: cada nó guarda várias chaves ordenadas e pode ter muitos filhos. Ela foi criada para dados que ficam em **disco**, onde cada acesso é milhares de vezes mais lento que a memória RAM. Como o disco lê um bloco inteiro por vez, a árvore B coloca muitas chaves em cada nó e assim fica muito baixa: com cerca de 1.000 chaves por nó, **3 níveis guardam mais de 1 bilhão de chaves**.

É por isso que bancos de dados (MySQL/InnoDB, PostgreSQL, SQLite) e sistemas de arquivos (NTFS, APFS, Btrfs) usam árvores B, ou a variante B+, nos seus índices.

### Regras (grau mínimo `t`, convenção do Cormen/CLRS)

1. Cada nó tem **no máximo `2t − 1`** chaves.
2. Todo nó, exceto a raiz, tem **pelo menos `t − 1`** chaves.
3. Um nó interno com `k` chaves tem **`k + 1` filhos**.
4. **Todas as folhas estão no mesmo nível.**

> Alguns livros usam a **ordem `m`** (número máximo de filhos). Nesta convenção, `m = 2t`.

### Inserção e divisão de nós (split)

- Toda chave nova é inserida numa **folha**, na posição ordenada.
- Ao descer pela árvore, todo nó **cheio** encontrado é **dividido antes** de entrarmos nele (split preventivo): a **chave do meio sobe** para o pai e o nó vira dois nós com `t − 1` chaves cada.
- Quando a **raiz** está cheia, ela é dividida e uma nova raiz é criada. É o único jeito de a altura aumentar: **a árvore B cresce pela raiz**, e por isso as folhas ficam sempre no mesmo nível.

Exemplo com `t = 2` (de 1 a 3 chaves por nó), inserindo `10, 20, 30, 40, 50, 60`:

```
Após 10, 20, 30:   [10|20|30]                  ← nó cheio

Após 40:               [20]                    ← 20 subiu: nova raiz
                     /      \
                  [10]     [30|40]

Após 60:             [20|40]                   ← 40 subiu
                   /    |    \
                [10]  [30]  [50|60]
```

### Complexidade

| Operação | Custo |
|---|---|
| Busca | O(log n) |
| Inserção | O(log n) |
| Altura | h ≤ log_t((n + 1) / 2) |

Cada nível percorrido corresponde a uma leitura de disco, então o número de acessos ao disco é O(log_t n), muito pequeno para `t` grande. Dentro de cada nó, a posição da chave é encontrada por **busca binária**.

---

## Estrutura do repositório

```
.
├── BTree.java   # Implementação comentada da Árvore B + demonstração (main)
└── README.md
```

Principais partes do [`BTree.java`](BTree.java):

| Método | O que faz |
|---|---|
| `contains(key)` / `search(...)` | Busca uma chave descendo a partir da raiz |
| `findIndex(...)` | Busca binária da posição da chave dentro de um nó |
| `insert(key)` | Insere a chave; se a raiz está cheia, divide e cria uma nova raiz |
| `splitChild(parent, i)` | Divide um filho cheio: a mediana sobe para o pai |
| `insertNonFull(node, key)` | Desce até a folha, dividindo nós cheios no caminho |
| `height()` / `print()` | Altura e impressão da árvore nível por nível |

---

## Como compilar e executar

**Pré-requisito:** JDK 11 ou superior ([Eclipse Temurin](https://adoptium.net/), por exemplo). Confira com:

```bash
java -version
```

Na pasta do projeto:

```bash
javac BTree.java
java BTree
```

### O que a execução mostra

1. **Demo 1 (`t = 2`):** insere `10, 20, 30, 40, 50, 60` e imprime a árvore após cada inserção, mostrando as divisões de nós. No final, busca `30` (encontrado) e `35` (não encontrado).
2. **Demo 2 (`t = 500`):** insere 1.000.000 de chaves e mostra que a altura da árvore continua muito pequena, enquanto uma árvore binária balanceada teria altura ~20.

---

## Referências

- CORMEN, T. H. et al. *Algoritmos: Teoria e Prática*. Capítulo 18 — Árvores B.
- BAYER, R.; McCREIGHT, E. *Organization and Maintenance of Large Ordered Indices*. Acta Informatica, 1972.
- Visualizador de Árvores B (USFCA): https://www.cs.usfca.edu/~galles/visualization/BTree.html
