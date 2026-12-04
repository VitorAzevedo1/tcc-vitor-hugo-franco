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
@RequestMapping("/api/familiar/idosos/{idosoId}/consultas")
@Tag(name = "Consultas — Familiar autorizado", description = "Gestão das consultas da pessoa idosa vinculada, feita pelo familiar autorizado com vínculo ativo")
public class ConsultaFamiliarController {

    private final ConsultaService service;
    private final TitularService titularService;

    public ConsultaFamiliarController(ConsultaService service, TitularService titularService) {
        this.service = service;
        this.titularService = titularService;
    }

    @PostMapping
    @Operation(summary = "Familiar autorizado cadastra uma consulta da pessoa idosa vinculada")
    public ResponseEntity<ConsultaResponse> criar(@PathVariable Long idosoId, @Valid @RequestBody ConsultaRequest request) {
        ConsultaResponse response = service.criar(titularService.titularVinculado(idosoId), request);
        return ResponseEntity.created(URI.create("/api/familiar/idosos/" + idosoId + "/consultas/" + response.id())).body(response);
    }

    @GetMapping
    @Operation(summary = "Familiar autorizado lista as consultas da pessoa idosa vinculada")
    public ResponseEntity<List<ConsultaResponse>> listar(@PathVariable Long idosoId) {
        return ResponseEntity.ok(service.listar(titularService.titularVinculado(idosoId)));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Familiar autorizado busca a consulta da pessoa idosa vinculada pelo id")
    public ResponseEntity<ConsultaResponse> buscarPorId(@PathVariable Long idosoId, @PathVariable Long id) {
        return ResponseEntity.ok(service.buscarPorId(titularService.titularVinculado(idosoId), id));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Familiar autorizado edita a consulta da pessoa idosa vinculada")
    public ResponseEntity<ConsultaResponse> atualizar(
            @PathVariable Long idosoId,
            @PathVariable Long id,
            @Valid @RequestBody ConsultaRequest request
    ) {
        return ResponseEntity.ok(service.atualizar(titularService.titularVinculado(idosoId), id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Familiar autorizado exclui a consulta da pessoa idosa vinculada")
    public ResponseEntity<Void> deletar(@PathVariable Long idosoId, @PathVariable Long id) {
        service.deletar(titularService.titularVinculado(idosoId), id);
        return ResponseEntity.noContent().build();
    }
}
