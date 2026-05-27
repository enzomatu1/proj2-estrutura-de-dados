# Verificador de Similaridade de Textos

Este projeto em Java compara documentos de texto para calcular a similaridade entre pares, utilizando tabelas hash para representar os documentos e uma árvore AVL para armazenar os resultados ordenados.

## Descrição
Nome: Enzo Maranho Tucilho           RA: 10436106
Nome: Marcus Ruiz Nishimura          RA: 10426044
Nome: Carolyne Gomes Silva           RA: 10436604

Turma: 04P

## Descrição

O programa carrega arquivos de texto de um diretório especificado, cria tabelas hash para os documentos e calcula a similaridade entre todos os pares usando a métrica do cosseno. Os resultados são armazenados numa árvore AVL para ordenação e consulta eficiente. Suporta modos de operação para buscar similaridade entre documentos, listar pares acima de um limiar ou mostrar os top K pares mais similares.

## Tecnologias

- Java 
- Estruturas de Dados: Tabela Hash com tratamento de colisões, Árvore AVL
- Algoritmo de Similaridade: Cosseno entre vetores de características de texto

## Como usar

Compile o código e execute com os argumentos:
java Main <diretório> <limiar> <modo> [opções]

Modo lista:  
java Main ./documentos 0.75 lista

Modo topK:  
java Main ./documentos 0.8 topK 5

Modo busca:  
java Main ./documentos 0.0 busca doc1.txt doc4.txt
