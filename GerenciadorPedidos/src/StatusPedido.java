public enum StatusPedido {

    PENDENTE,
    PROCESSANDO,
    ENVIADO,
    ENTREGUE,
    CANCELADO;

    public boolean podeSerAlterado() {

        return this != ENTREGUE;
    }
}
