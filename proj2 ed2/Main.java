/*
Nome: Enzo Maranho Tucilho           RA: 10436106
Nome: Marcus Ruiz Nishimura          RA: 10426044
Nome: Carolyne Gomes Silva           RA: 10436604
 */

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class Main {

    public static void main(String[] args) {

        if (args.length < 3) {
            System.out.println("Uso correto:");
            System.out.println("java Main <diretorio> <limiar> <modo> [opcoes]");
            System.out.println("Exemplos:");
            System.out.println("java Main ./docs 0.75 lista");
            System.out.println("java Main ./docs 0.80 topK 5");
            System.out.println("java Main ./docs 0.00 busca doc1.txt doc2.txt");
            return;
        }
        String diretorio = args[0];
        double limiar = Double.parseDouble(args[1]);
        String modo = args[2];
        long startTime = System.currentTimeMillis();


        List<Documento> documentos = carregarDocumentos(diretorio);

        if (documentos.isEmpty()) {
            System.out.println("Nenhum documento encontrado no diretório.");
            return;
        }

        AVLTree arvore = new AVLTree();
        int totalComparacoes = 0;

        if (modo.equalsIgnoreCase("busca")) {

            if (args.length < 5) {
                System.out.println("Uso: java Main <dir> 0.0 busca doc1.txt doc2.txt");
                return;
            }

            String d1 = args[3];
            String d2 = args[4];

            Documento doc1 = null, doc2 = null;

            for (Documento d : documentos) {
                String nomeBase = new File(d.getNome()).getName();
                if (nomeBase.equals(d1)) doc1 = d;
                if (nomeBase.equals(d2)) doc2 = d;
            }

            if (doc1 == null || doc2 == null) {
                System.out.println("Arquivos especificados não encontrados.");
                return;
            }

            double sim = ComparadorDeDocumentos.calcularSimilaridade(doc1, doc2);

            String saida =
                    "=== VERIFICADOR DE SIMILARIDADE DE TEXTOS ===\n" +
                    "Comparando: " + d1 + " <-> " + d2 + "\n" +
                    "Similaridade calculada: " + String.format("%.4f", sim) + "\n" +
                    "Métrica utilizada: Cosseno";

            System.out.println(saida);
            salvarEmArquivo(saida);
            return;
        }
        for (int i = 0; i < documentos.size(); i++) {
            for (int j = i + 1; j < documentos.size(); j++) {

                Documento A = documentos.get(i);
                Documento B = documentos.get(j);

                double sim = ComparadorDeDocumentos.calcularSimilaridade(A, B);

                Resultado r = new Resultado(A.getNome(), B.getNome(), sim);
                arvore.insert(sim, r);

                totalComparacoes++;
            }
        }

        StringBuilder sb = new StringBuilder();

        sb.append("=== VERIFICADOR DE SIMILARIDADE DE TEXTOS ===\n");
        sb.append("Total de documentos processados: ").append(documentos.size()).append("\n");
        sb.append("Total de pares comparados: ").append(totalComparacoes).append("\n");
        sb.append("Função hash utilizada: hashMultiplicativo\n");
        sb.append("Métrica de similaridade: Cosseno\n\n");

        if (modo.equalsIgnoreCase("lista")) {

            sb.append("Pares com similaridade >= ").append(limiar).append(":\n");
            sb.append("---------------------------------\n");

            int count = contarAcimaRec(arvore.raiz, limiar);
            if (count == 0) {
                sb.append("Nenhum par com similaridade >= limiar.\n");
            } else {
                listarAcimaDoLimiar(arvore, limiar, sb);
            }

            // Seção com menor similaridade
            AVLNode min = getMinNode(arvore.raiz);
            sb.append("\n");
            sb.append("Pares com menor similaridade:\n");
            sb.append("---------------------------------\n");
            if (min == null) {
                sb.append("Nenhum par disponível.\n");
            } else {
                for (Resultado r : min.resultados) {
                    sb.append(formatResultado(r)).append("\n");
                }
            }

        }

        else if (modo.equalsIgnoreCase("topK")) {

            if (args.length < 4) {
                System.out.println("Uso: java Main <dir> <limiar> topK <K>");
                return;
            }

            int K = Integer.parseInt(args[3]);
            List<Resultado> top = coletarTodos(arvore);

            top.sort((a, b) -> Double.compare(b.similaridade, a.similaridade));

            sb.append("TOP ").append(K).append(" resultados:\n");
            sb.append("--------------------------------------\n");

            int printed = 0;
            for (int i = 0; i < Math.min(K, top.size()); i++) {
                Resultado r = top.get(i);
                if (r.similaridade >= limiar) {
                    sb.append(formatResultado(r)).append("\n");
                    printed++;
                }
            }
            if (printed == 0) {
                sb.append("Nenhum resultado acima do limiar.\n");
            }
        }

        // Mostrar rotação (exigência do relatório)
        sb.append("\n=== ROTAÇÕES DA AVL ===\n");
        sb.append("Simples Direita: ").append(arvore.RSDcount).append("\n");
        sb.append("Simples Esquerda: ").append(arvore.RSEcount).append("\n");
        sb.append("Dupla Direita: ").append(arvore.RDDcount).append("\n");
        sb.append("Dupla Esquerda: ").append(arvore.RDEcount).append("\n");

        long endTime = System.currentTimeMillis();
        long totalTime = endTime - startTime;
        sb.append("\nTempo de execução: ").append(totalTime).append(" ms\n");

        // Print e arquivo
        System.out.println(sb);
        salvarEmArquivo(sb.toString());


        /* ANALISE DAS TABELAS HASH DOS DOCUMENTOS
        System.out.println("\n=== ANÁLISE DE DISTRIBUIÇÃO DAS FUNÇÕES HASH ===\n");
        
        int totalColisaoMulti = 0;
        int totalColisaoPoli = 0;
        int totalBucketsVaziosMulti = 0;
        int totalBucketsVaziosPoli = 0;
        int totalElementos = 0;

        for (Documento doc : documentos) {
            HashTable htMulti = doc.getTabelaPalavras(); // tipoHash 1 (multiplicativo)
            String nomeBase = new File(doc.getNome()).getName();
            
            // Criar tabela com hash polinomial para comparação
            HashTable htPoli = new HashTable(257, 2);
            for (int i = 0; i < htMulti.getCapacidade(); i++) {
                HashNode atual = htMulti.tabela[i];
                while (atual != null) {
                    htPoli.put(atual.chave, atual.valor);
                    atual = atual.proximo;
                }
            }
            
            System.out.println("Documento: " + nomeBase);
            htMulti.imprimirEstatisticas("Hash Multiplicativo (fator 31)");
            htPoli.imprimirEstatisticas("Hash Polinomial (base 53)");
            System.out.println("========================================");
            
            totalColisaoMulti += htMulti.getColisaoCount();
            totalColisaoPoli += htPoli.getColisaoCount();
            
            int[] distMulti = htMulti.getDistribuicaoBuckets();
            int[] distPoli = htPoli.getDistribuicaoBuckets();
            for (int d : distMulti) if (d == 0) totalBucketsVaziosMulti++;
            for (int d : distPoli) if (d == 0) totalBucketsVaziosPoli++;
            totalElementos += htMulti.getTamanho();
        }
        
        System.out.println("\n=== RESUMO GERAL ===");
        System.out.println("Total de palavras únicas (todos os docs): " + totalElementos);
        System.out.println("Colisões totais (Multiplicativo): " + totalColisaoMulti);
        System.out.println("Colisões totais (Polinomial): " + totalColisaoPoli);
        System.out.println("Buckets vazios médio (Multiplicativo): " + (totalBucketsVaziosMulti / documentos.size()));
        System.out.println("Buckets vazios médio (Polinomial): " + (totalBucketsVaziosPoli / documentos.size()));
        */
    }


    private static List<Documento> carregarDocumentos(String dir) {

        List<Documento> docs = new ArrayList<>();
        File pasta = new File(dir);

        if (!pasta.exists() || !pasta.isDirectory()) return docs;

        for (File f : pasta.listFiles()) {
            if (f.isFile() && f.getName().endsWith(".txt")) {
                docs.add(new Documento(f.getPath()));
            }
        }

        return docs;
    }

    private static void listarAcimaDoLimiar(AVLTree arvore, double limiar, StringBuilder sb) {
        listarAcimaRec(arvore.raiz, limiar, sb);
    }

    private static void listarAcimaRec(AVLNode no, double limiar, StringBuilder sb) {
        if (no == null) return;

        listarAcimaRec(no.esq, limiar, sb);

        if (no.chave >= limiar) {
            for (Resultado r : no.resultados) {
                sb.append(formatResultado(r)).append("\n");
            }
        }

        listarAcimaRec(no.dir, limiar, sb);
    }

    private static List<Resultado> coletarTodos(AVLTree arvore) {
        List<Resultado> lista = new ArrayList<>();
        coletar(arvore.raiz, lista);
        return lista;
    }

    private static void coletar(AVLNode no, List<Resultado> lista) {
        if (no == null) return;

        coletar(no.esq, lista);

        lista.addAll(no.resultados);

        coletar(no.dir, lista);
    }

    private static int contarAcimaRec(AVLNode no, double limiar) {
        if (no == null) return 0;

        int count = contarAcimaRec(no.esq, limiar);

        if (no.chave >= limiar) {
            count += no.resultados.size();
        }

        count += contarAcimaRec(no.dir, limiar);

        return count;
    }

    private static AVLNode getMinNode(AVLNode no) {
        if (no == null) return null;
        AVLNode current = no;
        while (current.esq != null) current = current.esq;
        return current;
    }

    private static String formatResultado(Resultado r) {
        String a = new File(r.getDoc1()).getName();
        String b = new File(r.getDoc2()).getName();
        return a + " <-> " + b + " = " + String.format("%.4f", r.getSimilaridade());
    }

    private static void salvarEmArquivo(String conteudo) {
        try {
            FileWriter fw = new FileWriter("resultado.txt");
            fw.write(conteudo);
            fw.close();
        } catch (IOException e) {
            System.out.println("Erro ao gravar arquivo resultado.txt");
        }
    }


    
}