import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

/**
 * Interface de console responsável por apresentar o menu de gerenciamento de produtos
 * e encaminhar as operações escolhidas pelo usuário para o ProdutoDAO.
 */
public class MenuProdutos {
    /** Lê todas as entradas digitadas pelo usuário no console. */
    private static final Scanner teclado = new Scanner(System.in);

    /** Realiza o acesso ao banco de dados e as operações CRUD dos produtos. */
    private static final ProdutoDAO dao = new ProdutoDAO();

    /**
     * Inicia o programa, exibe o menu repetidamente e executa a opção selecionada
     * até que o usuário escolha sair.
     *
     * @param args argumentos recebidos pela linha de comando (não utilizados)
     */
    public static void main(String[] args) {
        int opcao;
        do {
            System.out.println();
            System.out.println("=== PRODUTOS == EMPRESA A ===");
            System.out.println("1-Cadastrar  2-Listar  3-Alterar  4-Excluir");
            System.out.println("5-Buscar código  6-Estoque baixo  7-Valor estoque  8-Pesquisar descrição  0-Sair");
            opcao = lerInteiro("Opção: ");

            try {
                switch (opcao) {
                    case 1 -> cadastrar();
                    case 2 -> listar();
                    case 3 -> alterar();
                    case 4 -> excluir();
                    case 5 -> buscarCodigo();
                    case 6 -> estoqueBaixo();
                    case 7 -> valorEstoque();
                    case 8 -> pesquisarDescricao();
                    case 0 -> System.out.println("Fim do programa.");
                    default -> System.out.println("Opção inválida.");
                }
            } catch (SQLException e) {
                System.out.println("Erro no banco de dados: " + e.getMessage());
            }
        } while (opcao != 0);
    }

    /**
     * Solicita os dados de um novo produto, valida as informações e o insere no banco.
     *
     * @throws SQLException se ocorrer um problema durante a inserção no banco de dados
     */
    private static void cadastrar() throws SQLException {
        String codigo = lerTexto("Código: ");
        String descricao = lerTexto("Descrição: ");
        double preco = lerDecimal("Preço (R$): ");
        int estoque = lerInteiro("Estoque: ");
        if (!validar(codigo, descricao, preco, estoque)) return;

        dao.inserir(new Produto(0, codigo, descricao, preco, estoque));
        System.out.println("Produto cadastrado!");
    }

    /**
     * Consulta todos os produtos cadastrados e os apresenta em formato de tabela.
     *
     * @throws SQLException se ocorrer um problema durante a consulta ao banco de dados
     */
    private static void listar() throws SQLException {
        List<Produto> produtos = dao.listar();
        System.out.printf("%-4s %-9s %-28s %10s %8s%n",
                "ID", "Código", "Descrição", "Preço", "Estoque");
        for (Produto p : produtos) {
            System.out.printf("%-4d %-9s %-28s %10.2f %8d%n",
                    p.getId(), p.getCodigo(), p.getDescricao(), p.getPreco(), p.getEstoque());
        }
        System.out.println(produtos.size() + " produto(s).");
    }

    /**
     * Solicita o identificador e os novos dados de um produto e atualiza o registro correspondente.
     *
     * @throws SQLException se ocorrer um problema durante a atualização no banco de dados
     */
    private static void alterar() throws SQLException {
        int id = lerInteiro("ID do produto: ");
        String descricao = lerTexto("Nova descrição: ");
        double preco = lerDecimal("Novo preço (R$): ");
        int estoque = lerInteiro("Novo estoque: ");
        if (descricao.isBlank() || preco < 0 || estoque < 0) {
            System.out.println("Descrição obrigatória; preço e estoque não podem ser negativos.");
            return;
        }

        Produto p = new Produto(id, "", descricao, preco, estoque);
        if (dao.atualizar(p) > 0) System.out.println("Produto alterado!");
        else System.out.println("Nenhum produto com o ID " + id + ".");
    }

    /**
     * Solicita o identificador e a confirmação do usuário antes de excluir um produto.
     *
     * @throws SQLException se ocorrer um problema durante a exclusão no banco de dados
     */
    private static void excluir() throws SQLException {
        int id = lerInteiro("ID do produto: ");
        String resposta = lerTexto("Confirma a exclusão (S/N)? ");
        if (resposta.equalsIgnoreCase("S")) {
            if (dao.excluir(id) > 0) System.out.println("Produto excluído!");
            else System.out.println("Nenhum produto com o ID " + id + ".");
        }
    }

    /**
     * Verifica se os dados informados no cadastro são válidos para os limites definidos.
     *
     * @param codigo código do produto, que deve ser preenchido e ter no máximo 10 caracteres
     * @param descricao descrição do produto, que deve ser preenchida e ter no máximo 100 caracteres
     * @param preco preço do produto, que não pode ser negativo
     * @param estoque quantidade em estoque, que não pode ser negativa
     * @return {@code true} quando todos os dados são válidos; {@code false} caso contrário
     */
    private static boolean validar(String codigo, String descricao, double preco, int estoque) {
        if (codigo.isBlank() || codigo.length() > 10 || descricao.isBlank()
                || descricao.length() > 100 || preco < 0 || estoque < 0) {
            System.out.println("Confira os campos: código (até 10), descrição (até 100), preço e estoque não negativos.");
            return false;
        }
        return true;
    }

    /**
     * Exibe uma pergunta e lê uma linha de texto, removendo espaços antes e depois do conteúdo.
     *
     * @param pergunta mensagem apresentada ao usuário antes da entrada
     * @return texto informado pelo usuário, já sem espaços nas extremidades
     */
    private static String lerTexto(String pergunta) {
        System.out.print(pergunta);
        return teclado.nextLine().trim();
    }

    /**
     * Solicita continuamente uma entrada até que seja informado um número inteiro válido.
     *
     * @param pergunta mensagem apresentada ao usuário antes da entrada
     * @return valor inteiro informado pelo usuário
     */
    private static int lerInteiro(String pergunta) {
        while (true) {
            try {
                return Integer.parseInt(lerTexto(pergunta));
            } catch (NumberFormatException e) {
                System.out.println("Digite um número inteiro.");
            }
        }
    }

    /**
     * Solicita continuamente um número decimal não negativo, aceitando vírgula ou ponto.
     *
     * @param pergunta mensagem apresentada ao usuário antes da entrada
     * @return valor decimal válido informado pelo usuário
     */
    private static double lerDecimal(String pergunta) {
        while (true) {
            try {
                double valor = Double.parseDouble(lerTexto(pergunta).replace(",", "."));
                if (valor < 0) {
                    System.out.println("Digite um valor igual ou maior que zero.");
                    continue;
                }
                return valor;
            } catch (NumberFormatException e) {
                System.out.println("Digite um número, por exemplo 37,50.");
            }
        }
    }

    /**
     * Busca um produto pelo código exato informado pelo usuário e mostra seus dados.
     *
     * @throws SQLException se ocorrer um problema durante a consulta ao banco de dados
     */
    private static void buscarCodigo() throws SQLException {
        String codigo = lerTexto("Código do produto: ");
        Produto p = dao.buscarPorCodigo(codigo);
        if (p == null) {
            System.out.println("Produto não encontrado.");
        } else {
            System.out.printf("%s - %s | R$ %.2f | Estoque: %d%n",
                    p.getCodigo(), p.getDescricao(), p.getPreco(), p.getEstoque());
        }
    }

    /**
     * Lista os produtos cujo estoque seja menor que o limite informado pelo usuário.
     *
     * @throws SQLException se ocorrer um problema durante a consulta ao banco de dados
     */
    private static void estoqueBaixo() throws SQLException {
        int limite = lerInteiro("Limite de estoque: ");
        List<Produto> produtos = dao.listarEstoqueBaixo(limite);
        if (produtos.isEmpty()) {
            System.out.println("Nenhum produto abaixo do limite.");
            return;
        }
        for (Produto p : produtos) {
            System.out.printf("%s - %s | Estoque: %d%n",
                    p.getCodigo(), p.getDescricao(), p.getEstoque());
        }
    }

    /**
     * Calcula e exibe o valor monetário total de todo o estoque cadastrado.
     *
     * @throws SQLException se ocorrer um problema durante o cálculo no banco de dados
     */
    private static void valorEstoque() throws SQLException {
        System.out.printf("Valor total do estoque: R$ %.2f%n", dao.valorTotalEstoque());
    }

    /**
     * Solicita um trecho de texto e lista os produtos cuja descrição contenha essa informação.
     *
     * @throws SQLException se ocorrer um problema durante a consulta ao banco de dados
     */
    private static void pesquisarDescricao() throws SQLException {
        String trecho = lerTexto("Trecho da descrição: ");
        List<Produto> produtos = dao.buscarPorDescricao(trecho);
        if (produtos.isEmpty()) {
            System.out.println("Nenhum produto encontrado.");
            return;
        }
        for (Produto p : produtos) {
            System.out.printf("%s - %s | R$ %.2f | Estoque: %d%n",
                    p.getCodigo(), p.getDescricao(), p.getPreco(), p.getEstoque());
        }
    }

}
