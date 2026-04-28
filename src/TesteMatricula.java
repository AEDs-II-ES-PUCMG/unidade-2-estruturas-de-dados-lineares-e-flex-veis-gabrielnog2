public class TesteMatricula {
    
    public static void main(String[] args) {
        
        System.out.println("===== TESTE DA PILHA COM DÍGITOS DA MATRÍCULA =====\n");
        
        String matricula = "1269078";
        Pilha<Integer> pilha = new Pilha<>();
        
        System.out.println("Matrícula: " + matricula);
        System.out.println("Dígitos únicos a serem empilhados: ");
        
        // Inserir dígitos sem repetição
        for (int i = 0; i < matricula.length(); i++) {
            int digito = Character.getNumericValue(matricula.charAt(i));
            
            // Verificar se o dígito já foi inserido
            boolean jaExiste = false;
            Pilha<Integer> pilhaTemp = new Pilha<>();
            
            while (!pilha.estaVazia()) {
                Integer valor = pilha.desempilhar();
                if (valor == digito) {
                    jaExiste = true;
                }
                pilhaTemp.empilhar(valor);
            }
            
            // Restaurar a pilha original
            while (!pilhaTemp.estaVazia()) {
                pilha.empilhar(pilhaTemp.desempilhar());
            }
            
            // Inserir o dígito se não existir
            if (!jaExiste) {
                pilha.empilhar(digito);
                System.out.print(digito + " ");
            }
        }
        
        System.out.println("\n\nConteúdo da pilha após empilhar todos os dígitos:");
        System.out.println(pilha.toString());
        System.out.println("Tamanho da pilha: " + pilha.getTamanho() + "\n");
        
        // Testar desempilhar
        System.out.println("===== TESTE DE DESEMPILHAR =====");
        while (!pilha.estaVazia()) {
            Integer valor = pilha.desempilhar();
            System.out.println("Desempilhado: " + valor + " | Pilha atual: " + pilha.toString());
        }
        
        System.out.println("\nPilha vazia? " + pilha.estaVazia());
    }
}
