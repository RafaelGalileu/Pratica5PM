import java.util.ArrayList;
import java.util.Iterator;
import java.util.Objects;

public class GerenciadorPedidos {

    private ArrayList<Pedido> pedidos;

    public GerenciadorPedidos() {

        this.pedidos = new ArrayList<>();
    }

    public void cadastrarPedido(Pedido pedido) {

        Objects.requireNonNull(pedido, "Pedido não pode ser nulo");

        pedidos.add(pedido);
    }

    public Pedido buscarPorId(String id) {

        Iterator<Pedido> it = pedidos.iterator();

        while (it.hasNext()) {

            Pedido pedido = it.next();

            if (pedido.getId().equals(id)) {

                return pedido;
            }
        }

        return null;
    }

    public void alterarStatus(String id, StatusPedido novoStatus) throws PedidoInvalidoException {

        Pedido pedido = buscarPorId(id);

        if (pedido == null) {

            throw new PedidoInvalidoException("Pedido não encontrado");
        }

        pedido.alterarStatus(novoStatus);
    }

    public ArrayList<String> processarPedidos() {

        ArrayList<String> relatorio = new ArrayList<>();

        Iterator<Pedido> it = pedidos.iterator();

        while (it.hasNext()) {

            Pedido pedido = it.next();

            try {

                pedido.processarPedido();

                relatorio.add("ID: " + pedido.getId() + " - Pedido processado");

            } catch (PedidoInvalidoException e) {

                relatorio.add("ID: " + pedido.getId() + " - " + e.getMessage());
            }
        }

        return relatorio;
    }

    public int removerCancelados() {

        int removidos = 0;

        Iterator<Pedido> it = pedidos.iterator();

        while (it.hasNext()) {

            Pedido pedido = it.next();

            if (pedido.getStatus() == StatusPedido.CANCELADO) {

                it.remove();
                removidos++;
            }
        }

        return removidos;
    }

    public ArrayList<Pedido> listarNaoCancelados() {

        ArrayList<Pedido> lista = new ArrayList<>();

        Iterator<Pedido> it = pedidos.iterator();

        while (it.hasNext()) {

            Pedido pedido = it.next();

            if (pedido.getStatus() != StatusPedido.CANCELADO) {

                lista.add(pedido);
            }
        }

        return lista;
    }

    public ArrayList<Pedido> listarEntregaveis() {

        ArrayList<Pedido> lista = new ArrayList<>();

        Iterator<Pedido> it = pedidos.iterator();

        while (it.hasNext()) {

            Pedido pedido = it.next();

            if (pedido instanceof Entregavel) {

                lista.add(pedido);
            }
        }

        return lista;
    }

    public int getTamanho() {
        return pedidos.size();
    }

    public ArrayList<Pedido> getPedidos() {
        return pedidos;
    }

    public void setPedidos(ArrayList<Pedido> pedidos) {
        this.pedidos = pedidos;
    }

}
