package br.com.mamede.financeiro.api.dto;

import br.com.mamede.financeiro.domain.Orcamento;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.math.RoundingMode;

public final class OrcamentoDtos {

    private OrcamentoDtos() {
    }

    public record Request(
            @NotNull Long categoriaId,
            @Min(2000) @Max(2100) int ano,
            @Min(1) @Max(12) int mes,
            @NotNull @DecimalMin(value = "0.01") BigDecimal limite) {
    }

    public record Response(Long id, Long categoriaId, String categoriaNome, int ano, int mes,
                           BigDecimal limite, BigDecimal gasto, BigDecimal restante,
                           BigDecimal percentualUtilizado, boolean estourou) {

        public static Response de(Orcamento orcamento, BigDecimal gasto) {
            BigDecimal percentual = gasto.multiply(BigDecimal.valueOf(100))
                    .divide(orcamento.getLimite(), 2, RoundingMode.HALF_UP);
            return new Response(
                    orcamento.getId(), orcamento.getCategoria().getId(),
                    orcamento.getCategoria().getNome(), orcamento.getAno(), orcamento.getMes(),
                    orcamento.getLimite(), gasto, orcamento.getLimite().subtract(gasto),
                    percentual, gasto.compareTo(orcamento.getLimite()) > 0);
        }
    }
}
