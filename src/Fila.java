import java.util.NoSuchElementException;

public class Fila<E> {

    private Celula<E> frente;
    private Celula<E> tras;

    public Fila() {
        Celula<E> sentinela = new Celula<E>();
        frente = sentinela;
        tras = sentinela;
    }

    public boolean vazia() {
        return frente == tras;
    }

    public void enfileirar(E item) {
        tras.setProximo(new Celula<E>(item));
        tras = tras.getProximo();
    }

    public E desenfileirar() {
        if (vazia()) {
            throw new NoSuchElementException("Fila vazia!");
        }
        frente = frente.getProximo();
        return frente.getItem();
    }

    public int contarOcorrencias(E elemento) {
        int cont = 0;
        for (Celula<E> i = frente.getProximo(); i != null; i = i.getProximo()) {
            if (i.getItem().equals(elemento)) {
                cont++;
            }
        }
        return cont;
    }

   
    public Fila<E> extrairLote(int numItens) {
        Fila<E> novaFila = new Fila<>();
        int cont = 0;
        
        
        while (!this.vazia() && cont < numItens) {
            novaFila.enfileirar(this.desenfileirar());
            cont++;
        }
        
        return novaFila;
    }
}