package br.com.mamede.financeiro.api;

import br.com.mamede.financeiro.api.dto.CategoriaDtos;
import br.com.mamede.financeiro.domain.TipoTransacao;
import br.com.mamede.financeiro.service.CategoriaService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/categorias")
public class CategoriaController {

    private final CategoriaService service;

    public CategoriaController(CategoriaService service) {
        this.service = service;
    }

    @GetMapping
    public List<CategoriaDtos.Response> listar(@RequestParam(required = false) TipoTransacao tipo) {
        return service.listar(tipo);
    }

    @GetMapping("/{id}")
    public CategoriaDtos.Response buscar(@PathVariable Long id) {
        return service.buscar(id);
    }

    @PostMapping
    public ResponseEntity<CategoriaDtos.Response> criar(
            @Valid @RequestBody CategoriaDtos.Request request) {
        CategoriaDtos.Response criada = service.criar(request);
        return ResponseEntity.created(URI.create("/api/categorias/" + criada.id())).body(criada);
    }

    @PutMapping("/{id}")
    public CategoriaDtos.Response atualizar(@PathVariable Long id,
                                            @Valid @RequestBody CategoriaDtos.Request request) {
        return service.atualizar(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
