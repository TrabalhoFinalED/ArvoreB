package com.curso;

/**
 * Classe principal para testes da Árvore B.
 */
public class Main {

    /**
     * Método principal.
     *
     * @param args argumentos
     */
    public static void main(String[] args) {

        // Ordem 4 — cada nó pode ter no máximo 4 filhos e 3 chaves
        BTree tree = new BTree(2); // Criamos a árvore B com grau mínimo 2 (equivale à ordem 4)

        int[] values = {
                1, 3, 7, 10, 11, 13, 14, 15,
                18, 16, 19, 24, 25, 26, 21,
                4, 5, 20, 22, 2, 17, 12, 6
        }; // 23 valores que serão inseridos na árvore, um por um

        System.out.println("======== INSERÇÃO ========"); // Anuncia o início das inserções

        for (int value : values) {
            tree.insert(value); // Insere cada valor — a árvore divide nós automaticamente quando necessário
        }

        tree.traverse(); // Mostra como a árvore ficou depois de todas as inserções

        int[] removals = {6, 13, 7, 4, 2, 16}; // Seis valores que serão removidos, nessa ordem

        for (int value : removals) {

            System.out.println("\n======== REMOVENDO " + value + " ========"); // Anuncia qual valor sai agora

            tree.remove(value); // Remove o valor — a árvore faz merge ou redistribuição se necessário

            tree.traverse(); // Exibe o estado da árvore após cada remoção
        }
    }
}