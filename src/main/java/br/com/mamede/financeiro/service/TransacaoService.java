package br.com.mamede.financeiro.service;

import br.com.mamede.financeiro.api.dto.TransacaoDtos;
import br.com.mamede.financeiro.domain.Categoria;
import br.com.mamede.financeiro.domain.Conta;
import br.com.mamede.financeiro.domain.TipoTransacao;
import br.com.mamede.financeiro.domain.Transacao;
import br.com.mamede.financeiro.exception.RecursoNaoEncontradoException;
import br.com.mamede.financeiro.exception.RegraNegocioException;
import br.com.mamede.financeiro.repository.TransacaoRepository;
import jakarta.persistence.criteria.Predicate;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class TransacaoService {

    private final TransacaoRepository transacaoRepository;
    private final ContaService contaService;
    private final CategoriaService categoriaService;

    public TransacaoService(TransacaoRepository transacaoRepository,
                            ContaService contaService,
                            CategoriaService categoriaService) {
        this.transacaoRepository = transacaoRepository;
        this.contaService = contaService;
        this.categoriaService = categoriaService;
    }

    public Page<TransacaoDtos.Response> listar(LocalDate inicio, LocalDate fim, TipoTransacao tipo,
                                               Long contaId, Long categoriaId, Boolean paga,
                                               Pageable pageable) {
        Specification<Transacao> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (inicio != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("data"), inicio));
            }
            if (fim != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("data"), fim));
            }
            if (tipo != null) {
                predicates.add(cb.equal(root.get("tipo"), tipo));
            }
            if (contaId != null) {
                predicates.add(cb.equal(root.get("conta").get("id"), contaId));
            }
            if (categoriaId != null) {
                predicates.add(cb.equal(root.get("categoria").get("id"), categoriaId));
            }
            if (paga != null) {
                predicates.add(cb.equal(root.get("paga"), paga));
            }
            return cb.and(predicates.toArray(Predicate[]::new));
        };
        return transacaoRepository.findAll(spec, pageable).map(TransacaoDtos.Response::de);
    }

    public TransacaoDtos.Response buscar(Long id) {
        return TransacaoDtos.Response.de(buscarEntidade(id));
    }

    @Transactional
    public TransacaoDtos.Response criar(TransacaoDtos.Request request) {
        Conta conta = contaService.buscarEntidade(request.contaId());
        Categoria categoria = categoriaService.buscarEntidade(request.categoriaId());
        validar(request, conta, categoria);
        Transacao transacao = new Transacao(
                request.descricao().trim(), request.valor(), request.tipo(), request.data(),
                request.pagaOuPadrao(), request.observacao(), conta, categoria);
        return TransacaoDtos.Response.de(transacaoRepository.save(transacao));
    }

    @Transactional
    public TransacaoDtos.Response atualizar(Long id, TransacaoDtos.Request request) {
        Transacao transacao = buscarEntidade(id);
        Conta conta = contaService.buscarEntidade(request.contaId());
        Categoria categoria = categoriaService.buscarEntidade(request.categoriaId());
        validar(request, conta, categoria);
        transacao.atualizar(
                request.descricao().trim(), request.valor(), request.tipo(), request.data(),
                request.pagaOuPadrao(), request.observacao(), conta, categoria);
        return TransacaoDtos.Response.de(transacao);
    }

    @Transactional
    public void excluir(Long id) {
        transacaoRepository.delete(buscarEntidade(id));
    }

    private void validar(TransacaoDtos.Request request, Conta conta, Categoria categoria) {
        if (!conta.isAtiva()) {
            throw new RegraNegocioException("Conta inativa não aceita novas transações.");
        }
        if (!categoria.isAtiva()) {
            throw new RegraNegocioException("Categoria inativa não aceita novas transações.");
        }
        if (categoria.getTipo() != request.tipo()) {
            throw new RegraNegocioException(
                    "Categoria " + categoria.getNome() + " é do tipo " + categoria.getTipo()
                            + " e não aceita transação do tipo " + request.tipo() + ".");
        }
    }

    private Transacao buscarEntidade(Long id) {
        return transacaoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Transação não encontrada: " + id));
    }
}
