package br.com.pucgo.saudematuridade.medicamento;

import br.com.pucgo.saudematuridade.informacaosaude.TitularService;
import br.com.pucgo.saudematuridade.medicamento.dto.MedicamentoRequest;
import br.com.pucgo.saudematuridade.medicamento.dto.MedicamentoResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/medicamentos")
@Tag(name = "Medicamentos — Pessoa idosa", description = "Gestão dos medicamentos pela própria pessoa idosa")
public class MedicamentoController {

    private final MedicamentoService service;
    private final TitularService titularService;

    public MedicamentoController(MedicamentoService service, TitularService titularService) {
        this.service = service;
        this.titularService = titularService;
    }

    @PostMapping
    @Operation(summary = "Pessoa idosa cadastra um medicamento")
    public ResponseEntity<MedicamentoResponse> criar(@Valid @RequestBody MedicamentoRequest request) {
        MedicamentoResponse response = service.criar(titularService.titularProprio(), request);
        return ResponseEntity.created(URI.create("/api/medicamentos/" + response.id())).body(response);
    }

    @GetMapping
    @Operation(summary = "Pessoa idosa lista os medicamentos")
    public ResponseEntity<List<MedicamentoResponse>> listar() {
        return ResponseEntity.ok(service.listar(titularService.titularProprio()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Pessoa idosa busca o medicamento pelo id")
    public ResponseEntity<MedicamentoResponse> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(service.buscarPorId(titularService.titularProprio(), id));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Pessoa idosa edita o medicamento")
    public ResponseEntity<MedicamentoResponse> atualizar(
            @PathVariable Long id,
            @Valid @RequestBody MedicamentoRequest request
    ) {
        return ResponseEntity.ok(service.atualizar(titularService.titularProprio(), id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Pessoa idosa exclui o medicamento")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        service.deletar(titularService.titularProprio(), id);
        return ResponseEntity.noContent().build();
    }
}
