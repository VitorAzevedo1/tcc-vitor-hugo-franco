package br.com.pucgo.saudematuridade.contatomedico;

import br.com.pucgo.saudematuridade.contatomedico.dto.ContatoMedicoRequest;
import br.com.pucgo.saudematuridade.contatomedico.dto.ContatoMedicoResponse;
import br.com.pucgo.saudematuridade.informacaosaude.TitularService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/familiar/idosos/{idosoId}/contatos-medicos")
@Tag(name = "Contatos médicos — Familiar autorizado", description = "Gestão dos contatos médicos da pessoa idosa vinculada, feita pelo familiar autorizado com vínculo ativo")
public class ContatoMedicoFamiliarController {

    private final ContatoMedicoService service;
    private final TitularService titularService;

    public ContatoMedicoFamiliarController(ContatoMedicoService service, TitularService titularService) {
        this.service = service;
        this.titularService = titularService;
    }

    @PostMapping
    @Operation(summary = "Familiar autorizado cadastra um contato médico da pessoa idosa vinculada")
    public ResponseEntity<ContatoMedicoResponse> criar(@PathVariable Long idosoId, @Valid @RequestBody ContatoMedicoRequest request) {
        ContatoMedicoResponse response = service.criar(titularService.titularVinculado(idosoId), request);
        return ResponseEntity.created(URI.create("/api/familiar/idosos/" + idosoId + "/contatos-medicos/" + response.id())).body(response);
    }

    @GetMapping
    @Operation(summary = "Familiar autorizado lista os contatos médicos da pessoa idosa vinculada")
    public ResponseEntity<List<ContatoMedicoResponse>> listar(@PathVariable Long idosoId) {
        return ResponseEntity.ok(service.listar(titularService.titularVinculado(idosoId)));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Familiar autorizado busca o contato médico da pessoa idosa vinculada pelo id")
    public ResponseEntity<ContatoMedicoResponse> buscarPorId(@PathVariable Long idosoId, @PathVariable Long id) {
        return ResponseEntity.ok(service.buscarPorId(titularService.titularVinculado(idosoId), id));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Familiar autorizado edita o contato médico da pessoa idosa vinculada")
    public ResponseEntity<ContatoMedicoResponse> atualizar(
            @PathVariable Long idosoId,
            @PathVariable Long id,
            @Valid @RequestBody ContatoMedicoRequest request
    ) {
        return ResponseEntity.ok(service.atualizar(titularService.titularVinculado(idosoId), id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Familiar autorizado exclui o contato médico da pessoa idosa vinculada")
    public ResponseEntity<Void> deletar(@PathVariable Long idosoId, @PathVariable Long id) {
        service.deletar(titularService.titularVinculado(idosoId), id);
        return ResponseEntity.noContent().build();
    }
}
