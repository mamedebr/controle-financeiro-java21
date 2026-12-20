package br.com.mamede.financeiro.api.dto;

import br.com.mamede.financeiro.domain.TipoTransacao;
import java.math.BigDecimal;
import java.util.List;

public final class DashboardDtos {

    private DashboardDtos() {
    }

    public record Resumo(int ano, int mes, BigDecimal totalReceitas, BigDecimal totalDespesas,
                         BigDecimal saldoDoMes, BigDecimal saldoDasContas,
                         List<TotalPorCategoria> porCategoria) {
    }

    public record TotalPorCategoria(String categoria, TipoTransacao tipo, BigDecimal total) {
    }
}
