import java.nio.charset.Charset;
import java.time.LocalDate;
import java.util.Scanner;
import java.io.File;
import java.io.IOException;
import java.io.FileWriter;
import java.lang.reflect.InvocationTargetException;

public class App {

	/** Nome do arquivo de dados. O arquivo deve estar localizado na raiz do projeto */
    static String nomeArquivoDados;
    
    /** Nome do arquivo de pedidos salvos */
    static String nomeArquivoPedidos = "pedidos.txt";
    
    /** Scanner para leitura de dados do teclado */
    static Scanner teclado;

    /** Vetor de produtos cadastrados */
    static Produto[] produtosCadastrados;

    /** Quantidade de produtos cadastrados atualmente no vetor */
    static int quantosProdutos = 0;

    /** Pilha de pedidos */
    static Pilha<Pedido> pilhaPedidos = new Pilha<>();
    
    /** Pilha de produtos mais recentemente pedidos */
    static Pilha<Produto> pilhaProdutosRecentes = new Pilha<>();
        
    static void limparTela() {
        System.out.print("\033[H\033[2J");
        System.out.flush();
    }

    /** Gera um efeito de pausa na CLI. Espera por um enter para continuar */
    static void pausa() {
        System.out.println("Digite enter para continuar...");
        teclado.nextLine();
    }

    /** Cabeçalho principal da CLI do sistema */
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
    
    /** Imprime o menu principal, lê a opção do usuário e a retorna (int).
     * @return Um inteiro com a opção do usuário.
     */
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
    
    /**
     * Lê os dados de um arquivo-texto e retorna um vetor de produtos. Arquivo-texto no formato
     * N  (quantidade de produtos) <br/>
     * tipo;descrição;preçoDeCusto;margemDeLucro;[dataDeValidade] <br/>
     * Deve haver uma linha para cada um dos produtos. Retorna um vetor vazio em caso de problemas com o arquivo.
     * @param nomeArquivoDados Nome do arquivo de dados a ser aberto.
     * @return Um vetor com os produtos carregados, ou vazio em caso de problemas de leitura.
     */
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
    		arquivo.close();
    	}
    	
    	return produtosCadastrados;
    }
    
    /** Localiza um produto no vetor de produtos cadastrados, a partir do código de produto informado pelo usuário, e o retorna. 
     *  Em caso de não encontrar o produto, retorna null 
     */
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
    
    /** Localiza um produto no vetor de produtos cadastrados, a partir do nome de produto informado pelo usuário, e o retorna. 
     *  A busca não é sensível ao caso. Em caso de não encontrar o produto, retorna null
     *  @return O produto encontrado ou null, caso o produto não tenha sido localizado no vetor de produtos cadastrados.
     */
    static Produto localizarProdutoDescricao() {
        
    	Produto produto = null;
    	Boolean localizado = false;
    	String descricao;
    	
    	cabecalho();
    	System.out.println("Localizando um produto...");
    	System.out.println("Digite o nome ou a descrição do produto desejado:");
        descricao = teclado.nextLine();
        for (int i = 0; (i < quantosProdutos && !localizado); i++) {
        	if (produtosCadastrados[i].descricao.equals(descricao)) {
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
    
    /** Lista todos os produtos cadastrados, numerados, um por linha */
    static void listarTodosOsProdutos() {
    	
        cabecalho();
        System.out.println("\nPRODUTOS CADASTRADOS:");
        for (int i = 0; i < quantosProdutos; i++) {
        	System.out.println(String.format("%02d - %s", (i + 1), produtosCadastrados[i].toString()));
        }
    }
    
    /** 
     * Inicia um novo pedido.
     * Permite ao usuário escolher e incluir produtos no pedido.
     * @return O novo pedido
     */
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
    
    /**
     * Finaliza um pedido, momento no qual ele deve ser armazenado em uma pilha de pedidos.
     * @param pedido O pedido que deve ser finalizado.
     */
    public static void finalizarPedido(Pedido pedido) {
    	
    	if (pedido != null) {
    		pilhaPedidos.empilhar(pedido);
    		
    		// Adicionar produtos do pedido à pilha de produtos recentes
    		Produto[] produtosDopedido = pedido.obterProdutos();
    		if (produtosDopedido != null) {
    			for (Produto produto : produtosDopedido) {
    				if (produto != null) {
    					pilhaProdutosRecentes.empilhar(produto);
    				}
    			}
    		}
    		
    		cabecalho();
    		System.out.println("Pedido finalizado e armazenado com sucesso!");
    		System.out.println(pedido);
    	} else {
    		cabecalho();
    		System.out.println("Nenhum pedido em andamento para finalizar.");
    	}
    }
    
    public static void listarProdutosPedidosRecentes() {
    	
    	cabecalho();
    	
    	if (pilhaPedidos.estaVazia()) {
    		System.out.println("Nenhum pedido foi finalizado.");
    		return;
    	}
    	
    	System.out.println("PRODUTOS DOS PEDIDOS MAIS RECENTES:");
    	System.out.println("===================================\n");
    	
    	Pilha<Pedido> pilhaAuxiliar = new Pilha<>();
    	
    	while (!pilhaPedidos.estaVazia()) {
    		Pedido pedidoAtual = pilhaPedidos.desempilhar();
    		pilhaAuxiliar.empilhar(pedidoAtual);
    		System.out.println(pedidoAtual);
    		System.out.println();
    	}
    	
    	while (!pilhaAuxiliar.estaVazia()) {
    		pilhaPedidos.empilhar(pilhaAuxiliar.desempilhar());
    	}
    }
    
    /**
     * Salva todos os pedidos da pilha em um arquivo de texto.
     * @param nomeArquivo Nome do arquivo onde os pedidos serão salvos.
     */
    private static void salvarPedidosEmArquivo(String nomeArquivo) {
    	
    	if (pilhaPedidos.estaVazia()) {
    		System.out.println("Nenhum pedido para salvar.");
    		return;
    	}
    	
    	try (FileWriter writer = new FileWriter(nomeArquivo, Charset.forName("UTF-8"))) {
    		
    		Pilha<Pedido> pilhaAuxiliar = new Pilha<>();
    		
    		// Desempilhar todos os pedidos e salvá-los
    		while (!pilhaPedidos.estaVazia()) {
    			Pedido pedido = pilhaPedidos.desempilhar();
    			pilhaAuxiliar.empilhar(pedido);
    			writer.write(pedido.toString() + "\n");
    			writer.write("---\n");
    		}
    		

    		while (!pilhaAuxiliar.estaVazia()) {
    			pilhaPedidos.empilhar(pilhaAuxiliar.desempilhar());
    		}
    		
    		System.out.println("Pedidos salvos com sucesso em: " + nomeArquivo);
    		
    	} catch (IOException e) {
    		System.err.println("Erro ao salvar pedidos em arquivo: " + e.getMessage());
    	}
    }
    
    /**
     * Exibe os produtos mais recentemente pedidos que estão armazenados na pilha.
     */
    private static void exibirProdutosRecentes() {
    	
    	cabecalho();
    	
    	if (pilhaProdutosRecentes.estaVazia()) {
    		System.out.println("Nenhum produto foi pedido recentemente.");
    		return;
    	}
    	
    	System.out.println("PRODUTOS MAIS RECENTEMENTE PEDIDOS:");
    	System.out.println("==================================\n");
    	
    	Pilha<Produto> pilhaAuxiliar = new Pilha<>();
    	int contador = 1;
    	
    	while (!pilhaProdutosRecentes.estaVazia()) {
    		Produto produto = pilhaProdutosRecentes.desempilhar();
    		pilhaAuxiliar.empilhar(produto);
    		System.out.println(String.format("%02d - %s", contador, produto.toString()));
    		contador++;
    	}
    	
    	// Restaurar a pilha original
    	while (!pilhaAuxiliar.estaVazia()) {
    		pilhaProdutosRecentes.empilhar(pilhaAuxiliar.desempilhar());
    	}
    }

	public static void main(String[] args) {
		
		teclado = new Scanner(System.in, Charset.forName("UTF-8"));
        
		nomeArquivoDados = "produtos.txt";
        produtosCadastrados = lerProdutos(nomeArquivoDados);
        
        Pedido pedido = null;
        
        int opcao = -1;
      
        do{
            opcao = menu();
            switch (opcao) {
                case 1 -> listarTodosOsProdutos();
                case 2 -> mostrarProduto(localizarProduto());
                case 3 -> mostrarProduto(localizarProdutoDescricao());
                case 4 -> pedido = iniciarPedido();
                case 5 -> finalizarPedido(pedido);
                case 6 -> listarProdutosPedidosRecentes();
            }
            pausa();
        }while(opcao != 0);
  
        System.out.println("\nEncerrando a aplicação...");
        salvarPedidosEmArquivo(nomeArquivoPedidos);

        teclado.close();    
    }
}
