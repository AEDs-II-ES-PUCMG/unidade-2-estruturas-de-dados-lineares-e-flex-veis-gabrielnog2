import java.util.NoSuchElementException;

public class Pilha<T> {
    
    private Node<T> topo;
    private int tamanho;
    
    public Pilha() {
        this.topo = null;
        this.tamanho = 0;
    }
    
    public void empilhar(T valor) {
        Node<T> novoNode = new Node<>(valor);
        novoNode.proximo = topo;
        topo = novoNode;
        tamanho++;
    }
    
    public T desempilhar() {
        if (estaVazia()) {
            return null;
        }
        T valor = topo.valor;
        topo = topo.proximo;
        tamanho--;
        return valor;
    }
    
    public T consultarTopo() {
        if (estaVazia()) {
            return null;
        }
        return topo.valor;
    }
    
    public boolean estaVazia() {
        return tamanho == 0;
    }
    
    public int getTamanho() {
        return tamanho;
    }
    
    public void limpar() {
        topo = null;
        tamanho = 0;
    }
    
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("[");
        Node<T> atual = topo;
        while (atual != null) {
            sb.append(atual.valor);
            if (atual.proximo != null) {
                sb.append(", ");
            }
            atual = atual.proximo;
        }
        sb.append("]");
        return sb.toString();
    }
    
    /**
     * Cria e devolve uma nova pilha contendo os primeiros K elementos do topo da pilha atual.
     * A pilha original não é modificada.
     * @param numItens Quantidade de elementos a serem copiados do topo da pilha.
     * @return Uma nova pilha contendo os primeiros numItens elementos, ou uma pilha vazia 
     *         se numItens for inválido ou maior que o tamanho da pilha.
     */
    public Pilha<T> subPilha(int numItens) {
        
        Pilha<T> novaSubPilha = new Pilha<>();
        

        if (numItens <= 0 || numItens > tamanho) {
            return novaSubPilha; 
        }
        
        // Pilha auxiliar para percorrer os elementos sem modificar a original
        Pilha<T> pilhaAuxiliar = new Pilha<>();
        Node<T> atual = topo;
        
        // Desempilhar os primeiros numItens elementos
        for (int i = 0; i < numItens && atual != null; i++) {
            T valor = atual.valor;
            pilhaAuxiliar.empilhar(valor);
            novaSubPilha.empilhar(valor);
            atual = atual.proximo;
        }
        
        return novaSubPilha;
    }
    
    private static class Node<T> {
        T valor;
        Node<T> proximo;
        
        Node(T valor) {
            this.valor = valor;
            this.proximo = null;
        }
    }
}