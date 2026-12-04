package br.com.pucgo.saudematuridade.observacaopessoal;

import br.com.pucgo.saudematuridade.auth.UsuarioAutenticadoService;
import br.com.pucgo.saudematuridade.exception.RecursoNaoEncontradoException;
import br.com.pucgo.saudematuridade.observacaopessoal.dto.ObservacaoPessoalRequest;
import br.com.pucgo.saudematuridade.observacaopessoal.dto.ObservacaoPessoalResponse;
import br.com.pucgo.saudematuridade.usuario.Usuario;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Regras das observações pessoais. Todos os métodos recebem o titular dos dados, isto é, a
 * pessoa idosa a quem as informações pertencem. Quem resolve o titular é o
 * controller, por meio do TitularService: na rota própria, o titular é a pessoa
 * idosa autenticada; na rota do familiar, é a pessoa idosa vinculada. O autor da
 * operação é sempre o usuário autenticado e fica registrado na autoria.
 */
@Service
public class ObservacaoPessoalService {

    private final ObservacaoPessoalRepository repository;
    private final UsuarioAutenticadoService usuarioAutenticadoService;

    public ObservacaoPessoalService(ObservacaoPessoalRepository repository,
                                    UsuarioAutenticadoService usuarioAutenticadoService) {
        this.repository = repository;
        this.usuarioAutenticadoService = usuarioAutenticadoService;
    }

    @Transactional
    public ObservacaoPessoalResponse criar(Usuario titular, ObservacaoPessoalRequest request) {
        Usuario autor = usuarioAutenticadoService.getUsuarioAutenticado();

        ObservacaoPessoal observacao = new ObservacaoPessoal();
        observacao.setUsuario(titular);
        observacao.setTitulo(request.titulo());
        observacao.setDescricao(request.descricao());
        observacao.setDataHora(request.dataHora());
        observacao.setCategoria(request.categoria());
        observacao.registrarCriacao(autor);

        ObservacaoPessoal salva = repository.save(observacao);
        return ObservacaoPessoalResponse.fromEntity(salva);
    }

    @Transactional(readOnly = true)
    public List<ObservacaoPessoalResponse> listar(Usuario titular) {
        return repository.findAllByUsuario(titular).stream()
                .map(ObservacaoPessoalResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public ObservacaoPessoalResponse buscarPorId(Usuario titular, Long id) {
        ObservacaoPessoal observacao = buscarEntidadeDoTitular(titular, id);
        return ObservacaoPessoalResponse.fromEntity(observacao);
    }

    @Transactional
    public ObservacaoPessoalResponse atualizar(Usuario titular, Long id, ObservacaoPessoalRequest request) {
        ObservacaoPessoal observacao = buscarEntidadeDoTitular(titular, id);
        Usuario autor = usuarioAutenticadoService.getUsuarioAutenticado();

        observacao.setTitulo(request.titulo());
        observacao.setDescricao(request.descricao());
        observacao.setDataHora(request.dataHora());
        observacao.setCategoria(request.categoria());
        observacao.registrarAtualizacao(autor);

        ObservacaoPessoal atualizada = repository.save(observacao);
        return ObservacaoPessoalResponse.fromEntity(atualizada);
    }

    @Transactional
    public void deletar(Usuario titular, Long id) {
        if (!repository.existsByIdAndUsuario(id, titular)) {
            throw new RecursoNaoEncontradoException("Observação não encontrada com id: " + id);
        }
        repository.deleteById(id);
    }

    private ObservacaoPessoal buscarEntidadeDoTitular(Usuario titular, Long id) {
        return repository.findByIdAndUsuario(id, titular)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Observação não encontrada com id: " + id));
    }
}
