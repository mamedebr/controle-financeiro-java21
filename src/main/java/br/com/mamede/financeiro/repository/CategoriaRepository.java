package br.com.mamede.financeiro.repository;

import br.com.mamede.financeiro.domain.Categoria;
import br.com.mamede.financeiro.domain.TipoTransacao;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoriaRepository extends JpaRepository<Categoria, Long> {
    List<Categoria> findAllByOrderByNomeAsc();
    List<Categoria> findByTipoOrderByNomeAsc(TipoTransacao tipo);
    boolean existsByNomeIgnoreCase(String nome);
    boolean existsByNomeIgnoreCaseAndIdNot(String nome, Long id);
}
