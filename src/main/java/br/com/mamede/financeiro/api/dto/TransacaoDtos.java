package br.com.mamede.financeiro.api.dto;

import br.com.mamede.financeiro.domain.TipoTransacao;
import br.com.mamede.financeiro.domain.Transacao;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

public final class TransacaoDtos {

    private TransacaoDtos() {
    }

    public record Request(
            @NotBlank @Size(max = 200) String descricao,
            @NotNull @DecimalMin(value = "0.01") @Digits(integer = 17, fraction = 2) BigDecimal valor,
            @NotNull TipoTransacao tipo,
            @NotNull LocalDate data,
            Boolean paga,
            @Size(max = 500) String observacao,
            @NotNull Long contaId,
            @NotNull Long categoriaId) {

        public boolean pagaOuPadrao() {
            return paga == null || paga;
        }
    }

    public record Response(Long id, String descricao, BigDecimal valor, TipoTransacao tipo,
                           LocalDate data, boolean paga, String observacao,
                           Long contaId, String contaNome,
                           Long categoriaId, String categoriaNome,
                           Instant criadoEm, Instant atualizadoEm) {

        public static Response de(Transacao transacao) {
            return new Response(
                    transacao.getId(), transacao.getDescricao(), transacao.getValor(),
                    transacao.getTipo(), transacao.getData(), transacao.isPaga(),
                    transacao.getObservacao(),
                    transacao.getConta().getId(), transacao.getConta().getNome(),
                    transacao.getCategoria().getId(), transacao.getCategoria().getNome(),
                    transacao.getCriadoEm(), transacao.getAtualizadoEm());
        }
    }
}
