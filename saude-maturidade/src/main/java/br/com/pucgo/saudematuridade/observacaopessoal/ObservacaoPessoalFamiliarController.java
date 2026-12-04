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
@RequestMapping("/api/familiar/idosos/{idosoId}/observacoes")
@Tag(name = "Observações pessoais — Familiar autorizado", description = "Gestão das observações pessoais da pessoa idosa vinculada, feita pelo familiar autorizado com vínculo ativo")
public class ObservacaoPessoalFamiliarController {

    private final ObservacaoPessoalService service;
    private final TitularService titularService;

    public ObservacaoPessoalFamiliarController(ObservacaoPessoalService service, TitularService titularService) {
        this.service = service;
        this.titularService = titularService;
    }

    @PostMapping
    @Operation(summary = "Familiar autorizado cadastra uma observação pessoal da pessoa idosa vinculada")
    public ResponseEntity<ObservacaoPessoalResponse> criar(@PathVariable Long idosoId, @Valid @RequestBody ObservacaoPessoalRequest request) {
        ObservacaoPessoalResponse response = service.criar(titularService.titularVinculado(idosoId), request);
        return ResponseEntity.created(URI.create("/api/familiar/idosos/" + idosoId + "/observacoes/" + response.id())).body(response);
    }

    @GetMapping
    @Operation(summary = "Familiar autorizado lista as observações pessoais da pessoa idosa vinculada")
    public ResponseEntity<List<ObservacaoPessoalResponse>> listar(@PathVariable Long idosoId) {
        return ResponseEntity.ok(service.listar(titularService.titularVinculado(idosoId)));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Familiar autorizado busca a observação pessoal da pessoa idosa vinculada pelo id")
    public ResponseEntity<ObservacaoPessoalResponse> buscarPorId(@PathVariable Long idosoId, @PathVariable Long id) {
        return ResponseEntity.ok(service.buscarPorId(titularService.titularVinculado(idosoId), id));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Familiar autorizado edita a observação pessoal da pessoa idosa vinculada")
    public ResponseEntity<ObservacaoPessoalResponse> atualizar(
            @PathVariable Long idosoId,
            @PathVariable Long id,
            @Valid @RequestBody ObservacaoPessoalRequest request
    ) {
        return ResponseEntity.ok(service.atualizar(titularService.titularVinculado(idosoId), id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Familiar autorizado exclui a observação pessoal da pessoa idosa vinculada")
    public ResponseEntity<Void> deletar(@PathVariable Long idosoId, @PathVariable Long id) {
        service.deletar(titularService.titularVinculado(idosoId), id);
        return ResponseEntity.noContent().build();
    }
}
