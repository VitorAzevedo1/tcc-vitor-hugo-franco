package br.com.pucgo.saudematuridade.consulta;

import br.com.pucgo.saudematuridade.auth.UsuarioAutenticadoService;
import br.com.pucgo.saudematuridade.consulta.dto.ConsultaRequest;
import br.com.pucgo.saudematuridade.consulta.dto.ConsultaResponse;
import br.com.pucgo.saudematuridade.exception.RecursoNaoEncontradoException;
import br.com.pucgo.saudematuridade.usuario.Usuario;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Regras das consultas. Todos os métodos recebem o titular dos dados, isto é, a
 * pessoa idosa a quem as informações pertencem. Quem resolve o titular é o
 * controller, por meio do TitularService: na rota própria, o titular é a pessoa
 * idosa autenticada; na rota do familiar, é a pessoa idosa vinculada. O autor da
 * operação é sempre o usuário autenticado e fica registrado na autoria.
 */
@Service
public class ConsultaService {

    private final ConsultaRepository repository;
    private final UsuarioAutenticadoService usuarioAutenticadoService;

    public ConsultaService(ConsultaRepository repository,
                           UsuarioAutenticadoService usuarioAutenticadoService) {
        this.repository = repository;
        this.usuarioAutenticadoService = usuarioAutenticadoService;
    }

    @Transactional
    public ConsultaResponse criar(Usuario titular, ConsultaRequest request) {
        Usuario autor = usuarioAutenticadoService.getUsuarioAutenticado();

        Consulta consulta = new Consulta();
        consulta.setUsuario(titular);
        consulta.setDataHora(request.dataHora());
        consulta.setMedico(request.medico());
        consulta.setEspecialidade(request.especialidade());
        consulta.setLocal(request.local());
        consulta.setMotivo(request.motivo());
        consulta.setDiagnostico(request.diagnostico());
        consulta.setPrescricao(request.prescricao());
        consulta.setObservacoes(request.observacoes());
        consulta.registrarCriacao(autor);

        Consulta salva = repository.save(consulta);
        return ConsultaResponse.fromEntity(salva);
    }

    @Transactional(readOnly = true)
    public List<ConsultaResponse> listar(Usuario titular) {
        return repository.findAllByUsuario(titular).stream()
                .map(ConsultaResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public ConsultaResponse buscarPorId(Usuario titular, Long id) {
        Consulta consulta = buscarEntidadeDoTitular(titular, id);
        return ConsultaResponse.fromEntity(consulta);
    }

    @Transactional
    public ConsultaResponse atualizar(Usuario titular, Long id, ConsultaRequest request) {
        Consulta consulta = buscarEntidadeDoTitular(titular, id);
        Usuario autor = usuarioAutenticadoService.getUsuarioAutenticado();

        consulta.setDataHora(request.dataHora());
        consulta.setMedico(request.medico());
        consulta.setEspecialidade(request.especialidade());
        consulta.setLocal(request.local());
        consulta.setMotivo(request.motivo());
        consulta.setDiagnostico(request.diagnostico());
        consulta.setPrescricao(request.prescricao());
        consulta.setObservacoes(request.observacoes());
        consulta.registrarAtualizacao(autor);

        Consulta atualizada = repository.save(consulta);
        return ConsultaResponse.fromEntity(atualizada);
    }

    @Transactional
    public void deletar(Usuario titular, Long id) {
        if (!repository.existsByIdAndUsuario(id, titular)) {
            throw new RecursoNaoEncontradoException("Consulta não encontrada com id: " + id);
        }
        repository.deleteById(id);
    }

    private Consulta buscarEntidadeDoTitular(Usuario titular, Long id) {
        return repository.findByIdAndUsuario(id, titular)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Consulta não encontrada com id: " + id));
    }
}
