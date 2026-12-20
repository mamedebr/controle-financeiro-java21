package br.com.mamede.financeiro.api;

import br.com.mamede.financeiro.api.dto.ContaDtos;
import br.com.mamede.financeiro.service.ContaService;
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
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/contas")
public class ContaController {

    private final ContaService service;

    public ContaController(ContaService service) {
        this.service = service;
    }

    @GetMapping
    public List<ContaDtos.Response> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    public ContaDtos.Response buscar(@PathVariable Long id) {
        return service.buscar(id);
    }

    @PostMapping
    public ResponseEntity<ContaDtos.Response> criar(@Valid @RequestBody ContaDtos.Request request) {
        ContaDtos.Response criada = service.criar(request);
        return ResponseEntity.created(URI.create("/api/contas/" + criada.id())).body(criada);
    }

    @PutMapping("/{id}")
    public ContaDtos.Response atualizar(@PathVariable Long id,
                                        @Valid @RequestBody ContaDtos.Request request) {
        return service.atualizar(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
