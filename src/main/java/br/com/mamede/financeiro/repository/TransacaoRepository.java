package br.com.mamede.financeiro.repository;

import br.com.mamede.financeiro.domain.TipoTransacao;
import br.com.mamede.financeiro.domain.Transacao;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TransacaoRepository
        extends JpaRepository<Transacao, Long>, JpaSpecificationExecutor<Transacao> {

    boolean existsByContaId(Long contaId);
    boolean existsByCategoriaId(Long categoriaId);

    @Query("""
            SELECT COALESCE(SUM(t.valor), 0) FROM Transacao t
            WHERE t.conta.id = :contaId AND t.tipo = :tipo AND t.paga = TRUE
            """)
    BigDecimal somarPorContaETipo(@Param("contaId") Long contaId,
                                  @Param("tipo") TipoTransacao tipo);

    @Query("""
            SELECT COALESCE(SUM(t.valor), 0) FROM Transacao t
            WHERE t.tipo = :tipo AND t.paga = TRUE
              AND t.data >= :inicio AND t.data < :fimExclusivo
            """)
    BigDecimal somarPorTipoEPeriodo(@Param("tipo") TipoTransacao tipo,
                                    @Param("inicio") LocalDate inicio,
                                    @Param("fimExclusivo") LocalDate fimExclusivo);

    @Query("""
            SELECT COALESCE(SUM(t.valor), 0) FROM Transacao t
            WHERE t.categoria.id = :categoriaId AND t.tipo = :tipo AND t.paga = TRUE
              AND t.data >= :inicio AND t.data < :fimExclusivo
            """)
    BigDecimal somarPorCategoriaTipoEPeriodo(@Param("categoriaId") Long categoriaId,
                                             @Param("tipo") TipoTransacao tipo,
                                             @Param("inicio") LocalDate inicio,
                                             @Param("fimExclusivo") LocalDate fimExclusivo);

    @Query("""
            SELECT t.categoria.nome, t.tipo, COALESCE(SUM(t.valor), 0) FROM Transacao t
            WHERE t.paga = TRUE AND t.data >= :inicio AND t.data < :fimExclusivo
            GROUP BY t.categoria.nome, t.tipo
            ORDER BY t.tipo, SUM(t.valor) DESC
            """)
    List<Object[]> somarPorCategoriaEPeriodo(@Param("inicio") LocalDate inicio,
                                             @Param("fimExclusivo") LocalDate fimExclusivo);
}
