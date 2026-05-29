package com.curso;

/**
 * Classe que representa um nó da Árvore B.
 */
class BTreeNode {

    int[] keys;         // Array com as chaves armazenadas nesse nó
    int t;              // Grau mínimo — define os limites de chaves e filhos
    BTreeNode[] children; // Array com os filhos desse nó
    int n;              // Quantidade atual de chaves no nó
    boolean leaf;       // true se for folha, false se tiver filhos

    /**
     * Construtor do nó.
     *
     * @param t grau mínimo da árvore
     * @param leaf indica se é folha
     */
    public BTreeNode(int t, boolean leaf) {

        this.t = t;
        this.leaf = leaf;

        this.keys = new int[2 * t - 1];    // Um nó pode ter no máximo 2t-1 chaves
        this.children = new BTreeNode[2 * t]; // E no máximo 2t filhos

        this.n = 0; // Começa vazio
    }

    /**
     * Percorre e imprime a árvore.
     */
    public void traverse() {

        int i;

        for (i = 0; i < n; i++) {

            if (!leaf) {
                children[i].traverse(); // Antes de imprimir a chave, visitamos o filho à esquerda dela
            }

            System.out.print(keys[i] + " "); // Imprimimos a chave atual
        }

        if (!leaf) {
            children[i].traverse(); // Visitamos o último filho — o que fica à direita de todas as chaves
        }
    }

    /**
     * Busca uma chave no nó.
     *
     * @param key valor procurado
     * @return nó encontrado
     */
    public BTreeNode search(int key) {

        int i = 0;

        while (i < n && key > keys[i]) {
            i++; // Avançamos até achar uma chave maior ou igual à procurada
        }

        if (i < n && keys[i] == key) {
            return this; // Encontramos a chave nesse nó — retornamos ele
        }

        if (leaf) {
            return null; // Chegamos numa folha sem encontrar — a chave não existe
        }

        return children[i].search(key); // Descemos para o filho correto e continuamos a busca
    }

    /**
     * Insere uma chave em nó não cheio.
     *
     * @param key valor a inserir
     */
    public void insertNonFull(int key) {

        int i = n - 1; // Começamos pelo final do array de chaves

        if (leaf) { // Nó folha — inserimos diretamente na posição certa

            while (i >= 0 && keys[i] > key) {

                keys[i + 1] = keys[i]; // Empurramos as chaves maiores para a direita...
                i--;
            }

            keys[i + 1] = key; // ...e encaixamos a nova chave no espaço aberto
            n++;

        } else { // Nó interno — precisamos descer para o filho correto

            while (i >= 0 && keys[i] > key) {
                i--; // Localizamos qual filho deve receber a nova chave
            }

            if (children[i + 1].n == 2 * t - 1) { // Filho está cheio? Dividimos antes de descer

                splitChild(i + 1, children[i + 1]); // A chave do meio do filho sobe para cá

                if (keys[i + 1] < key) {
                    i++; // A divisão criou dois filhos — decidimos qual dos dois recebe a chave
                }
            }

            children[i + 1].insertNonFull(key); // Descemos para o filho com espaço garantido
        }
    }

    /**
     * Divide um filho cheio.
     *
     * @param i índice do filho
     * @param y filho cheio
     */
    public void splitChild(int i, BTreeNode y) {

        BTreeNode z = new BTreeNode(y.t, y.leaf); // Criamos o novo nó que vai receber a metade direita de y

        z.n = t - 1; // O novo nó recebe t-1 chaves (a metade direita)

        for (int j = 0; j < t - 1; j++) {
            z.keys[j] = y.keys[j + t]; // Copiamos as chaves da metade direita para z
        }

        if (!y.leaf) {

            for (int j = 0; j < t; j++) {
                z.children[j] = y.children[j + t]; // Copiamos também os filhos correspondentes
            }
        }

        y.n = t - 1; // y fica apenas com a metade esquerda

        for (int j = n; j >= i + 1; j--) {
            children[j + 1] = children[j]; // Abrimos espaço no array de filhos para encaixar z
        }

        children[i + 1] = z; // z entra como novo filho à direita de y

        for (int j = n - 1; j >= i; j--) {
            keys[j + 1] = keys[j]; // Abrimos espaço no array de chaves para a chave que vai subir
        }

        keys[i] = y.keys[t - 1]; // A chave do meio de y sobe para esse nó

        n++; // Esse nó ganhou mais uma chave
    }

    /**
     * Remove uma chave.
     *
     * @param key valor a remover
     */
    public void remove(int key) {

        int idx = findKey(key); // Localizamos onde a chave está (ou deveria estar)

        // CASO 1: chave encontrada no nó atual
        if (idx < n && keys[idx] == key) {

            if (leaf) {

                System.out.println("Remoção " + key + ": folha sem underflow");
                removeFromLeaf(idx); // Caso mais simples — só removemos da folha

            } else {

                System.out.println("Remoção " + key + ": nó interno");
                removeFromNonLeaf(idx); // Nó interno — precisamos de uma estratégia mais cuidadosa
            }

        } else { // Chave não está nesse nó — precisamos descer

            if (leaf) {

                System.out.println("A chave " + key + " não existe."); // Chegamos numa folha sem encontrar
                return;
            }

            boolean flag = (idx == n); // flag indica se vamos descer pelo último filho

            if (children[idx].n < t) {
                fill(idx); // Filho tem poucas chaves — precisamos reabastecê-lo antes de descer
            }

            if (flag && idx > n) {
                children[idx - 1].remove(key); // O fill pode ter feito um merge, ajustamos o índice
            } else {
                children[idx].remove(key); // Descemos para o filho correto
            }
        }
    }

    /**
     * Encontra índice da chave.
     *
     * @param key chave procurada
     * @return índice
     */
    private int findKey(int key) {

        int idx = 0;

        while (idx < n && keys[idx] < key) {
            idx++; // Avançamos enquanto a chave atual for menor que a procurada
        }

        return idx; // Retornamos a posição onde a chave está ou deveria estar
    }

    /**
     * Remove de folha.
     *
     * @param idx índice da chave
     */
    private void removeFromLeaf(int idx) {

        for (int i = idx + 1; i < n; i++) {
            keys[i - 1] = keys[i]; // Deslocamos as chaves à direita para preencher o espaço vazio
        }

        n--; // O nó perdeu uma chave
    }

    /**
     * Remove de nó interno.
     *
     * @param idx índice da chave
     */
    private void removeFromNonLeaf(int idx) {

        int key = keys[idx]; // Guardamos a chave que será removida

        // Filho esquerdo tem chaves suficientes — usamos o predecessor
        if (children[idx].n >= t) {

            int pred = getPredecessor(idx); // Pegamos o maior valor da subárvore esquerda

            System.out.println("Substituto (predecessor): " + pred);

            keys[idx] = pred; // Substituímos a chave removida pelo predecessor...

            children[idx].remove(pred); // ...e removemos o predecessor lá de baixo

        }

        // Filho direito tem chaves suficientes — usamos o sucessor
        else if (children[idx + 1].n >= t) {

            int succ = getSuccessor(idx); // Pegamos o menor valor da subárvore direita

            System.out.println("Substituto (sucessor): " + succ);

            keys[idx] = succ; // Substituímos a chave removida pelo sucessor...

            children[idx + 1].remove(succ); // ...e removemos o sucessor lá de baixo

        }

        // Nenhum dos filhos tem chaves suficientes — fazemos merge
        else {

            System.out.println("Aplicado merge");

            merge(idx); // Unimos os dois filhos em um só, a chave removida desce junto

            children[idx].remove(key); // Agora removemos a chave do nó resultante do merge
        }
    }

    /**
     * Obtém predecessor.
     *
     * @param idx índice
     * @return predecessor
     */
    private int getPredecessor(int idx) {

        BTreeNode cur = children[idx];

        while (!cur.leaf) {
            cur = cur.children[cur.n]; // Sempre vamos para o filho mais à direita até chegar na folha
        }

        return cur.keys[cur.n - 1]; // A última chave da folha é o predecessor — o maior da subárvore
    }

    /**
     * Obtém sucessor.
     *
     * @param idx índice
     * @return sucessor
     */
    private int getSuccessor(int idx) {

        BTreeNode cur = children[idx + 1];

        while (!cur.leaf) {
            cur = cur.children[0]; // Sempre vamos para o filho mais à esquerda até chegar na folha
        }

        return cur.keys[0]; // A primeira chave da folha é o sucessor — o menor da subárvore
    }

    /**
     * Preenche filho com menos que t-1 chaves.
     *
     * @param idx índice do filho
     */
    private void fill(int idx) {

        // Irmão esquerdo tem chaves sobrando — pegamos uma emprestada
        if (idx != 0 && children[idx - 1].n >= t) {

            System.out.println("Redistribuição pela esquerda");

            borrowFromPrev(idx); // Uma chave do irmão esquerdo desce via pai para o filho

        }

        // Irmão direito tem chaves sobrando — pegamos uma emprestada
        else if (idx != n && children[idx + 1].n >= t) {

            System.out.println("Redistribuição pela direita");

            borrowFromNext(idx); // Uma chave do irmão direito desce via pai para o filho

        }

        // Nenhum irmão tem chaves sobrando — precisamos fazer merge
        else {

            System.out.println("Merge realizado");

            if (idx != n) {
                merge(idx);     // Fundimos o filho com o irmão direito
            } else {
                merge(idx - 1); // Último filho — fundimos com o irmão esquerdo
            }
        }
    }

    /**
     * Pega chave do irmão esquerdo.
     *
     * @param idx índice
     */
    private void borrowFromPrev(int idx) {

        BTreeNode child = children[idx];       // O filho que precisa de mais uma chave
        BTreeNode sibling = children[idx - 1]; // O irmão esquerdo que vai emprestar

        for (int i = child.n - 1; i >= 0; i--) {
            child.keys[i + 1] = child.keys[i]; // Abrimos espaço no início do filho para receber a chave do pai
        }

        if (!child.leaf) {

            for (int i = child.n; i >= 0; i--) {
                child.children[i + 1] = child.children[i]; // Deslocamos também os filhos para abrir espaço
            }
        }

        child.keys[0] = keys[idx - 1]; // A chave do pai desce para o início do filho

        if (!child.leaf) {
            child.children[0] = sibling.children[sibling.n]; // O último filho do irmão acompanha a chave
        }

        keys[idx - 1] = sibling.keys[sibling.n - 1]; // A última chave do irmão sobe para o pai

        child.n++;    // Filho ganhou uma chave
        sibling.n--;  // Irmão perdeu uma chave
    }

    /**
     * Pega chave do irmão direito.
     *
     * @param idx índice
     */
    private void borrowFromNext(int idx) {

        BTreeNode child = children[idx];       // O filho que precisa de mais uma chave
        BTreeNode sibling = children[idx + 1]; // O irmão direito que vai emprestar

        child.keys[child.n] = keys[idx]; // A chave do pai desce para o final do filho

        if (!child.leaf) {
            child.children[child.n + 1] = sibling.children[0]; // O primeiro filho do irmão acompanha a chave
        }

        keys[idx] = sibling.keys[0]; // A primeira chave do irmão sobe para o pai

        for (int i = 1; i < sibling.n; i++) {
            sibling.keys[i - 1] = sibling.keys[i]; // Deslocamos as chaves do irmão para preencher o espaço
        }

        if (!sibling.leaf) {

            for (int i = 1; i <= sibling.n; i++) {
                sibling.children[i - 1] = sibling.children[i]; // Deslocamos também os filhos do irmão
            }
        }

        child.n++;    // Filho ganhou uma chave
        sibling.n--;  // Irmão perdeu uma chave
    }

    /**
     * Faz merge entre filhos.
     *
     * @param idx índice
     */
    private void merge(int idx) {

        BTreeNode child = children[idx];       // Filho esquerdo — vai absorver tudo
        BTreeNode sibling = children[idx + 1]; // Filho direito — vai ser absorvido

        child.keys[t - 1] = keys[idx]; // A chave do pai desce para o meio do nó resultante

        for (int i = 0; i < sibling.n; i++) {
            child.keys[i + t] = sibling.keys[i]; // Copiamos todas as chaves do irmão para o filho
        }

        if (!child.leaf) {

            for (int i = 0; i <= sibling.n; i++) {
                child.children[i + t] = sibling.children[i]; // Copiamos também os filhos do irmão
            }
        }

        for (int i = idx + 1; i < n; i++) {
            keys[i - 1] = keys[i]; // Removemos a chave que desceu do pai, deslocando as demais
        }

        for (int i = idx + 2; i <= n; i++) {
            children[i - 1] = children[i]; // Removemos o ponteiro para o irmão absorvido
        }

        child.n += sibling.n + 1; // O filho agora tem suas chaves + as do irmão + a que desceu do pai

        n--; // Esse nó perdeu uma chave (a que desceu para o merge)
    }
}