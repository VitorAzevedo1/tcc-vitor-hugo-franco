package br.com.pucgo.saudematuridade.observacaopessoal;

import br.com.pucgo.saudematuridade.informacaosaude.TitularService;
import br.com.pucgo.saudematuridade.observacaopessoal.dto.ObservacaoPessoalRequest;
import br.com.pucgo.saudematuridade.observacaopessoal.dto.ObservacaoPessoalResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/observacoes")
@Tag(name = "Observações pessoais — Pessoa idosa", description = "Gestão das observações pessoais pela própria pessoa idosa")
public class ObservacaoPessoalController {

    private final ObservacaoPessoalService service;
    private final TitularService titularService;

    public ObservacaoPessoalController(ObservacaoPessoalService service, TitularService titularService) {
        this.service = service;
        this.titularService = titularService;
    }

    @PostMapping
    @Operation(summary = "Pessoa idosa cadastra uma observação pessoal")
    public ResponseEntity<ObservacaoPessoalResponse> criar(@Valid @RequestBody ObservacaoPessoalRequest request) {
        ObservacaoPessoalResponse response = service.criar(titularService.titularProprio(), request);
        return ResponseEntity.created(URI.create("/api/observacoes/" + response.id())).body(response);
    }

    @GetMapping
    @Operation(summary = "Pessoa idosa lista as observações pessoais")
    public ResponseEntity<List<ObservacaoPessoalResponse>> listar() {
        return ResponseEntity.ok(service.listar(titularService.titularProprio()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Pessoa idosa busca a observação pessoal pelo id")
    public ResponseEntity<ObservacaoPessoalResponse> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(service.buscarPorId(titularService.titularProprio(), id));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Pessoa idosa edita a observação pessoal")
    public ResponseEntity<ObservacaoPessoalResponse> atualizar(
            @PathVariable Long id,
            @Valid @RequestBody ObservacaoPessoalRequest request
    ) {
        return ResponseEntity.ok(service.atualizar(titularService.titularProprio(), id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Pessoa idosa exclui a observação pessoal")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        service.deletar(titularService.titularProprio(), id);
        return ResponseEntity.noContent().build();
    }
}
