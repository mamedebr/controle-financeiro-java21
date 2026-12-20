package br.com.mamede.financeiro.service;

import br.com.mamede.financeiro.api.dto.CategoriaDtos;
import br.com.mamede.financeiro.domain.Categoria;
import br.com.mamede.financeiro.domain.TipoTransacao;
import br.com.mamede.financeiro.exception.RecursoNaoEncontradoException;
import br.com.mamede.financeiro.exception.RegraNegocioException;
import br.com.mamede.financeiro.repository.CategoriaRepository;
import br.com.mamede.financeiro.repository.OrcamentoRepository;
import br.com.mamede.financeiro.repository.TransacaoRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;
    private final TransacaoRepository transacaoRepository;
    private final OrcamentoRepository orcamentoRepository;

    public CategoriaService(CategoriaRepository categoriaRepository,
                            TransacaoRepository transacaoRepository,
                            OrcamentoRepository orcamentoRepository) {
        this.categoriaRepository = categoriaRepository;
        this.transacaoRepository = transacaoRepository;
        this.orcamentoRepository = orcamentoRepository;
    }

    public List<CategoriaDtos.Response> listar(TipoTransacao tipo) {
        List<Categoria> categorias = tipo == null
                ? categoriaRepository.findAllByOrderByNomeAsc()
                : categoriaRepository.findByTipoOrderByNomeAsc(tipo);
        return categorias.stream().map(CategoriaDtos.Response::de).toList();
    }

    public CategoriaDtos.Response buscar(Long id) {
        return CategoriaDtos.Response.de(buscarEntidade(id));
    }

    @Transactional
    public CategoriaDtos.Response criar(CategoriaDtos.Request request) {
        String nome = request.nome().trim();
        if (categoriaRepository.existsByNomeIgnoreCase(nome)) {
            throw new RegraNegocioException("Já existe uma categoria com o nome: " + nome);
        }
        Categoria categoria = new Categoria(nome, request.tipo(), request.cor(), request.ativaOuPadrao());
        return CategoriaDtos.Response.de(categoriaRepository.save(categoria));
    }

    @Transactional
    public CategoriaDtos.Response atualizar(Long id, CategoriaDtos.Request request) {
        Categoria categoria = buscarEntidade(id);
        String nome = request.nome().trim();
        if (categoriaRepository.existsByNomeIgnoreCaseAndIdNot(nome, id)) {
            throw new RegraNegocioException("Já existe uma categoria com o nome: " + nome);
        }
        categoria.atualizar(nome, request.tipo(), request.cor(), request.ativaOuPadrao());
        return CategoriaDtos.Response.de(categoria);
    }

    @Transactional
    public void excluir(Long id) {
        Categoria categoria = buscarEntidade(id);
        if (transacaoRepository.existsByCategoriaId(id)
                || orcamentoRepository.existsByCategoriaId(id)) {
            throw new RegraNegocioException(
                    "Categoria está em uso e não pode ser excluída. Desative a categoria.");
        }
        categoriaRepository.delete(categoria);
    }

    public Categoria buscarEntidade(Long id) {
        return categoriaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Categoria não encontrada: " + id));
    }
}
