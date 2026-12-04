package br.com.pucgo.saudematuridade.contatomedico;

import br.com.pucgo.saudematuridade.auth.UsuarioAutenticadoService;
import br.com.pucgo.saudematuridade.contatomedico.dto.ContatoMedicoRequest;
import br.com.pucgo.saudematuridade.contatomedico.dto.ContatoMedicoResponse;
import br.com.pucgo.saudematuridade.exception.RecursoNaoEncontradoException;
import br.com.pucgo.saudematuridade.usuario.Usuario;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Regras dos contatos médicos. Todos os métodos recebem o titular dos dados, isto é, a
 * pessoa idosa a quem as informações pertencem. Quem resolve o titular é o
 * controller, por meio do TitularService: na rota própria, o titular é a pessoa
 * idosa autenticada; na rota do familiar, é a pessoa idosa vinculada. O autor da
 * operação é sempre o usuário autenticado e fica registrado na autoria.
 */
@Service
public class ContatoMedicoService {

    private final ContatoMedicoRepository repository;
    private final UsuarioAutenticadoService usuarioAutenticadoService;

    public ContatoMedicoService(ContatoMedicoRepository repository,
                                UsuarioAutenticadoService usuarioAutenticadoService) {
        this.repository = repository;
        this.usuarioAutenticadoService = usuarioAutenticadoService;
    }

    @Transactional
    public ContatoMedicoResponse criar(Usuario titular, ContatoMedicoRequest request) {
        Usuario autor = usuarioAutenticadoService.getUsuarioAutenticado();

        ContatoMedico contato = new ContatoMedico();
        contato.setUsuario(titular);
        contato.setNome(request.nome());
        contato.setEspecialidade(request.especialidade());
        contato.setTelefone(request.telefone());
        contato.setEmail(request.email());
        contato.setCrm(request.crm());
        contato.setLocalAtendimento(request.localAtendimento());
        contato.setEndereco(request.endereco());
        contato.setObservacoes(request.observacoes());
        contato.registrarCriacao(autor);

        ContatoMedico salvo = repository.save(contato);
        return ContatoMedicoResponse.fromEntity(salvo);
    }

    @Transactional(readOnly = true)
    public List<ContatoMedicoResponse> listar(Usuario titular) {
        return repository.findAllByUsuario(titular).stream()
                .map(ContatoMedicoResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public ContatoMedicoResponse buscarPorId(Usuario titular, Long id) {
        ContatoMedico contato = buscarEntidadeDoTitular(titular, id);
        return ContatoMedicoResponse.fromEntity(contato);
    }

    @Transactional
    public ContatoMedicoResponse atualizar(Usuario titular, Long id, ContatoMedicoRequest request) {
        ContatoMedico contato = buscarEntidadeDoTitular(titular, id);
        Usuario autor = usuarioAutenticadoService.getUsuarioAutenticado();

        contato.setNome(request.nome());
        contato.setEspecialidade(request.especialidade());
        contato.setTelefone(request.telefone());
        contato.setEmail(request.email());
        contato.setCrm(request.crm());
        contato.setLocalAtendimento(request.localAtendimento());
        contato.setEndereco(request.endereco());
        contato.setObservacoes(request.observacoes());
        contato.registrarAtualizacao(autor);

        ContatoMedico atualizado = repository.save(contato);
        return ContatoMedicoResponse.fromEntity(atualizado);
    }

    @Transactional
    public void deletar(Usuario titular, Long id) {
        if (!repository.existsByIdAndUsuario(id, titular)) {
            throw new RecursoNaoEncontradoException("Contato médico não encontrado com id: " + id);
        }
        repository.deleteById(id);
    }

    private ContatoMedico buscarEntidadeDoTitular(Usuario titular, Long id) {
        return repository.findByIdAndUsuario(id, titular)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Contato médico não encontrado com id: " + id));
    }
}
