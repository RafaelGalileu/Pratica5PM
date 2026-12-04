import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInfo;

public class GerenciadorPedidosTest {

    private GerenciadorPedidos gerenciador;
    private PedidoAlimento alimento;
    private PedidoEletronico eletronico;
    private PedidoRoupa roupa;

    @BeforeEach
    void iniciar() throws ValorInvalidoException {

        gerenciador = new GerenciadorPedidos();

        alimento = new PedidoAlimento("A1", "Ana", 50.0, StatusPedido.PENDENTE, Categoria.ALIMENTO);
        eletronico = new PedidoEletronico("E1", "Bruno", 300.0, StatusPedido.PENDENTE, Categoria.ELETRONICO);
        roupa = new PedidoRoupa("R1", "Carla", 120.0, StatusPedido.CANCELADO, Categoria.ROUPA);

        gerenciador.cadastrarPedido(alimento);
        gerenciador.cadastrarPedido(eletronico);
        gerenciador.cadastrarPedido(roupa);
    }

    @AfterEach
    void finalizar(TestInfo info) {

        System.out.println("Teste finalizado: " + info.getDisplayName());
    }

    // ---------- cadastro e busca ----------

    @Test
    void cadastrarPedidoAumentaOTamanho() throws ValorInvalidoException {

        assertEquals(3, gerenciador.getTamanho());

        gerenciador.cadastrarPedido(new PedidoAlimento("A2", "Duda", 10.0, StatusPedido.PENDENTE, Categoria.ALIMENTO));

        assertEquals(4, gerenciador.getTamanho());
    }

    @Test
    void cadastrarPedidoNuloLancaNullPointerException() {

        assertThrows(NullPointerException.class, () -> gerenciador.cadastrarPedido(null));
        assertEquals(3, gerenciador.getTamanho());
    }

    @Test
    void buscarPorIdExistenteRetornaOPedido() {

        assertNotNull(gerenciador.buscarPorId("E1"));
        assertEquals("Bruno", gerenciador.buscarPorId("E1").getNomeCliente());
    }

    @Test
    void buscarPorIdInexistenteRetornaNulo() {

        assertNull(gerenciador.buscarPorId("X9"));
    }

    // ---------- alteração de status ----------

    @Test
    void alterarStatusAtualizaOPedido() throws PedidoInvalidoException {

        gerenciador.alterarStatus("A1", StatusPedido.ENVIADO);

        assertEquals(StatusPedido.ENVIADO, alimento.getStatus());
    }

    @Test
    void alterarStatusDeIdInexistenteLancaPedidoInvalidoException() {

        PedidoInvalidoException e = assertThrows(PedidoInvalidoException.class,
                () -> gerenciador.alterarStatus("X9", StatusPedido.ENVIADO));

        assertEquals("Pedido não encontrado", e.getMessage());
    }

    @Test
    void pedidoEntregueNaoPodeSerAlteradoPeloGerenciador() throws PedidoInvalidoException {

        gerenciador.alterarStatus("E1", StatusPedido.ENTREGUE);

        PedidoInvalidoException e = assertThrows(PedidoInvalidoException.class,
                () -> gerenciador.alterarStatus("E1", StatusPedido.CANCELADO));

        assertEquals("Pedido entregue não pode mudar de status", e.getMessage());
        assertEquals(StatusPedido.ENTREGUE, eletronico.getStatus());
    }

    @Test
    void alterarParaStatusNuloLancaNullPointerException() {

        assertThrows(NullPointerException.class, () -> gerenciador.alterarStatus("A1", null));
    }

    // ---------- processamento ----------

    @Test
    void processarPedidosAlteraOStatusDosPedidosValidos() {

        gerenciador.processarPedidos();

        assertEquals(StatusPedido.PROCESSANDO, alimento.getStatus());
        assertEquals(StatusPedido.PROCESSANDO, eletronico.getStatus());
    }

    @Test
    void processarPedidosNaoAlteraPedidoCancelado() {

        gerenciador.processarPedidos();

        assertEquals(StatusPedido.CANCELADO, roupa.getStatus());
    }

    @Test
    void processarPedidosNaoLancaExcecaoComCanceladoEEntregue() throws PedidoInvalidoException {

        gerenciador.alterarStatus("A1", StatusPedido.ENTREGUE);

        ArrayList<String> relatorio = assertDoesNotThrow(() -> gerenciador.processarPedidos());

        assertEquals(3, relatorio.size());
        assertEquals("ID: A1 - Pedido entregue não pode mudar de status", relatorio.get(0));
        assertEquals("ID: E1 - Pedido processado", relatorio.get(1));
        assertEquals("ID: R1 - Pedido cancelado não pode ser processado", relatorio.get(2));
        assertEquals(StatusPedido.ENTREGUE, alimento.getStatus());
    }

    @Test
    void processarPedidosSemPedidosRetornaRelatorioVazio() {

        GerenciadorPedidos vazio = new GerenciadorPedidos();

        assertTrue(vazio.processarPedidos().isEmpty());
    }

    // ---------- remoção e listagens ----------

    @Test
    void removerCanceladosRemoveSomenteOsCancelados() {

        int removidos = gerenciador.removerCancelados();

        assertEquals(1, removidos);
        assertEquals(2, gerenciador.getTamanho());
        assertNull(gerenciador.buscarPorId("R1"));
        assertNotNull(gerenciador.buscarPorId("A1"));
    }

    @Test
    void removerCanceladosSemCanceladosRetornaZero() throws PedidoInvalidoException {

        gerenciador.removerCancelados();

        assertEquals(0, gerenciador.removerCancelados());
        assertEquals(2, gerenciador.getTamanho());
    }

    @Test
    void listarNaoCanceladosNaoInclueCancelados() {

        ArrayList<Pedido> lista = gerenciador.listarNaoCancelados();

        assertEquals(2, lista.size());
        assertFalse(lista.contains(roupa));
    }

    @Test
    void listarEntregaveisRetornaApenasPedidosEntregaveis() {

        ArrayList<Pedido> lista = gerenciador.listarEntregaveis();

        assertEquals(2, lista.size());
        assertTrue(lista.contains(eletronico));
        assertTrue(lista.contains(roupa));
        assertFalse(lista.contains(alimento));
    }
}
