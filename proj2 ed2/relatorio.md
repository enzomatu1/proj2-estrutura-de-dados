# Relatório Técnico — Verificador de Similaridade de Textos com Hash e AVL

**Disciplina:** Estrutura de Dados II  
**Professor:** Joaquim Filho  
**Semestre:** 2025/2

**Integrantes:**
- Enzo Maranho Tucilho — RA: 10436106
- Marcus Ruiz Nishimura — RA: 10426044
- Carolyne Gomes Silva — RA: 10436604

---

## 1. Introdução

A comparação de textos é uma tarefa fundamental em diversas áreas da computação, com aplicações que vão desde a detecção de plágio acadêmico até a recomendação de conteúdo e a organização de grandes volumes de documentos. Identificar o grau de similaridade entre documentos permite, por exemplo, detectar cópias não autorizadas, agrupar notícias sobre o mesmo tema ou otimizar resultados em motores de busca.

Este projeto tem como objetivo desenvolver um sistema capaz de processar múltiplos documentos textuais, representá-los através de estruturas de dados eficientes e calcular a similaridade entre todos os pares possíveis. Para isso, foram implementadas manualmente uma **tabela hash** (para armazenar o vocabulário e frequência de cada documento) e uma **árvore AVL** (para manter os resultados de similaridade ordenados e permitir consultas eficientes).

O sistema foi desenvolvido em Java e opera via linha de comando, suportando três modos de execução: listagem de pares acima de um limiar, exibição dos K pares mais similares, e comparação direta entre dois documentos específicos.

---

## 2. Metodologia

### 2.1 Tabela Hash

A tabela hash foi implementada do zero, sem utilização de bibliotecas como `HashMap` do Java. A estrutura utiliza um array interno de tamanho 257 (número primo, escolhido para melhor distribuição) com tratamento de colisões por **encadeamento separado** (listas ligadas em cada bucket).

#### Funções de Dispersão

Foram implementadas duas funções de hash para fins de comparação:

**1. Hash Multiplicativo (tipoHash = 1):**

Utiliza o fator multiplicativo 31 (primo), acumulando o valor de cada caractere:

```
h = 0
para cada caractere c da chave:
    h = 31 * h + c
retorna |h| mod capacidade
```

Esta função é amplamente utilizada (inclusive na implementação de `String.hashCode()` do Java) por produzir boa distribuição com baixo custo computacional. O fator 31 é primo e permite otimização por shift (`31 * i == (i << 5) - i`).

**2. Hash Polinomial (tipoHash = 2):**

Utiliza base 53 com acumulação polinomial:

```
h = 0, p = 53, pot = 1
para cada caractere c da chave:
    h = (h + c * pot) mod capacidade
    pot = (pot * p) mod capacidade
retorna h
```

A base 53 foi escolhida por ser primo e maior que o número de letras do alfabeto, reduzindo colisões para strings compostas apenas por letras minúsculas. A operação módulo é aplicada a cada iteração para evitar overflow.

#### Tratamento de Colisões

O tratamento de colisões é feito por **encadeamento separado**: cada posição do array contém uma lista ligada de nós (`HashNode`). Quando duas chaves diferentes mapeiam para o mesmo índice, o novo nó é adicionado ao final da lista. A busca percorre a lista até encontrar a chave desejada ou atingir o final.

### 2.2 Árvore AVL

A árvore AVL foi implementada manualmente para armazenar os resultados de similaridade de forma ordenada. A chave de cada nó é o valor de similaridade (`double`), e cada nó contém uma **lista de objetos `Resultado`**, permitindo que múltiplos pares com a mesma similaridade sejam armazenados no mesmo nó.

#### Balanceamento e Rotações

A árvore mantém o fator de balanceamento (diferença entre alturas das subárvores esquerda e direita) entre -1 e 1. Quando uma inserção viola essa propriedade, rotações são executadas:

- **Rotação Simples à Direita (RSD):** Quando o fator > 1 e a inserção ocorreu na subárvore esquerda do filho esquerdo (caso LL).
- **Rotação Simples à Esquerda (RSE):** Quando o fator < -1 e a inserção ocorreu na subárvore direita do filho direito (caso RR).
- **Rotação Dupla Esquerda-Direita (RDE):** Quando o fator > 1 e a inserção ocorreu na subárvore direita do filho esquerdo (caso LR). Realiza rotação à esquerda no filho esquerdo, seguida de rotação à direita no nó desbalanceado.
- **Rotação Dupla Direita-Esquerda (RDD):** Quando o fator < -1 e a inserção ocorreu na subárvore esquerda do filho direito (caso RL). Realiza rotação à direita no filho direito, seguida de rotação à esquerda no nó desbalanceado.

#### Contagem de Rotações

O método de inserção foi modificado para incrementar contadores globais (`RSDcount`, `RSEcount`, `RDDcount`, `RDEcount`) a cada rotação executada, permitindo análise posterior da distribuição de rotações.

### 2.3 Métrica de Similaridade — Cosseno

A métrica escolhida foi a **Similaridade de Cosseno**, que mede o cosseno do ângulo entre dois vetores no espaço de termos:

```
similaridade(A, B) = (A · B) / (||A|| × ||B||)
```

Onde:
- `A · B` é o produto escalar dos vetores de frequência
- `||A||` e `||B||` são as normas euclidianas dos vetores

**Justificativa:** A similaridade de cosseno foi escolhida por ser invariante ao comprimento dos documentos — dois documentos sobre o mesmo tema terão alta similaridade mesmo que um seja significativamente mais longo que o outro. Isso a torna mais adequada que métricas como Jaccard para documentos de tamanhos variados. Além disso, o cosseno produz valores normalizados entre 0 e 1, facilitando a interpretação.

---

## 3. Descrição do Algoritmo

### Fluxo Geral do Sistema

1. **Leitura de argumentos:** O programa recebe via linha de comando o diretório dos documentos, o limiar de similaridade, o modo de operação e argumentos opcionais.

2. **Carregamento de documentos:** Todos os arquivos `.txt` do diretório são lidos e instanciados como objetos `Documento`.

3. **Pré-processamento (para cada documento):**
   - Leitura do conteúdo do arquivo
   - Conversão para minúsculas
   - Normalização Unicode (NFD) e remoção de diacríticos
   - Remoção de caracteres não-alfanuméricos
   - Tokenização por espaços
   - Remoção de stop words
   - Inserção de cada token na tabela hash com contagem de frequência

4. **Cálculo de similaridade:** Para cada par (i, j) com i < j, calcula-se a similaridade de cosseno entre os vetores de frequência.

5. **Inserção na AVL:** Cada resultado é inserido na árvore AVL usando a similaridade como chave.

6. **Exibição dos resultados:** Conforme o modo selecionado (lista, topK ou busca), os resultados são formatados, exibidos no terminal e gravados em `resultado.txt`.

### Pseudocódigo — Inserção na AVL

```
função inserir(nó, chave, resultado):
    se nó é nulo:
        retorna novo nó com chave e resultado
    
    se chave < nó.chave:
        nó.esquerda = inserir(nó.esquerda, chave, resultado)
    senão se chave > nó.chave:
        nó.direita = inserir(nó.direita, chave, resultado)
    senão:
        nó.adicionarResultado(resultado)  // mesma similaridade
        retorna nó
    
    atualizar altura do nó
    calcular fator de balanceamento
    
    se fator > 1 e chave < nó.esquerda.chave:   // Caso LL
        RSD++; retorna rotaçãoDireita(nó)
    se fator < -1 e chave > nó.direita.chave:   // Caso RR
        RSE++; retorna rotaçãoEsquerda(nó)
    se fator > 1 e chave > nó.esquerda.chave:   // Caso LR
        RDE++; nó.esq = rotaçãoEsquerda(nó.esq); retorna rotaçãoDireita(nó)
    se fator < -1 e chave < nó.direita.chave:   // Caso RL
        RDD++; nó.dir = rotaçãoDireita(nó.dir); retorna rotaçãoEsquerda(nó)
    
    retorna nó
```

---

## 4. Análise Experimental

### 4.1 Testes Realizados

O sistema foi testado com um conjunto de 6 documentos abordando temas variados (estruturas de dados, árvores AVL, tabelas hash, complexidade de algoritmos, futebol e culinária) para gerar diferentes graus de similaridade.

| Conjunto | Documentos | Pares | Tempo (ms) |
|----------|-----------|-------|------------|
| 6 docs   | 6         | 15    | 55         |

O tempo de execução é dominado pela leitura de arquivos e pelo pré-processamento textual. O cálculo de similaridade e a inserção na AVL são operações rápidas em comparação.

### 4.2 Comparação das Funções de Hash

Para o conjunto de 6 documentos, a distribuição de colisões foi analisada detalhadamente para cada documento, comparando as duas funções de hash implementadas:

#### Tabela de Colisões por Documento

| Documento | Palavras Únicas | Colisões (Multiplicativo) | Colisões (Polinomial) |
|-----------|----------------|--------------------------|----------------------|
| doc1.txt  | 46             | 9                        | 7                    |
| doc2.txt  | 49             | 15                       | 4                    |
| doc3.txt  | 52             | 14                       | 7                    |
| doc4.txt  | 44             | 15                       | 4                    |
| doc5.txt  | 45             | 10                       | 3                    |
| doc6.txt  | 52             | 5                        | 3                    |
| **Total** | **288**        | **68**                   | **28**               |

#### Distribuição de Buckets por Documento (Hash Multiplicativo)

| Documento | Buckets Vazios | Buckets com 1 | Buckets com 2 | Buckets com 3+ | Maior Bucket |
|-----------|---------------|---------------|---------------|----------------|--------------|
| doc1.txt  | 214           | 40            | 3             | 0              | 2            |
| doc2.txt  | 213           | 39            | 5             | 0              | 2            |
| doc3.txt  | 209           | 44            | 4             | 0              | 2            |
| doc4.txt  | 215           | 40            | 2             | 0              | 2            |
| doc5.txt  | 217           | 35            | 5             | 0              | 2            |
| doc6.txt  | 208           | 46            | 3             | 0              | 2            |

#### Distribuição de Buckets por Documento (Hash Polinomial)

| Documento | Buckets Vazios | Buckets com 1 | Buckets com 2 | Buckets com 3+ | Maior Bucket |
|-----------|---------------|---------------|---------------|----------------|--------------|
| doc1.txt  | 218           | 32            | 7             | 0              | 2            |
| doc2.txt  | 212           | 41            | 4             | 0              | 2            |
| doc3.txt  | 212           | 39            | 5             | 1              | 3            |
| doc4.txt  | 217           | 36            | 4             | 0              | 2            |
| doc5.txt  | 215           | 39            | 3             | 0              | 2            |
| doc6.txt  | 208           | 46            | 3             | 0              | 2            |

#### Discussão

Surpreendentemente, a função **hash polinomial** (base 53) apresentou desempenho superior neste conjunto de dados, com apenas 28 colisões totais contra 68 da multiplicativa. Isso se deve ao fato de que palavras em português frequentemente compartilham prefixos comuns (como "estrut-", "comput-", "algorit-"), e a função multiplicativa com fator 31 acumula os caracteres da esquerda para a direita, fazendo com que prefixos iguais gerem valores intermediários similares. A função polinomial, por utilizar potências crescentes da base 53, distribui melhor o peso entre todos os caracteres da palavra, reduzindo o efeito de prefixos compartilhados.

Ambas as funções mantiveram o tamanho máximo de bucket em 2 (com exceção de um caso isolado de 3 na polinomial para doc3.txt), indicando que nenhuma das duas gera clusters problemáticos para o vocabulário utilizado. A tabela de capacidade 257 (primo) é adequada para o volume de ~45-52 palavras únicas por documento, mantendo um fator de carga baixo (~0.18).

### 4.3 Rotações na AVL

Para a inserção de 15 pares (6 documentos):

| Tipo de Rotação | Quantidade |
|-----------------|-----------|
| Simples Direita (RSD) | 1 |
| Simples Esquerda (RSE) | 1 |
| Dupla Direita-Esquerda (RDD) | 0 |
| Dupla Esquerda-Direita (RDE) | 3 |
| **Total** | **5** |

A predominância de rotações duplas esquerda-direita (RDE = 3) indica que durante a inserção houve vários casos do tipo LR — ou seja, um nó ficou desbalanceado à esquerda, mas o novo valor foi inserido na subárvore direita do filho esquerdo. Isso ocorre porque os valores de similaridade não seguem uma ordem monotônica: valores próximos de zero são intercalados com valores intermediários, criando padrões de inserção em "zigue-zague" que exigem rotações duplas para reequilibrar. A presença equilibrada de uma rotação simples à direita e uma à esquerda confirma que não houve tendência forte de inserção em ordem crescente ou decrescente.

### 4.4 Comparação AVL vs Lista Ordenada

| Operação | AVL (O) | Lista Ordenada (O) |
|----------|---------|-------------------|
| Inserção | O(log n) | O(n) |
| Busca por valor | O(log n) | O(log n) com busca binária |
| Busca por faixa (≥ limiar) | O(log n + k) | O(log n + k) |
| Travessia ordenada | O(n) | O(n) |

Para 15 pares, a diferença prática é negligível. Porém, para conjuntos maiores (ex: 100 documentos = 4950 pares), a AVL oferece vantagem significativa na inserção, mantendo O(log n) contra O(n) da lista ordenada com inserção posicional.

---

## 5. Resultados e Discussão

### 5.1 Pares com Maior Similaridade

Para o conjunto de 6 documentos de teste:

| Par | Similaridade | Observação |
|-----|-------------|------------|
| doc1.txt ↔ doc2.txt | 0.1864 | Ambos sobre estruturas de dados (geral e árvores) |
| doc3.txt ↔ doc4.txt | 0.1732 | Tabelas hash e complexidade de algoritmos |
| doc2.txt ↔ doc4.txt | 0.1337 | Árvores AVL e complexidade (termos em comum: "estrutura", "busca") |
| doc2.txt ↔ doc6.txt | 0.1297 | Árvores e culinária (baixa, mas não zero por palavras genéricas) |
| doc1.txt ↔ doc4.txt | 0.1231 | Estruturas de dados e complexidade |

Os pares com similaridade zero são coerentes: doc5 (futebol) não compartilha vocabulário técnico com doc1 (estruturas de dados), doc3 (tabelas hash) ou doc4 (complexidade). Da mesma forma, doc4 (complexidade) e doc6 (culinária) não possuem termos em comum após a remoção de stop words.

### 5.2 Impacto de Substituir a AVL por uma Heap

Uma **heap** (min-heap ou max-heap) permitiria acesso eficiente ao elemento de maior ou menor similaridade em O(1), com inserção em O(log n). Porém, apresentaria desvantagens significativas:

- **Busca por faixa:** Na AVL, buscar todos os pares com similaridade ≥ limiar é O(log n + k). Em uma heap, seria O(n), pois a propriedade de heap não garante ordenação total.
- **Travessia ordenada:** A AVL permite travessia in-order em O(n) para listar todos os resultados ordenados. A heap exigiria extrações sucessivas em O(n log n).
- **Modo topK:** A heap seria vantajosa apenas para este modo específico (extrair os K maiores em O(K log n)), mas a AVL também resolve eficientemente com travessia reversa.

Portanto, a AVL é mais adequada ao problema por suportar eficientemente todos os modos de consulta exigidos.

### 5.3 Impacto do Pré-processamento na Qualidade dos Resultados

As etapas de pré-processamento são essenciais para evitar falsos positivos:

- **Conversão para minúsculas:** Evita que "Dados" e "dados" sejam tratados como palavras diferentes.
- **Remoção de acentos:** Garante que "ciência" e "ciencia" sejam reconhecidos como o mesmo termo.
- **Remoção de stop words:** Elimina palavras como "de", "em", "para" que aparecem em praticamente todos os textos em português. Sem essa etapa, qualquer par de documentos em português teria alta similaridade apenas pela presença dessas palavras comuns.
- **Remoção de pontuação:** Evita que "dados," e "dados" sejam tokens diferentes.

**Outros passos que poderiam ser tomados:**
- **Stemming/Lematização:** Reduzir palavras à sua raiz (ex: "computacionais" → "comput") aumentaria a detecção de similaridade semântica.
- **TF-IDF:** Ponderar termos pela sua raridade no corpus reduziria a influência de palavras frequentes mas pouco discriminativas.
- **Remoção de números:** Números isolados raramente contribuem para a similaridade temática.
- **N-gramas:** Considerar pares ou trios de palavras consecutivas capturaria relações semânticas mais ricas.

---

## 6. Conclusões

### 6.1 Considerações Finais

O projeto atingiu seus objetivos ao implementar com sucesso um sistema funcional de verificação de similaridade textual, integrando tabela hash e árvore AVL de forma coesa. O sistema processa corretamente múltiplos documentos, calcula similaridades coerentes e apresenta resultados ordenados nos três modos exigidos.

A escolha da similaridade de cosseno mostrou-se adequada, produzindo valores interpretáveis e coerentes com a relação temática entre os documentos. A tabela hash com encadeamento separado ofereceu boa performance para o vocabulário típico de documentos textuais, e a árvore AVL garantiu inserção e consulta eficientes.

### 6.2 Desafios Técnicos

Os principais desafios encontrados foram:

1. **Implementação da AVL:** A lógica de rotações duplas exige atenção especial à ordem das operações e à atualização correta das alturas. Confundir os casos LR e RL foi um erro recorrente durante o desenvolvimento.

2. **Normalização de texto:** Garantir que acentos, caracteres especiais e variações de encoding fossem tratados corretamente exigiu o uso de `Normalizer` do Java com remoção explícita de diacríticos.

3. **Função de hash:** Escolher um tamanho de tabela adequado e funções que distribuam bem as chaves para palavras em português (que tendem a ter prefixos comuns) foi um processo iterativo.

### 6.3 Bug Mais Desafiador

O bug mais desafiador encontrado durante a implementação foi na **contagem de frequência de palavras** na classe `Documento`. O sintoma era que documentos claramente similares (com muitas palavras em comum) apresentavam similaridade 0 ou valores inconsistentes.

**Investigação:** Ao imprimir o conteúdo da tabela hash de um documento, observou-se que palavras que apareciam múltiplas vezes tinham frequência 1 ou valores negativos. Rastreando o código, identificou-se que a linha de atualização de frequência continha um erro de sinal:

```java
// ERRADO: tabelaDePalavras.put(t, -atual + 1);
// CORRETO: tabelaDePalavras.put(t, atual + 1);
```

O sinal negativo fazia com que a frequência alternasse entre valores positivos e negativos a cada ocorrência, corrompendo o cálculo do produto escalar e das normas na similaridade de cosseno. A correção foi simplesmente remover o sinal negativo, garantindo incremento correto da frequência.

### 6.4 Melhorias Futuras

- Implementação de TF-IDF para ponderação mais sofisticada dos termos
- Suporte a stemming para português
- Interface gráfica para visualização da árvore AVL
- Exportação de resultados em formato CSV
- Suporte a múltiplos idiomas com listas de stop words configuráveis

---

## Referências

- CORMEN, T. H. et al. *Algoritmos: Teoria e Prática*. 3ª Ed., Campus/Elsevier, 2012.
- MANNING, C. D.; RAGHAVAN, P.; SCHÜTZE, H. *Introduction to Information Retrieval*. Cambridge University Press, 2008.
- GOODRICH, M. T.; TAMASSIA, R.; GOLDWASSER, M. H. *Data Structures and Algorithms in Java*. 6th Ed., Wiley, 2014.
