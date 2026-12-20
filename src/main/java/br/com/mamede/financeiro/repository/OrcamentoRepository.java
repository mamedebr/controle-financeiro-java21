package br.com.mamede.financeiro.repository;

import br.com.mamede.financeiro.domain.Orcamento;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrcamentoRepository extends JpaRepository<Orcamento, Long> {
    List<Orcamento> findByAnoAndMesOrderByCategoriaNomeAsc(int ano, int mes);
    boolean existsByCategoriaIdAndAnoAndMes(Long categoriaId, int ano, int mes);
    boolean existsByCategoriaIdAndAnoAndMesAndIdNot(Long categoriaId, int ano, int mes, Long id);
    boolean existsByCategoriaId(Long categoriaId);
}
