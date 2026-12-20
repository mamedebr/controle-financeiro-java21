package br.com.mamede.financeiro.service;

import br.com.mamede.financeiro.api.dto.ContaDtos;
import br.com.mamede.financeiro.domain.Conta;
import br.com.mamede.financeiro.domain.TipoTransacao;
import br.com.mamede.financeiro.exception.RecursoNaoEncontradoException;
import br.com.mamede.financeiro.exception.RegraNegocioException;
import br.com.mamede.financeiro.repository.ContaRepository;
import br.com.mamede.financeiro.repository.TransacaoRepository;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class ContaService {

    private final ContaRepository contaRepository;
    private final TransacaoRepository transacaoRepository;

    public ContaService(ContaRepository contaRepository, TransacaoRepository transacaoRepository) {
        this.contaRepository = contaRepository;
        this.transacaoRepository = transacaoRepository;
    }

    public List<ContaDtos.Response> listar() {
        return contaRepository.findAllByOrderByNomeAsc().stream()
                .map(conta -> ContaDtos.Response.de(conta, saldoAtual(conta)))
                .toList();
    }

    public ContaDtos.Response buscar(Long id) {
        Conta conta = buscarEntidade(id);
        return ContaDtos.Response.de(conta, saldoAtual(conta));
    }

    @Transactional
    public ContaDtos.Response criar(ContaDtos.Request request) {
        Conta conta = new Conta(request.nome().trim(), request.tipo(),
                request.saldoInicial(), request.ativaOuPadrao());
        conta = contaRepository.save(conta);
        return ContaDtos.Response.de(conta, saldoAtual(conta));
    }

    @Transactional
    public ContaDtos.Response atualizar(Long id, ContaDtos.Request request) {
        Conta conta = buscarEntidade(id);
        conta.atualizar(request.nome().trim(), request.tipo(),
                request.saldoInicial(), request.ativaOuPadrao());
        return ContaDtos.Response.de(conta, saldoAtual(conta));
    }

    @Transactional
    public void excluir(Long id) {
        Conta conta = buscarEntidade(id);
        if (transacaoRepository.existsByContaId(id)) {
            throw new RegraNegocioException(
                    "Conta possui transações e não pode ser excluída. Desative a conta.");
        }
        contaRepository.delete(conta);
    }

    public Conta buscarEntidade(Long id) {
        return contaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Conta não encontrada: " + id));
    }

    public BigDecimal saldoAtual(Conta conta) {
        BigDecimal receitas = transacaoRepository.somarPorContaETipo(conta.getId(), TipoTransacao.RECEITA);
        BigDecimal despesas = transacaoRepository.somarPorContaETipo(conta.getId(), TipoTransacao.DESPESA);
        return conta.getSaldoInicial().add(receitas).subtract(despesas);
    }

    public BigDecimal saldoTotalDasContas() {
        return contaRepository.findAll().stream()
                .map(this::saldoAtual)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
