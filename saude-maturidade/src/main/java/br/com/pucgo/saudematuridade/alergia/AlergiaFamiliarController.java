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
@RequestMapping("/api/familiar/idosos/{idosoId}/alergias")
@Tag(name = "Alergias — Familiar autorizado", description = "Gestão das alergias da pessoa idosa vinculada, feita pelo familiar autorizado com vínculo ativo")
public class AlergiaFamiliarController {

    private final AlergiaService service;
    private final TitularService titularService;

    public AlergiaFamiliarController(AlergiaService service, TitularService titularService) {
        this.service = service;
        this.titularService = titularService;
    }

    @PostMapping
    @Operation(summary = "Familiar autorizado cadastra uma alergia da pessoa idosa vinculada")
    public ResponseEntity<AlergiaResponse> criar(@PathVariable Long idosoId, @Valid @RequestBody AlergiaRequest request) {
        AlergiaResponse response = service.criar(titularService.titularVinculado(idosoId), request);
        return ResponseEntity.created(URI.create("/api/familiar/idosos/" + idosoId + "/alergias/" + response.id())).body(response);
    }

    @GetMapping
    @Operation(summary = "Familiar autorizado lista as alergias da pessoa idosa vinculada")
    public ResponseEntity<List<AlergiaResponse>> listar(@PathVariable Long idosoId) {
        return ResponseEntity.ok(service.listar(titularService.titularVinculado(idosoId)));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Familiar autorizado busca a alergia da pessoa idosa vinculada pelo id")
    public ResponseEntity<AlergiaResponse> buscarPorId(@PathVariable Long idosoId, @PathVariable Long id) {
        return ResponseEntity.ok(service.buscarPorId(titularService.titularVinculado(idosoId), id));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Familiar autorizado edita a alergia da pessoa idosa vinculada")
    public ResponseEntity<AlergiaResponse> atualizar(
            @PathVariable Long idosoId,
            @PathVariable Long id,
            @Valid @RequestBody AlergiaRequest request
    ) {
        return ResponseEntity.ok(service.atualizar(titularService.titularVinculado(idosoId), id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Familiar autorizado exclui a alergia da pessoa idosa vinculada")
    public ResponseEntity<Void> deletar(@PathVariable Long idosoId, @PathVariable Long id) {
        service.deletar(titularService.titularVinculado(idosoId), id);
        return ResponseEntity.noContent().build();
    }
}
