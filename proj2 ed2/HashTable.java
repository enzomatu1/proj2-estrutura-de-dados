
public class HashTable {
    HashNode[] tabela;
    int capacidade;
    int tamanho;
    int tipoHash;
    int colisaoCount = 0;

    public HashTable(int capacidade, int tipoHash){
        this.capacidade = capacidade;
        this.tamanho = 0;
        this.tipoHash = tipoHash;
        this.tabela = new HashNode[capacidade];
    }

    public int getHash(String chave){
        if (this.tipoHash == 1){
            return hashMulti(chave);
        } else {
            return hashPoli(chave);
        }
    }

    private int hashMulti(String chave){
        int h = 0;

        for (int i = 0; i <chave.length(); i++){
            char c = chave.charAt(i);
            h = (31 * h + c);
        }

        return (int) Math.abs(h % this.capacidade);
    }

    private int hashPoli(String chave){
        long h = 0;
        long p = 53;
        long pot = 1;

        for (int i = 0; i < chave.length(); i++){
            char c = chave.charAt(i);

            long valor = (long) c;

            h = (h + (valor * pot)) % capacidade;
            pot = (pot* p) % capacidade;
        }
        return (int) h;
    }

    public void put(String chave, int valor){
        int indice = getHash(chave);
        HashNode atual = tabela[indice];

        if(atual == null){
            tabela[indice] = new HashNode(chave, valor);
            tamanho++;
            return;
        }else{
            //colisao
            colisaoCount++;
        }

        HashNode anterior = null;

        while(atual != null){
            if(atual.chave.equals(chave)){
                atual.valor = valor;
                return;
            }
            anterior = atual; 
            atual = atual.proximo;
        }

        anterior.proximo = new HashNode(chave,valor);
        tamanho++;
    }

    public Integer get(String chave){
        int indice = getHash(chave);
        HashNode atual = tabela[indice];

        while (atual != null){
            if(atual.chave.equals(chave)){
                return atual.valor;
            }
            atual = atual.proximo;
        }
        return null;
    }

    public boolean contemChave(String chave){
        return get(chave) != null;
    }

    public int getColisaoCount() {
        return colisaoCount;
    }

    public int getTamanho() {
        return tamanho;
    }

    public int getCapacidade() {
        return capacidade;
    }

    // Retorna array com a contagem de elementos em cada bucket
    public int[] getDistribuicaoBuckets() {
        int[] dist = new int[capacidade];
        for (int i = 0; i < capacidade; i++) {
            int count = 0;
            HashNode atual = tabela[i];
            while (atual != null) {
                count++;
                atual = atual.proximo;
            }
            dist[i] = count;
        }
        return dist;
    }

    // Imprime estatísticas de distribuição
    public void imprimirEstatisticas(String label) {
        int[] dist = getDistribuicaoBuckets();
        int bucketsVazios = 0;
        int bucketsCom1 = 0;
        int bucketsCom2 = 0;
        int bucketsCom3ouMais = 0;
        int maxBucket = 0;

        for (int d : dist) {
            if (d == 0) bucketsVazios++;
            else if (d == 1) bucketsCom1++;
            else if (d == 2) bucketsCom2++;
            else bucketsCom3ouMais++;
            if (d > maxBucket) maxBucket = d;
        }

        System.out.println("--- " + label + " ---");
        System.out.println("Capacidade: " + capacidade);
        System.out.println("Elementos: " + tamanho);
        System.out.println("Colisões totais: " + colisaoCount);
        System.out.println("Buckets vazios: " + bucketsVazios);
        System.out.println("Buckets com 1 elemento: " + bucketsCom1);
        System.out.println("Buckets com 2 elementos: " + bucketsCom2);
        System.out.println("Buckets com 3+ elementos: " + bucketsCom3ouMais);
        System.out.println("Maior bucket: " + maxBucket);
        System.out.println();
    }
}

