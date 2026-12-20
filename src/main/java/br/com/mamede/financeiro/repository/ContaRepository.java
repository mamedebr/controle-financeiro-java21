package br.com.mamede.financeiro.repository;

import br.com.mamede.financeiro.domain.Conta;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ContaRepository extends JpaRepository<Conta, Long> {
    List<Conta> findAllByOrderByNomeAsc();
}
