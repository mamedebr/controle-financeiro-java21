package br.com.mamede.financeiro.api;

import br.com.mamede.financeiro.api.dto.OrcamentoDtos;
import br.com.mamede.financeiro.service.OrcamentoService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequestMapping("/api/orcamentos")
public class OrcamentoController {

    private final OrcamentoService service;

    public OrcamentoController(OrcamentoService service) {
        this.service = service;
    }

    @GetMapping
    public List<OrcamentoDtos.Response> listar(
            @RequestParam @Min(2000) @Max(2100) int ano,
            @RequestParam @Min(1) @Max(12) int mes) {
        return service.listar(ano, mes);
    }

    @GetMapping("/{id}")
    public OrcamentoDtos.Response buscar(@PathVariable Long id) {
        return service.buscar(id);
    }

    @PostMapping
    public ResponseEntity<OrcamentoDtos.Response> criar(
            @Valid @RequestBody OrcamentoDtos.Request request) {
        OrcamentoDtos.Response criado = service.criar(request);
        return ResponseEntity.created(URI.create("/api/orcamentos/" + criado.id())).body(criado);
    }

    @PutMapping("/{id}")
    public OrcamentoDtos.Response atualizar(@PathVariable Long id,
                                            @Valid @RequestBody OrcamentoDtos.Request request) {
        return service.atualizar(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
