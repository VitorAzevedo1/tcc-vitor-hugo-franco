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
@RequestMapping("/api/contatos-medicos")
@Tag(name = "Contatos médicos — Pessoa idosa", description = "Gestão dos contatos médicos pela própria pessoa idosa")
public class ContatoMedicoController {

    private final ContatoMedicoService service;
    private final TitularService titularService;

    public ContatoMedicoController(ContatoMedicoService service, TitularService titularService) {
        this.service = service;
        this.titularService = titularService;
    }

    @PostMapping
    @Operation(summary = "Pessoa idosa cadastra um contato médico")
    public ResponseEntity<ContatoMedicoResponse> criar(@Valid @RequestBody ContatoMedicoRequest request) {
        ContatoMedicoResponse response = service.criar(titularService.titularProprio(), request);
        return ResponseEntity.created(URI.create("/api/contatos-medicos/" + response.id())).body(response);
    }

    @GetMapping
    @Operation(summary = "Pessoa idosa lista os contatos médicos")
    public ResponseEntity<List<ContatoMedicoResponse>> listar() {
        return ResponseEntity.ok(service.listar(titularService.titularProprio()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Pessoa idosa busca o contato médico pelo id")
    public ResponseEntity<ContatoMedicoResponse> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(service.buscarPorId(titularService.titularProprio(), id));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Pessoa idosa edita o contato médico")
    public ResponseEntity<ContatoMedicoResponse> atualizar(
            @PathVariable Long id,
            @Valid @RequestBody ContatoMedicoRequest request
    ) {
        return ResponseEntity.ok(service.atualizar(titularService.titularProprio(), id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Pessoa idosa exclui o contato médico")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        service.deletar(titularService.titularProprio(), id);
        return ResponseEntity.noContent().build();
    }
}
