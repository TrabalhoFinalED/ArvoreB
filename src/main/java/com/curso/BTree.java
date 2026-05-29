package com.curso;

/**
 * Implementação da Árvore B.
 */
public class BTree {

    BTreeNode root; // A raiz da árvore — por aqui tudo começa
    int t;          // Grau mínimo: define quantas chaves cada nó pode ter (mínimo t-1, máximo 2t-1)

    /**
     * Construtor da árvore.
     *
     * @param t grau mínimo
     */
    public BTree(int t) {

        this.root = null; // Árvore começa vazia
        this.t = t;       // Guardamos o grau mínimo para usar nas operações
    }

    /**
     * Percorre a árvore.
     */
    public void traverse() {

        if (root != null) {
            root.traverse(); // Delegamos o percurso ao nó raiz, que visita todos os filhos recursivamente
        }

        System.out.println(); // Linha em branco ao final para organizar a saída
    }

    /**
     * Busca um valor.
     *
     * @param key chave
     * @return nó encontrado
     */
    public BTreeNode search(int key) {

        if (root == null) {
            return null; // Árvore vazia — não há nada para buscar
        }

        return root.search(key); // Delegamos a busca ao nó raiz, que desce pelos filhos até encontrar
    }

    /**
     * Insere uma nova chave.
     *
     * @param key valor
     */
    public void insert(int key) {

        if (root == null) { // Árvore vazia — criamos a raiz na hora

            root = new BTreeNode(t, true); // Novo nó folha vira a raiz

            root.keys[0] = key; // Inserimos a primeira chave diretamente
            root.n = 1;         // A raiz agora tem uma chave

        } else {

            if (root.n == 2 * t - 1) { // Raiz cheia? Precisamos dividi-la antes de inserir

                BTreeNode s = new BTreeNode(t, false); // Criamos uma nova raiz (não-folha)

                s.children[0] = root; // A raiz antiga vira o primeiro filho da nova raiz

                s.splitChild(0, root); // Dividimos a raiz antiga ao meio — a chave do meio sobe para s

                int i = 0; // Decidimos em qual dos dois filhos o novo valor vai entrar

                if (s.keys[0] < key) {
                    i++; // Novo valor é maior que a chave que subiu — vai para o filho direito
                }

                s.children[i].insertNonFull(key); // Inserimos no filho correto, que agora tem espaço

                root = s; // A nova raiz assume o comando da árvore

            } else {

                root.insertNonFull(key); // Raiz tem espaço — inserimos diretamente sem dividir
            }
        }
    }

    /**
     * Remove uma chave.
     *
     * @param key valor
     */
    public void remove(int key) {

        if (root == null) {

            System.out.println("Árvore vazia."); // Não há nada para remover
            return;
        }

        root.remove(key); // Delegamos a remoção ao nó raiz, que trata todos os casos internamente

        if (root.n == 0) { // Após a remoção, a raiz ficou sem chaves?

            if (root.leaf) {
                root = null;              // Era uma folha — a árvore ficou completamente vazia
            } else {
                root = root.children[0]; // Tinha um filho — ele assume como nova raiz, enxugando um nível
            }
        }
    }
}