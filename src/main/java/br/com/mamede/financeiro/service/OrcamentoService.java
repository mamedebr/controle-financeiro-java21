package br.com.mamede.financeiro.service;

import br.com.mamede.financeiro.api.dto.OrcamentoDtos;
import br.com.mamede.financeiro.domain.Categoria;
import br.com.mamede.financeiro.domain.Orcamento;
import br.com.mamede.financeiro.domain.TipoTransacao;
import br.com.mamede.financeiro.exception.RecursoNaoEncontradoException;
import br.com.mamede.financeiro.exception.RegraNegocioException;
import br.com.mamede.financeiro.repository.OrcamentoRepository;
import br.com.mamede.financeiro.repository.TransacaoRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class OrcamentoService {

    private final OrcamentoRepository orcamentoRepository;
    private final TransacaoRepository transacaoRepository;
    private final CategoriaService categoriaService;

    public OrcamentoService(OrcamentoRepository orcamentoRepository,
                            TransacaoRepository transacaoRepository,
                            CategoriaService categoriaService) {
        this.orcamentoRepository = orcamentoRepository;
        this.transacaoRepository = transacaoRepository;
        this.categoriaService = categoriaService;
    }

    public List<OrcamentoDtos.Response> listar(int ano, int mes) {
        return orcamentoRepository.findByAnoAndMesOrderByCategoriaNomeAsc(ano, mes).stream()
                .map(this::paraResponse)
                .toList();
    }

    public OrcamentoDtos.Response buscar(Long id) {
        return paraResponse(buscarEntidade(id));
    }

    @Transactional
    public OrcamentoDtos.Response criar(OrcamentoDtos.Request request) {
        Categoria categoria = validarCategoria(request.categoriaId());
        if (orcamentoRepository.existsByCategoriaIdAndAnoAndMes(
                request.categoriaId(), request.ano(), request.mes())) {
            throw new RegraNegocioException("Já existe orçamento para esta categoria no período.");
        }
        Orcamento orcamento = new Orcamento(categoria, request.ano(), request.mes(), request.limite());
        return paraResponse(orcamentoRepository.save(orcamento));
    }

    @Transactional
    public OrcamentoDtos.Response atualizar(Long id, OrcamentoDtos.Request request) {
        Orcamento orcamento = buscarEntidade(id);
        Categoria categoria = validarCategoria(request.categoriaId());
        if (orcamentoRepository.existsByCategoriaIdAndAnoAndMesAndIdNot(
                request.categoriaId(), request.ano(), request.mes(), id)) {
            throw new RegraNegocioException("Já existe orçamento para esta categoria no período.");
        }
        orcamento.atualizar(categoria, request.ano(), request.mes(), request.limite());
        return paraResponse(orcamento);
    }

    @Transactional
    public void excluir(Long id) {
        orcamentoRepository.delete(buscarEntidade(id));
    }

    private Categoria validarCategoria(Long categoriaId) {
        Categoria categoria = categoriaService.buscarEntidade(categoriaId);
        if (categoria.getTipo() != TipoTransacao.DESPESA) {
            throw new RegraNegocioException("Orçamento só pode ser criado para categoria de despesa.");
        }
        return categoria;
    }

    private OrcamentoDtos.Response paraResponse(Orcamento orcamento) {
        YearMonth periodo = YearMonth.of(orcamento.getAno(), orcamento.getMes());
        LocalDate inicio = periodo.atDay(1);
        LocalDate fimExclusivo = periodo.plusMonths(1).atDay(1);
        BigDecimal gasto = transacaoRepository.somarPorCategoriaTipoEPeriodo(
                orcamento.getCategoria().getId(), TipoTransacao.DESPESA, inicio, fimExclusivo);
        return OrcamentoDtos.Response.de(orcamento, gasto);
    }

    private Orcamento buscarEntidade(Long id) {
        return orcamentoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Orçamento não encontrado: " + id));
    }
}
