package br.com.mamede.financeiro.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import br.com.mamede.financeiro.api.dto.TransacaoDtos;
import br.com.mamede.financeiro.domain.Categoria;
import br.com.mamede.financeiro.domain.Conta;
import br.com.mamede.financeiro.domain.TipoConta;
import br.com.mamede.financeiro.domain.TipoTransacao;
import br.com.mamede.financeiro.domain.Transacao;
import br.com.mamede.financeiro.exception.RegraNegocioException;
import br.com.mamede.financeiro.repository.TransacaoRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TransacaoServiceTest {

    @Mock
    private TransacaoRepository transacaoRepository;
    @Mock
    private ContaService contaService;
    @Mock
    private CategoriaService categoriaService;

    private TransacaoService service;
    private Conta conta;

    @BeforeEach
    void setUp() {
        service = new TransacaoService(transacaoRepository, contaService, categoriaService);
        conta = new Conta("Conta corrente", TipoConta.CORRENTE, BigDecimal.ZERO, true);
        when(contaService.buscarEntidade(1L)).thenReturn(conta);
    }

    @Test
    void criaTransacaoQuandoCategoriaCombinaComTipo() {
        Categoria categoria = new Categoria("Mercado", TipoTransacao.DESPESA, "#22c55e", true);
        when(categoriaService.buscarEntidade(2L)).thenReturn(categoria);
        when(transacaoRepository.save(any(Transacao.class)))
                .thenAnswer(invocacao -> invocacao.getArgument(0));

        TransacaoDtos.Response response = service.criar(request(TipoTransacao.DESPESA));

        assertEquals("Compra do mês", response.descricao());
        assertEquals(new BigDecimal("250.00"), response.valor());
        assertEquals("Mercado", response.categoriaNome());
    }

    @Test
    void rejeitaTransacaoComCategoriaDeOutroTipo() {
        Categoria categoria = new Categoria("Salário", TipoTransacao.RECEITA, null, true);
        when(categoriaService.buscarEntidade(2L)).thenReturn(categoria);

        assertThrows(RegraNegocioException.class,
                () -> service.criar(request(TipoTransacao.DESPESA)));
    }

    private TransacaoDtos.Request request(TipoTransacao tipo) {
        return new TransacaoDtos.Request(
                "Compra do mês", new BigDecimal("250.00"), tipo,
                LocalDate.of(2026, 12, 20), true, null, 1L, 2L);
    }
}
