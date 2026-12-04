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
@RequestMapping("/api/familiar/idosos/{idosoId}/medicamentos")
@Tag(name = "Medicamentos — Familiar autorizado", description = "Gestão dos medicamentos da pessoa idosa vinculada, feita pelo familiar autorizado com vínculo ativo")
public class MedicamentoFamiliarController {

    private final MedicamentoService service;
    private final TitularService titularService;

    public MedicamentoFamiliarController(MedicamentoService service, TitularService titularService) {
        this.service = service;
        this.titularService = titularService;
    }

    @PostMapping
    @Operation(summary = "Familiar autorizado cadastra um medicamento da pessoa idosa vinculada")
    public ResponseEntity<MedicamentoResponse> criar(@PathVariable Long idosoId, @Valid @RequestBody MedicamentoRequest request) {
        MedicamentoResponse response = service.criar(titularService.titularVinculado(idosoId), request);
        return ResponseEntity.created(URI.create("/api/familiar/idosos/" + idosoId + "/medicamentos/" + response.id())).body(response);
    }

    @GetMapping
    @Operation(summary = "Familiar autorizado lista os medicamentos da pessoa idosa vinculada")
    public ResponseEntity<List<MedicamentoResponse>> listar(@PathVariable Long idosoId) {
        return ResponseEntity.ok(service.listar(titularService.titularVinculado(idosoId)));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Familiar autorizado busca o medicamento da pessoa idosa vinculada pelo id")
    public ResponseEntity<MedicamentoResponse> buscarPorId(@PathVariable Long idosoId, @PathVariable Long id) {
        return ResponseEntity.ok(service.buscarPorId(titularService.titularVinculado(idosoId), id));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Familiar autorizado edita o medicamento da pessoa idosa vinculada")
    public ResponseEntity<MedicamentoResponse> atualizar(
            @PathVariable Long idosoId,
            @PathVariable Long id,
            @Valid @RequestBody MedicamentoRequest request
    ) {
        return ResponseEntity.ok(service.atualizar(titularService.titularVinculado(idosoId), id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Familiar autorizado exclui o medicamento da pessoa idosa vinculada")
    public ResponseEntity<Void> deletar(@PathVariable Long idosoId, @PathVariable Long id) {
        service.deletar(titularService.titularVinculado(idosoId), id);
        return ResponseEntity.noContent().build();
    }
}
