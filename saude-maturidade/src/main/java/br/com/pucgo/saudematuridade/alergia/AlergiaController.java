package br.com.pucgo.saudematuridade.alergia;

import br.com.pucgo.saudematuridade.alergia.dto.AlergiaRequest;
import br.com.pucgo.saudematuridade.alergia.dto.AlergiaResponse;
import br.com.pucgo.saudematuridade.informacaosaude.TitularService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/alergias")
@Tag(name = "Alergias — Pessoa idosa", description = "Gestão das alergias pela própria pessoa idosa")
public class AlergiaController {

    private final AlergiaService service;
    private final TitularService titularService;

    public AlergiaController(AlergiaService service, TitularService titularService) {
        this.service = service;
        this.titularService = titularService;
    }

    @PostMapping
    @Operation(summary = "Pessoa idosa cadastra uma alergia")
    public ResponseEntity<AlergiaResponse> criar(@Valid @RequestBody AlergiaRequest request) {
        AlergiaResponse response = service.criar(titularService.titularProprio(), request);
        return ResponseEntity.created(URI.create("/api/alergias/" + response.id())).body(response);
    }

    @GetMapping
    @Operation(summary = "Pessoa idosa lista as alergias")
    public ResponseEntity<List<AlergiaResponse>> listar() {
        return ResponseEntity.ok(service.listar(titularService.titularProprio()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Pessoa idosa busca a alergia pelo id")
    public ResponseEntity<AlergiaResponse> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(service.buscarPorId(titularService.titularProprio(), id));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Pessoa idosa edita a alergia")
    public ResponseEntity<AlergiaResponse> atualizar(
            @PathVariable Long id,
            @Valid @RequestBody AlergiaRequest request
    ) {
        return ResponseEntity.ok(service.atualizar(titularService.titularProprio(), id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Pessoa idosa exclui a alergia")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        service.deletar(titularService.titularProprio(), id);
        return ResponseEntity.noContent().build();
    }
}
