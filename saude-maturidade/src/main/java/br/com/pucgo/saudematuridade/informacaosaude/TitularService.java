package br.com.pucgo.saudematuridade.informacaosaude;

import br.com.pucgo.saudematuridade.auth.UsuarioAutenticadoService;
import br.com.pucgo.saudematuridade.exception.AcessoNegadoException;
import br.com.pucgo.saudematuridade.exception.RecursoNaoEncontradoException;
import br.com.pucgo.saudematuridade.usuario.PerfilUsuario;
import br.com.pucgo.saudematuridade.usuario.Usuario;
import br.com.pucgo.saudematuridade.usuario.UsuarioRepository;
import br.com.pucgo.saudematuridade.vinculo.VinculoRepository;
import br.com.pucgo.saudematuridade.vinculo.VinculoStatus;
import org.springframework.stereotype.Service;

/**
 * Identifica o titular dos dados, isto é, a pessoa idosa dona das informações
 * de saúde, e verifica se o usuário autenticado pode operar sobre elas.
 * Toda operação de cadastro, consulta, edição ou exclusão começa aqui.
 */
@Service
public class TitularService {

    private final UsuarioAutenticadoService usuarioAutenticadoService;
    private final UsuarioRepository usuarioRepository;
    private final VinculoRepository vinculoRepository;

    public TitularService(UsuarioAutenticadoService usuarioAutenticadoService,
                          UsuarioRepository usuarioRepository,
                          VinculoRepository vinculoRepository) {
        this.usuarioAutenticadoService = usuarioAutenticadoService;
        this.usuarioRepository = usuarioRepository;
        this.vinculoRepository = vinculoRepository;
    }

    /**
     * Rotas próprias (/api/medicamentos, /api/alergias...): o titular é o
     * próprio usuário autenticado, que precisa ter o perfil de pessoa idosa.
     */
    public Usuario titularProprio() {
        Usuario autenticado = usuarioAutenticadoService.getUsuarioAutenticado();

        if (autenticado.getPerfil() != PerfilUsuario.PESSOA_IDOSA) {
            throw new AcessoNegadoException(
                    "Estas rotas são exclusivas da pessoa idosa. O familiar autorizado deve usar "
                            + "/api/familiar/idosos/{idosoId}/...");
        }

        return autenticado;
    }

    /**
     * Rotas do familiar (/api/familiar/idosos/{idosoId}/...): o titular é a
     * pessoa idosa indicada na rota, desde que o familiar autenticado tenha
     * vínculo ativo com ela.
     */
    public Usuario titularVinculado(Long idosoId) {
        Usuario familiar = usuarioAutenticadoService.getUsuarioAutenticado();

        if (familiar.getPerfil() != PerfilUsuario.FAMILIAR_AUTORIZADO) {
            throw new AcessoNegadoException("Apenas familiares autorizados podem acessar esta funcionalidade");
        }

        Usuario idoso = usuarioRepository.findById(idosoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Pessoa idosa não encontrada com id: " + idosoId));

        if (idoso.getPerfil() != PerfilUsuario.PESSOA_IDOSA) {
            throw new AcessoNegadoException("O usuário informado não é uma pessoa idosa");
        }

        boolean temVinculoAtivo = vinculoRepository.existsByIdosoAndFamiliarAndStatus(
                idoso, familiar, VinculoStatus.ATIVO
        );

        if (!temVinculoAtivo) {
            throw new AcessoNegadoException("Você não possui vínculo ativo com esta pessoa idosa");
        }

        return idoso;
    }
}
