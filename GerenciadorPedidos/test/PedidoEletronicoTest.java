import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInfo;

public class PedidoEletronicoTest {

    private PedidoEletronico pedido;

    @BeforeEach
    void iniciar() throws ValorInvalidoException {

        pedido = new PedidoEletronico("E1", "Rafael", 100.0, StatusPedido.PENDENTE, Categoria.ELETRONICO);
    }

    @AfterEach
    void finalizar(TestInfo info) {

        System.out.println("Teste finalizado: " + info.getDisplayName());
    }

    // ---------- cálculo de valor final ----------

    @Test
    void valorFinalNoLimiteDoDescontoNaoAplicaDesconto() throws ValorInvalidoException {

        assertEquals(130.0, pedido.calcularValorFinal(), 0.001);
    }

    @Test
    void valorFinalAbaixoDoLimiteNaoAplicaDesconto() throws ValorInvalidoException {

        pedido.setValor(50.0);

        assertEquals(75.0, pedido.calcularValorFinal(), 0.001);
    }

    @Test
    void valorFinalAcimaDoLimiteAplicaDescontoDeDezPorCento() throws ValorInvalidoException {

        pedido.setValor(200.0);

        assertEquals(220.0, pedido.calcularValorFinal(), 0.001);
    }

    @Test
    void valorFinalLogoAcimaDoLimiteAplicaDesconto() throws ValorInvalidoException {

        pedido.setValor(100.01);

        assertEquals(120.01, pedido.calcularValorFinal(), 0.001);
    }

    // ---------- exceções personalizadas ----------

    @Test
    void valorZeroLancaValorInvalidoException() {

        ValorInvalidoException e = assertThrows(ValorInvalidoException.class,
                () -> new PedidoEletronico("E2", "Rafael", 0, StatusPedido.PENDENTE, Categoria.ELETRONICO));

        assertEquals("Valor Invalido", e.getMessage());
    }

    @Test
    void valorNegativoLancaValorInvalidoException() {

        assertThrows(ValorInvalidoException.class,
                () -> new PedidoEletronico("E2", "Rafael", -10, StatusPedido.PENDENTE, Categoria.ELETRONICO));
    }

    @Test
    void setValorInvalidoLancaValorInvalidoException() {

        assertThrows(ValorInvalidoException.class, () -> pedido.setValor(0));
        assertEquals(100.0, pedido.getValor(), 0.001);
    }

    @Test
    void setValorValidoAtualizaOValor() throws ValorInvalidoException {

        pedido.setValor(250.0);

        assertEquals(250.0, pedido.getValor(), 0.001);
    }

    @Test
    void processarPedidoCanceladoLancaPedidoInvalidoException() throws ValorInvalidoException {

        Pedido cancelado = new PedidoEletronico("E3", "Rafael", 100.0, StatusPedido.CANCELADO, Categoria.ELETRONICO);

        PedidoInvalidoException e = assertThrows(PedidoInvalidoException.class, () -> cancelado.processarPedido());

        assertEquals("Pedido cancelado não pode ser processado", e.getMessage());
        assertEquals(StatusPedido.CANCELADO, cancelado.getStatus());
    }

    @Test
    void processarPedidoEntregueLancaPedidoInvalidoException() throws ValorInvalidoException {

        Pedido entregue = new PedidoEletronico("E4", "Rafael", 100.0, StatusPedido.ENTREGUE, Categoria.ELETRONICO);

        PedidoInvalidoException e = assertThrows(PedidoInvalidoException.class, () -> entregue.processarPedido());

        assertEquals("Pedido entregue não pode mudar de status", e.getMessage());
        assertEquals(StatusPedido.ENTREGUE, entregue.getStatus());
    }

    // ---------- exceções do Java ----------

    @Test
    void idVazioLancaIllegalArgumentException() {

        assertThrows(IllegalArgumentException.class,
                () -> new PedidoEletronico("  ", "Rafael", 100.0, StatusPedido.PENDENTE, Categoria.ELETRONICO));
    }

    @Test
    void idNuloLancaIllegalArgumentException() {

        assertThrows(IllegalArgumentException.class,
                () -> new PedidoEletronico(null, "Rafael", 100.0, StatusPedido.PENDENTE, Categoria.ELETRONICO));
    }

    @Test
    void nomeClienteVazioLancaIllegalArgumentException() {

        assertThrows(IllegalArgumentException.class,
                () -> new PedidoEletronico("E5", "", 100.0, StatusPedido.PENDENTE, Categoria.ELETRONICO));
    }

    @Test
    void statusNuloLancaNullPointerException() {

        assertThrows(NullPointerException.class,
                () -> new PedidoEletronico("E5", "Rafael", 100.0, null, Categoria.ELETRONICO));
    }

    @Test
    void categoriaNulaLancaNullPointerException() {

        assertThrows(NullPointerException.class,
                () -> new PedidoEletronico("E5", "Rafael", 100.0, StatusPedido.PENDENTE, null));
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

        Pedido enviado = new PedidoEletronico("E6", "Rafael", 100.0, StatusPedido.ENVIADO, Categoria.ELETRONICO);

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
    void calcularFreteEhVinteMaisDezPorCento() {

        assertEquals(30.0, pedido.calcularFrete(), 0.001);
    }

    @Test
    void pedidoEletronicoEhEntregavel() {

        assertTrue(pedido instanceof Entregavel);
    }
}
