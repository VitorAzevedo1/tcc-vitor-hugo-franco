package br.com.pucgo.saudematuridade.alergia;

import br.com.pucgo.saudematuridade.alergia.dto.AlergiaRequest;
import br.com.pucgo.saudematuridade.alergia.dto.AlergiaResponse;
import br.com.pucgo.saudematuridade.auth.UsuarioAutenticadoService;
import br.com.pucgo.saudematuridade.exception.RecursoNaoEncontradoException;
import br.com.pucgo.saudematuridade.usuario.Usuario;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Regras das alergias. Todos os métodos recebem o titular dos dados, isto é, a
 * pessoa idosa a quem as informações pertencem. Quem resolve o titular é o
 * controller, por meio do TitularService: na rota própria, o titular é a pessoa
 * idosa autenticada; na rota do familiar, é a pessoa idosa vinculada. O autor da
 * operação é sempre o usuário autenticado e fica registrado na autoria.
 */
@Service
public class AlergiaService {

    private final AlergiaRepository repository;
    private final UsuarioAutenticadoService usuarioAutenticadoService;

    public AlergiaService(AlergiaRepository repository,
                          UsuarioAutenticadoService usuarioAutenticadoService) {
        this.repository = repository;
        this.usuarioAutenticadoService = usuarioAutenticadoService;
    }

    @Transactional
    public AlergiaResponse criar(Usuario titular, AlergiaRequest request) {
        Usuario autor = usuarioAutenticadoService.getUsuarioAutenticado();

        Alergia alergia = new Alergia();
        alergia.setUsuario(titular);
        alergia.setSubstancia(request.substancia());
        alergia.setTipo(request.tipo());
        alergia.setGravidade(request.gravidade());
        alergia.setReacao(request.reacao());
        alergia.setDataDescoberta(request.dataDescoberta());
        alergia.setObservacoes(request.observacoes());
        alergia.registrarCriacao(autor);

        Alergia salva = repository.save(alergia);
        return AlergiaResponse.fromEntity(salva);
    }

    @Transactional(readOnly = true)
    public List<AlergiaResponse> listar(Usuario titular) {
        return repository.findAllByUsuario(titular).stream()
                .map(AlergiaResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public AlergiaResponse buscarPorId(Usuario titular, Long id) {
        Alergia alergia = buscarEntidadeDoTitular(titular, id);
        return AlergiaResponse.fromEntity(alergia);
    }

    @Transactional
    public AlergiaResponse atualizar(Usuario titular, Long id, AlergiaRequest request) {
        Alergia alergia = buscarEntidadeDoTitular(titular, id);
        Usuario autor = usuarioAutenticadoService.getUsuarioAutenticado();

        alergia.setSubstancia(request.substancia());
        alergia.setTipo(request.tipo());
        alergia.setGravidade(request.gravidade());
        alergia.setReacao(request.reacao());
        alergia.setDataDescoberta(request.dataDescoberta());
        alergia.setObservacoes(request.observacoes());
        alergia.registrarAtualizacao(autor);

        Alergia atualizada = repository.save(alergia);
        return AlergiaResponse.fromEntity(atualizada);
    }

    @Transactional
    public void deletar(Usuario titular, Long id) {
        if (!repository.existsByIdAndUsuario(id, titular)) {
            throw new RecursoNaoEncontradoException("Alergia não encontrada com id: " + id);
        }
        repository.deleteById(id);
    }

    private Alergia buscarEntidadeDoTitular(Usuario titular, Long id) {
        return repository.findByIdAndUsuario(id, titular)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Alergia não encontrada com id: " + id));
    }
}
