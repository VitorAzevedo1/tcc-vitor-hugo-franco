package br.com.pucgo.saudematuridade.consulta;

import br.com.pucgo.saudematuridade.consulta.dto.ConsultaRequest;
import br.com.pucgo.saudematuridade.consulta.dto.ConsultaResponse;
import br.com.pucgo.saudematuridade.informacaosaude.TitularService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/consultas")
@Tag(name = "Consultas — Pessoa idosa", description = "Gestão das consultas pela própria pessoa idosa")
public class ConsultaController {

    private final ConsultaService service;
    private final TitularService titularService;

    public ConsultaController(ConsultaService service, TitularService titularService) {
        this.service = service;
        this.titularService = titularService;
    }

    @PostMapping
    @Operation(summary = "Pessoa idosa cadastra uma consulta")
    public ResponseEntity<ConsultaResponse> criar(@Valid @RequestBody ConsultaRequest request) {
        ConsultaResponse response = service.criar(titularService.titularProprio(), request);
        return ResponseEntity.created(URI.create("/api/consultas/" + response.id())).body(response);
    }

    @GetMapping
    @Operation(summary = "Pessoa idosa lista as consultas")
    public ResponseEntity<List<ConsultaResponse>> listar() {
        return ResponseEntity.ok(service.listar(titularService.titularProprio()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Pessoa idosa busca a consulta pelo id")
    public ResponseEntity<ConsultaResponse> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(service.buscarPorId(titularService.titularProprio(), id));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Pessoa idosa edita a consulta")
    public ResponseEntity<ConsultaResponse> atualizar(
            @PathVariable Long id,
            @Valid @RequestBody ConsultaRequest request
    ) {
        return ResponseEntity.ok(service.atualizar(titularService.titularProprio(), id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Pessoa idosa exclui a consulta")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        service.deletar(titularService.titularProprio(), id);
        return ResponseEntity.noContent().build();
    }
}
