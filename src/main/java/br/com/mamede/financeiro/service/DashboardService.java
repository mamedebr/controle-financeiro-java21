package br.com.mamede.financeiro.service;

import br.com.mamede.financeiro.api.dto.DashboardDtos;
import br.com.mamede.financeiro.domain.TipoTransacao;
import br.com.mamede.financeiro.repository.TransacaoRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class DashboardService {

    private final TransacaoRepository transacaoRepository;
    private final ContaService contaService;

    public DashboardService(TransacaoRepository transacaoRepository, ContaService contaService) {
        this.transacaoRepository = transacaoRepository;
        this.contaService = contaService;
    }

    public DashboardDtos.Resumo resumo(int ano, int mes) {
        YearMonth periodo = YearMonth.of(ano, mes);
        LocalDate inicio = periodo.atDay(1);
        LocalDate fimExclusivo = periodo.plusMonths(1).atDay(1);

        BigDecimal receitas = transacaoRepository.somarPorTipoEPeriodo(
                TipoTransacao.RECEITA, inicio, fimExclusivo);
        BigDecimal despesas = transacaoRepository.somarPorTipoEPeriodo(
                TipoTransacao.DESPESA, inicio, fimExclusivo);

        List<DashboardDtos.TotalPorCategoria> porCategoria = transacaoRepository
                .somarPorCategoriaEPeriodo(inicio, fimExclusivo).stream()
                .map(linha -> new DashboardDtos.TotalPorCategoria(
                        (String) linha[0], (TipoTransacao) linha[1], (BigDecimal) linha[2]))
                .toList();

        return new DashboardDtos.Resumo(
                ano, mes, receitas, despesas, receitas.subtract(despesas),
                contaService.saldoTotalDasContas(), porCategoria);
    }
}
