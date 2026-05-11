import java.nio.charset.Charset;
import java.time.LocalDate;
import java.util.Scanner;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;

public class App {

    static String nomeArquivoDados;
    
    static Scanner teclado;

    static Produto[] produtosCadastrados;

    static int quantosProdutos = 0;

    /** Pilha de pedidos */
    static Pilha<Pedido> pilhaPedidos = new Pilha<>();
   
    /** Fila de pedidos  */
    static Fila<Pedido> filaPedidos = new Fila<>();
    
    /** Pilha de produtos mais recentemente pedidos  */
    static Pilha<Produto> pilhaProdutosRecentes = new Pilha<>();
        
    static void limparTela() {
        System.out.print("\033[H\033[2J");
        System.out.flush();
    }

    static void pausa() {
        System.out.println("Digite enter para continuar...");
        teclado.nextLine();
    }

    static void cabecalho() {
        System.out.println("AEDs II COMÉRCIO DE COISINHAS");
        System.out.println("=============================");
    }
   
    static <T extends Number> T lerOpcao(String mensagem, Class<T> classe) {
        T valor;
        System.out.println(mensagem);
        try {
            valor = classe.getConstructor(String.class).newInstance(teclado.nextLine());
        } catch (InstantiationException | IllegalAccessException | IllegalArgumentException 
                | InvocationTargetException | NoSuchMethodException | SecurityException e) {
            return null;
        }
        return valor;
    }
    
    static int menu() {
        cabecalho();
        System.out.println("1 - Listar todos os produtos");
        System.out.println("2 - Procurar por um produto, por código");
        System.out.println("3 - Procurar por um produto, por nome");
        System.out.println("4 - Iniciar novo pedido");
        System.out.println("5 - Fechar pedido");
        System.out.println("6 - Listar produtos dos pedidos mais recentes");
        System.out.println("0 - Sair");
        System.out.print("Digite sua opção: ");
        return Integer.parseInt(teclado.nextLine());
    }
    
    static Produto[] lerProdutos(String nomeArquivoDados) {
        Scanner arquivo = null;
        int numProdutos;
        String linha;
        Produto produto;
        Produto[] produtosCadastrados;
        
        try {
            arquivo = new Scanner(new File(nomeArquivoDados), Charset.forName("UTF-8"));
            
            numProdutos = Integer.parseInt(arquivo.nextLine());
            produtosCadastrados = new Produto[numProdutos];
            
            for (int i = 0; i < numProdutos; i++) {
                linha = arquivo.nextLine();
                produto = Produto.criarDoTexto(linha);
                produtosCadastrados[i] = produto;
            }
            quantosProdutos = numProdutos;
            
        } catch (IOException excecaoArquivo) {
            produtosCadastrados = null;
        } finally {
            if (arquivo != null) {
                arquivo.close();
            }
        }
        
        return produtosCadastrados;
    }
    
    static Produto localizarProduto() {
        Produto produto = null;
        Boolean localizado = false;
        
        cabecalho();
        System.out.println("Localizando um produto...");
        int idProduto = lerOpcao("Digite o código identificador do produto desejado: ", Integer.class);
        for (int i = 0; (i < quantosProdutos && !localizado); i++) {
            if (produtosCadastrados[i].hashCode() == idProduto) {
                produto = produtosCadastrados[i];
                localizado = true;
            }
        }
        return produto;   
    }
    
    static Produto localizarProdutoDescricao() {
        Produto produto = null;
        Boolean localizado = false;
        String descricao;
        
        cabecalho();
        System.out.println("Localizando um produto...");
        System.out.println("Digite o nome ou a descrição do produto desejado:");
        descricao = teclado.nextLine();
        for (int i = 0; (i < quantosProdutos && !localizado); i++) {
            if (produtosCadastrados[i].descricao.equalsIgnoreCase(descricao)) {
                produto = produtosCadastrados[i];
                localizado = true;
            }
        }
        return produto;
    }
    
    private static void mostrarProduto(Produto produto) {
        cabecalho();
        String mensagem = "Dados inválidos para o produto!";
        
        if (produto != null){
            mensagem = String.format("Dados do produto:\n%s", produto);
        }
        System.out.println(mensagem);
    }
    
    static void listarTodosOsProdutos() {
        cabecalho();
        System.out.println("\nPRODUTOS CADASTRADOS:");
        for (int i = 0; i < quantosProdutos; i++) {
            System.out.println(String.format("%02d - %s", (i + 1), produtosCadastrados[i].toString()));
        }
    }
    
    public static Pedido iniciarPedido() {
        int formaPagamento = lerOpcao("Digite a forma de pagamento do pedido, sendo 1 para pagamento à vista e 2 para pagamento a prazo", Integer.class);
        Pedido pedido = new Pedido(LocalDate.now(), formaPagamento);
        Produto produto;
        int numProdutos;
        int quantidade;
        
        listarTodosOsProdutos();
        System.out.println("Incluindo produtos no pedido...");
        numProdutos = lerOpcao("Quantos produtos serão incluídos no pedido?", Integer.class);
        for (int i = 0; i < numProdutos; i++) {
            produto = localizarProdutoDescricao();
            if (produto == null) {
                System.out.println("Produto não encontrado");
                i--;
            } else {
                quantidade = lerOpcao("Quantos itens desse produto serão incluídos no pedido?", Integer.class);
                pedido.incluirProduto(produto, quantidade);
            }
        }
        return pedido;
    }
    
    public static void finalizarPedido(Pedido pedido) {
        if (pedido != null) {
            filaPedidos.enfileirar(pedido);
            
            
            
            for (int i = 0; i < pedido.getQuantItensDePedido(); i++) {
                Produto prod = pedido.getItensDePedido()[i].getProduto();
                pilhaProdutosRecentes.empilhar(prod);
            }
            
            System.out.println("Pedido " + pedido.hashCode() + " enviado para a fila e produtos empilhados nos recentes.");
        } else {
            System.out.println("Nenhum pedido em andamento para finalizar.");
        }
    }
    
    public static void listarProdutosPedidosRecentes() {
        Integer k = lerOpcao("Quantos produtos recentes deseja visualizar?", Integer.class);
        
        if (k != null && k > 0) {
            try {
                Pilha<Produto> sub = pilhaProdutosRecentes.subPilha(k);
                
                System.out.println("\n--- PRODUTOS MAIS RECENTES ---");
                int cont = 1;
                while (!sub.vazia()) {
                    System.out.println(cont++ + "º - " + sub.desempilhar().toString());
                }
            } catch (IllegalArgumentException e) {
                System.out.println("Erro: " + e.getMessage());
            }
        } else {
            System.out.println("Quantidade inválida.");
        }
    }

    public static void executarTestePreliminar() {
        System.out.println("\n--- TESTE PRELIMINAR (FILAS E PILHAS) ---");
        
  
        Fila<Character> filaNome = new Fila<>();
        String nome = "SEU NOME"; 
        for (char c : nome.toUpperCase().toCharArray()) {
            filaNome.enfileirar(c);
        }
        char busca = 'A';
        System.out.println("Letra '" + busca + "' aparece " + filaNome.contarOcorrencias(busca) + " vezes na fila.");
    
        System.out.println("\nEmpilhando dígitos da matrícula...");
        Pilha<Integer> pilhaMatricula = new Pilha<>();
        
        int[] digitosMatricula = {8, 2, 5, 4, 1, 9}; 
        
        for (int digito : digitosMatricula) {
            pilhaMatricula.empilhar(digito);
        }
        
        System.out.print("Desempilhando Matrícula: ");
        while (!pilhaMatricula.vazia()) {
            System.out.print(pilhaMatricula.desempilhar() + " ");
        }
        System.out.println("\n-----------------------------------------\n");
    }
    
    public static void main(String[] args) {
        teclado = new Scanner(System.in, Charset.forName("UTF-8"));
        
        nomeArquivoDados = "produtos.txt";
        produtosCadastrados = lerProdutos(nomeArquivoDados);
        
        Pedido pedido = null;
        int opcao = -1;
      
        executarTestePreliminar();

        do{
            opcao = menu();
            switch (opcao) {
                case 1 -> listarTodosOsProdutos();
                case 2 -> mostrarProduto(localizarProduto());
                case 3 -> mostrarProduto(localizarProdutoDescricao());
                case 4 -> pedido = iniciarPedido();
                case 5 -> {
                    finalizarPedido(pedido);
                    pedido = null; 
                }
                case 6 -> listarProdutosPedidosRecentes();
            }
            if (opcao != 0) pausa();
        }while(opcao != 0);       

        teclado.close();    
    }
}