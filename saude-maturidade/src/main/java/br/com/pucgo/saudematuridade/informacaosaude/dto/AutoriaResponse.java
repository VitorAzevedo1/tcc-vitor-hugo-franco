package br.com.pucgo.saudematuridade.informacaosaude.dto;

import br.com.pucgo.saudematuridade.informacaosaude.InformacaoSaude;
import br.com.pucgo.saudematuridade.usuario.Usuario;

import java.time.LocalDateTime;

/**
 * Autoria de uma informação de saúde: quem cadastrou, quem alterou por último
 * e quando. Os campos ficam nulos nos registros criados antes da autoria existir.
 */
public record AutoriaResponse(
        Long criadoPorId,
        String criadoPorNome,
        LocalDateTime criadoEm,
        Long atualizadoPorId,
        String atualizadoPorNome,
        LocalDateTime atualizadoEm
) {

    public static AutoriaResponse fromEntity(InformacaoSaude informacao) {
        Usuario criadoPor = informacao.getCriadoPor();
        Usuario atualizadoPor = informacao.getAtualizadoPor();
        return new AutoriaResponse(
                criadoPor != null ? criadoPor.getId() : null,
                criadoPor != null ? criadoPor.getNome() : null,
                informacao.getCriadoEm(),
                atualizadoPor != null ? atualizadoPor.getId() : null,
                atualizadoPor != null ? atualizadoPor.getNome() : null,
                informacao.getAtualizadoEm()
        );
    }
}
