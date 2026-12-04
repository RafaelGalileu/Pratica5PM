import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInfo;

public class PedidoAlimentoTest {

    private PedidoAlimento pedido;

    @BeforeEach
    void iniciar() throws ValorInvalidoException {

        pedido = new PedidoAlimento("A1", "Rafael", 50.0, StatusPedido.PENDENTE, Categoria.ALIMENTO);
    }

    @AfterEach
    void finalizar(TestInfo info) {

        System.out.println("Teste finalizado: " + info.getDisplayName());
    }

    // ---------- cálculo de valor final ----------

    @Test
    void valorFinalSomaFreteFixoDeCinco() throws ValorInvalidoException {

        assertEquals(55.0, pedido.calcularValorFinal(), 0.001);
    }

    @Test
    void valorFinalNaoTemDescontoParaValorAlto() throws ValorInvalidoException {

        pedido.setValor(1000.0);

        assertEquals(1005.0, pedido.calcularValorFinal(), 0.001);
    }

    // ---------- exceções personalizadas ----------

    @Test
    void valorZeroLancaValorInvalidoException() {

        ValorInvalidoException e = assertThrows(ValorInvalidoException.class,
                () -> new PedidoAlimento("A2", "Rafael", 0, StatusPedido.PENDENTE, Categoria.ALIMENTO));

        assertEquals("Valor Invalido", e.getMessage());
    }

    @Test
    void valorNegativoLancaValorInvalidoException() {

        assertThrows(ValorInvalidoException.class,
                () -> new PedidoAlimento("A2", "Rafael", -10, StatusPedido.PENDENTE, Categoria.ALIMENTO));
    }

    @Test
    void setValorInvalidoLancaValorInvalidoException() {

        assertThrows(ValorInvalidoException.class, () -> pedido.setValor(0));
        assertEquals(50.0, pedido.getValor(), 0.001);
    }

    @Test
    void setValorValidoAtualizaOValor() throws ValorInvalidoException {

        pedido.setValor(250.0);

        assertEquals(250.0, pedido.getValor(), 0.001);
    }

    @Test
    void processarPedidoCanceladoLancaPedidoInvalidoException() throws ValorInvalidoException {

        Pedido cancelado = new PedidoAlimento("A3", "Rafael", 50.0, StatusPedido.CANCELADO, Categoria.ALIMENTO);

        PedidoInvalidoException e = assertThrows(PedidoInvalidoException.class, () -> cancelado.processarPedido());

        assertEquals("Pedido cancelado não pode ser processado", e.getMessage());
        assertEquals(StatusPedido.CANCELADO, cancelado.getStatus());
    }

    @Test
    void processarPedidoEntregueLancaPedidoInvalidoException() throws ValorInvalidoException {

        Pedido entregue = new PedidoAlimento("A4", "Rafael", 50.0, StatusPedido.ENTREGUE, Categoria.ALIMENTO);

        PedidoInvalidoException e = assertThrows(PedidoInvalidoException.class, () -> entregue.processarPedido());

        assertEquals("Pedido entregue não pode mudar de status", e.getMessage());
        assertEquals(StatusPedido.ENTREGUE, entregue.getStatus());
    }

    // ---------- exceções do Java ----------

    @Test
    void idVazioLancaIllegalArgumentException() {

        assertThrows(IllegalArgumentException.class,
                () -> new PedidoAlimento("  ", "Rafael", 50.0, StatusPedido.PENDENTE, Categoria.ALIMENTO));
    }

    @Test
    void idNuloLancaIllegalArgumentException() {

        assertThrows(IllegalArgumentException.class,
                () -> new PedidoAlimento(null, "Rafael", 50.0, StatusPedido.PENDENTE, Categoria.ALIMENTO));
    }

    @Test
    void nomeClienteVazioLancaIllegalArgumentException() {

        assertThrows(IllegalArgumentException.class,
                () -> new PedidoAlimento("A5", "", 50.0, StatusPedido.PENDENTE, Categoria.ALIMENTO));
    }

    @Test
    void statusNuloLancaNullPointerException() {

        assertThrows(NullPointerException.class,
                () -> new PedidoAlimento("A5", "Rafael", 50.0, null, Categoria.ALIMENTO));
    }

    @Test
    void categoriaNulaLancaNullPointerException() {

        assertThrows(NullPointerException.class,
                () -> new PedidoAlimento("A5", "Rafael", 50.0, StatusPedido.PENDENTE, null));
    }

    @Test
    void alterarParaStatusNuloLancaNullPointerException() {

        assertThrows(NullPointerException.class, () -> pedido.alterarStatus(null));
        assertEquals(StatusPedido.PENDENTE, pedido.getStatus());
    }

    // ---------- processamento de pedido ----------

    @Test
    void processarPedidoPendenteMudaStatusParaProcessando() throws PedidoInvalidoException {

        assertEquals(StatusPedido.PENDENTE, pedido.getStatus());

        pedido.processarPedido();

        assertEquals(StatusPedido.PROCESSANDO, pedido.getStatus());
    }

    @Test
    void processarPedidoEnviadoMudaStatusParaProcessando() throws PedidoInvalidoException, ValorInvalidoException {

        Pedido enviado = new PedidoAlimento("A6", "Rafael", 50.0, StatusPedido.ENVIADO, Categoria.ALIMENTO);

        assertDoesNotThrow(() -> enviado.processarPedido());

        assertEquals(StatusPedido.PROCESSANDO, enviado.getStatus());
    }

    @Test
    void alterarStatusDePedidoPendenteFunciona() throws PedidoInvalidoException {

        pedido.alterarStatus(StatusPedido.ENVIADO);
        assertEquals(StatusPedido.ENVIADO, pedido.getStatus());

        pedido.alterarStatus(StatusPedido.CANCELADO);
        assertEquals(StatusPedido.CANCELADO, pedido.getStatus());
    }

    // ---------- regra de enum: ENTREGUE não pode ser alterado ----------

    @Test
    void pedidoEntregueNaoPodeSerAlterado() throws PedidoInvalidoException {

        pedido.alterarStatus(StatusPedido.ENTREGUE);

        PedidoInvalidoException e = assertThrows(PedidoInvalidoException.class,
                () -> pedido.alterarStatus(StatusPedido.CANCELADO));

        assertEquals("Pedido entregue não pode mudar de status", e.getMessage());
        assertEquals(StatusPedido.ENTREGUE, pedido.getStatus());
    }

    @Test
    void pedidoEntregueNaoPodeVoltarParaPendente() throws PedidoInvalidoException {

        pedido.alterarStatus(StatusPedido.ENTREGUE);

        assertThrows(PedidoInvalidoException.class, () -> pedido.alterarStatus(StatusPedido.PENDENTE));
        assertEquals(StatusPedido.ENTREGUE, pedido.getStatus());
    }

    @Test
    void pedidoAlimentoNaoEhEntregavel() {

        assertFalse(pedido instanceof Entregavel);
    }

    @Test
    void categoriaDoPedidoEhAlimento() {

        assertEquals(Categoria.ALIMENTO, pedido.getCategoria());
        assertTrue(pedido.toString().contains("ALIMENTO"));
    }
}
