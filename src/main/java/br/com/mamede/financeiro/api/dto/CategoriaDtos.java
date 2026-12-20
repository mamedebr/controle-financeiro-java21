package br.com.mamede.financeiro.api.dto;

import br.com.mamede.financeiro.domain.Categoria;
import br.com.mamede.financeiro.domain.TipoTransacao;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.Instant;

public final class CategoriaDtos {

    private CategoriaDtos() {
    }

    public record Request(
            @NotBlank @Size(max = 100) String nome,
            @NotNull TipoTransacao tipo,
            @Size(max = 20) String cor,
            Boolean ativa) {

        public boolean ativaOuPadrao() {
            return ativa == null || ativa;
        }
    }

    public record Response(Long id, String nome, TipoTransacao tipo, String cor,
                           boolean ativa, Instant criadoEm) {

        public static Response de(Categoria categoria) {
            return new Response(categoria.getId(), categoria.getNome(), categoria.getTipo(),
                    categoria.getCor(), categoria.isAtiva(), categoria.getCriadoEm());
        }
    }
}
