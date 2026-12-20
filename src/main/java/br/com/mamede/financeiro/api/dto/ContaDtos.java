package br.com.mamede.financeiro.api.dto;

import br.com.mamede.financeiro.domain.Conta;
import br.com.mamede.financeiro.domain.TipoConta;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.Instant;

public final class ContaDtos {

    private ContaDtos() {
    }

    public record Request(
            @NotBlank @Size(max = 100) String nome,
            @NotNull TipoConta tipo,
            @NotNull BigDecimal saldoInicial,
            Boolean ativa) {

        public boolean ativaOuPadrao() {
            return ativa == null || ativa;
        }
    }

    public record Response(Long id, String nome, TipoConta tipo, BigDecimal saldoInicial,
                           BigDecimal saldoAtual, boolean ativa, Instant criadoEm) {

        public static Response de(Conta conta, BigDecimal saldoAtual) {
            return new Response(conta.getId(), conta.getNome(), conta.getTipo(),
                    conta.getSaldoInicial(), saldoAtual, conta.isAtiva(), conta.getCriadoEm());
        }
    }
}
