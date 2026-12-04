import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInfo;

public class StatusPedidoTest {

    private StatusPedido[] todos;

    @BeforeEach
    void iniciar() {

        todos = StatusPedido.values();
    }

    @AfterEach
    void finalizar(TestInfo info) {

        System.out.println("Teste finalizado: " + info.getDisplayName());
    }

    @Test
    void enumTemOsCincoStatus() {

        assertEquals(5, todos.length);
        assertEquals(StatusPedido.PENDENTE, StatusPedido.valueOf("PENDENTE"));
    }

    @Test
    void statusEntreguePodeSerAlteradoEhFalso() {

        assertFalse(StatusPedido.ENTREGUE.podeSerAlterado());
    }

    @Test
    void demaisStatusPodemSerAlterados() {

        for (StatusPedido status : todos) {

            if (status != StatusPedido.ENTREGUE) {

                assertTrue(status.podeSerAlterado(), status + " deveria poder ser alterado");
            }
        }
    }

    @Test
    void valueOfComNomeInexistenteLancaIllegalArgumentException() {

        assertThrows(IllegalArgumentException.class, () -> StatusPedido.valueOf("PERDIDO"));
    }
}
