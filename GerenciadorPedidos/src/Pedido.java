import java.util.Objects;

public abstract class Pedido implements Processavel {

    private String id;
    private String nomeCliente;
    private double valor;
    private StatusPedido status;
    private Categoria categoria;

    public Pedido(String id, String nomeCliente, double valor, StatusPedido status, Categoria categoria)
            throws ValorInvalidoException {

        if (valor <= 0) {

            throw new ValorInvalidoException("Valor Invalido");
        }

        if (id == null || id.trim().isEmpty()) {

            throw new IllegalArgumentException("ID inválido");
        }

        if (nomeCliente == null || nomeCliente.trim().isEmpty()) {

            throw new IllegalArgumentException("Nome do cliente inválido");
        }

        Objects.requireNonNull(status, "Status não pode ser nulo");
        Objects.requireNonNull(categoria, "Categoria não pode ser nula");

        this.id = id;
        this.nomeCliente = nomeCliente;
        this.valor = valor;
        this.status = status;
        this.categoria = categoria;
    }

    public void processarPedido() throws PedidoInvalidoException {

        if (getStatus() == StatusPedido.CANCELADO) {

            throw new PedidoInvalidoException("Pedido cancelado não pode ser processado");
        }

        alterarStatus(StatusPedido.PROCESSANDO);
    }

    public void alterarStatus(StatusPedido novoStatus) throws PedidoInvalidoException {

        Objects.requireNonNull(novoStatus, "Status não pode ser nulo");

        if (!status.podeSerAlterado()) {

            throw new PedidoInvalidoException("Pedido entregue não pode mudar de status");
        }

        this.status = novoStatus;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getNomeCliente() {
        return nomeCliente;
    }

    public void setNomeCliente(String nomeCliente) {
        this.nomeCliente = nomeCliente;
    }

    public double getValor() {
        return valor;
    }

    public void setValor(double valor) throws ValorInvalidoException {

        if (valor <= 0) {

            throw new ValorInvalidoException("Valor Invalido");
        }

        this.valor = valor;
    }

    public StatusPedido getStatus() {
        return status;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public void setCategoria(Categoria categoria) {
        this.categoria = categoria;
    }

    @Override
    public String toString() {
        return "Pedido [id=" + id + ", nomeCliente=" + nomeCliente + ", valor=" + valor + ", status=" + status
                + ", categoria=" + categoria + "]";
    }

}
