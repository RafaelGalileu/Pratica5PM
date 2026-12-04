import java.util.ArrayList;
import java.util.Scanner;

public class App {
    public static void main(String[] args) throws Exception {

        Scanner entrada = new Scanner(System.in);

        GerenciadorPedidos gerenciador = new GerenciadorPedidos();

        int escolha = 0;

        while (escolha != 7) {

            System.out.println("1 - Cadastrar pedido");
            System.out.println("2 - Alterar o status de um pedido");
            System.out.println("3 - Processar pedidos");
            System.out.println("4 - Remover cancelados");
            System.out.println("5 - Exibir lista de pedidos (sem os cancelados)");
            System.out.println("6 - Exibir pedidos entregáveis");
            System.out.println("7 - Encerrar");

            escolha = entrada.nextInt();
            entrada.nextLine();

            if (escolha == 1) {

                System.out.println("Digite o ID do pedido");
                String id = entrada.nextLine();

                System.out.println("Digite o nome do cliente");
                String nome = entrada.nextLine();

                System.out.println("Digite o valor do pedido");
                double valor = entrada.nextDouble();
                entrada.nextLine();

                int categ = 0;

                do {
                    System.out.println("Digite a categoria do pedido");
                    System.out.println("1 - Alimento");
                    System.out.println("2 - Eletronico");
                    System.out.println("3 - Roupa");
                    categ = entrada.nextInt();
                    entrada.nextLine();

                    try {

                        if (categ == 1) {

                            gerenciador.cadastrarPedido(
                                    new PedidoAlimento(id, nome, valor, StatusPedido.PENDENTE, Categoria.ALIMENTO));
                            System.out.println("Pedido cadastrado");

                        } else if (categ == 2) {

                            gerenciador.cadastrarPedido(new PedidoEletronico(id, nome, valor, StatusPedido.PENDENTE,
                                    Categoria.ELETRONICO));
                            System.out.println("Pedido cadastrado");

                        } else if (categ == 3) {

                            gerenciador.cadastrarPedido(
                                    new PedidoRoupa(id, nome, valor, StatusPedido.PENDENTE, Categoria.ROUPA));
                            System.out.println("Pedido cadastrado");

                        } else {
                            System.out.println("Escolha inválida, digite novamente");
                        }

                    } catch (ValorInvalidoException | IllegalArgumentException e) {

                        System.out.println(e.getMessage());
                    }

                } while (categ < 1 || categ > 3);
            }

            else if (escolha == 2) {

                System.out.println("Digite o ID do pedido que deseja alterar o status");
                String id = entrada.nextLine();

                if (gerenciador.buscarPorId(id) == null) {

                    System.out.println("ID não encontrado");
                }

                else {

                    int stat = 0;
                    StatusPedido status = null;

                    do {
                        System.out.println("1 - Processando");
                        System.out.println("2 - Enviado");
                        System.out.println("3 - Entregue");
                        System.out.println("4 - Cancelado");
                        System.out.println("Digite o status desejado");

                        stat = entrada.nextInt();
                        entrada.nextLine();

                        if (stat == 1) {
                            status = StatusPedido.PROCESSANDO;
                        } else if (stat == 2) {
                            status = StatusPedido.ENVIADO;
                        } else if (stat == 3) {
                            status = StatusPedido.ENTREGUE;
                        } else if (stat == 4) {
                            status = StatusPedido.CANCELADO;
                        } else {
                            System.out.println("Opção inválida");
                        }

                    } while (stat < 1 || stat > 4);

                    try {

                        gerenciador.alterarStatus(id, status);
                        System.out.println("Status alterado");

                    } catch (PedidoInvalidoException e) {

                        System.out.println(e.getMessage());
                    }
                }
            }

            else if (escolha == 3) {

                ArrayList<String> relatorio = gerenciador.processarPedidos();

                if (relatorio.isEmpty()) {

                    System.out.println("Nenhum pedido cadastrado");
                }

                for (String linha : relatorio) {

                    System.out.println(linha);
                    System.out.println("------------");
                }
            }

            else if (escolha == 4) {

                int removidos = gerenciador.removerCancelados();

                System.out.println("Pedidos removidos: " + removidos);
            }

            else if (escolha == 5) {

                for (Pedido pedido : gerenciador.listarNaoCancelados()) {

                    System.out.println(pedido.toString());
                    System.out.println("------------");
                }
            }

            else if (escolha == 6) {

                for (Pedido pedido : gerenciador.listarEntregaveis()) {

                    System.out.println(pedido.toString());
                    System.out.println("------------");
                }
            }

            else if (escolha == 7) {
                System.out.println("Encerrando programa");
            }

            else {
                System.out.println("Escolha inválida");
            }
        }

        entrada.close();
    }

}
