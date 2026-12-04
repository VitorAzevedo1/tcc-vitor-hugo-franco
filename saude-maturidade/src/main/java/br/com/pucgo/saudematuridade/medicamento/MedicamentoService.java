package br.com.pucgo.saudematuridade.medicamento;

import br.com.pucgo.saudematuridade.auth.UsuarioAutenticadoService;
import br.com.pucgo.saudematuridade.exception.RecursoNaoEncontradoException;
import br.com.pucgo.saudematuridade.exception.RegraDeNegocioException;
import br.com.pucgo.saudematuridade.medicamento.dto.MedicamentoRequest;
import br.com.pucgo.saudematuridade.medicamento.dto.MedicamentoResponse;
import br.com.pucgo.saudematuridade.usuario.Usuario;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

/**
 * Regras dos medicamentos. Todos os métodos recebem o titular dos dados, isto é, a
 * pessoa idosa a quem as informações pertencem. Quem resolve o titular é o
 * controller, por meio do TitularService: na rota própria, o titular é a pessoa
 * idosa autenticada; na rota do familiar, é a pessoa idosa vinculada. O autor da
 * operação é sempre o usuário autenticado e fica registrado na autoria.
 */
@Service
public class MedicamentoService {

    private final MedicamentoRepository repository;
    private final UsuarioAutenticadoService usuarioAutenticadoService;

    public MedicamentoService(MedicamentoRepository repository,
                              UsuarioAutenticadoService usuarioAutenticadoService) {
        this.repository = repository;
        this.usuarioAutenticadoService = usuarioAutenticadoService;
    }

    @Transactional
    public MedicamentoResponse criar(Usuario titular, MedicamentoRequest request) {
        validarDatas(request.dataInicio(), request.dataFim());

        Usuario autor = usuarioAutenticadoService.getUsuarioAutenticado();

        Medicamento medicamento = new Medicamento();
        medicamento.setUsuario(titular);
        medicamento.setNome(request.nome());
        medicamento.setDosagem(request.dosagem());
        medicamento.setFrequencia(request.frequencia());
        medicamento.setViaAdministracao(request.viaAdministracao());
        medicamento.setDataInicio(request.dataInicio());
        medicamento.setDataFim(request.dataFim());
        medicamento.setObservacoes(request.observacoes());
        medicamento.registrarCriacao(autor);

        Medicamento salvo = repository.save(medicamento);
        return MedicamentoResponse.fromEntity(salvo);
    }

    @Transactional(readOnly = true)
    public List<MedicamentoResponse> listar(Usuario titular) {
        return repository.findAllByUsuario(titular).stream()
                .map(MedicamentoResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public MedicamentoResponse buscarPorId(Usuario titular, Long id) {
        Medicamento medicamento = buscarEntidadeDoTitular(titular, id);
        return MedicamentoResponse.fromEntity(medicamento);
    }

    @Transactional
    public MedicamentoResponse atualizar(Usuario titular, Long id, MedicamentoRequest request) {
        validarDatas(request.dataInicio(), request.dataFim());

        Medicamento medicamento = buscarEntidadeDoTitular(titular, id);
        Usuario autor = usuarioAutenticadoService.getUsuarioAutenticado();

        medicamento.setNome(request.nome());
        medicamento.setDosagem(request.dosagem());
        medicamento.setFrequencia(request.frequencia());
        medicamento.setViaAdministracao(request.viaAdministracao());
        medicamento.setDataInicio(request.dataInicio());
        medicamento.setDataFim(request.dataFim());
        medicamento.setObservacoes(request.observacoes());
        medicamento.registrarAtualizacao(autor);

        Medicamento atualizado = repository.save(medicamento);
        return MedicamentoResponse.fromEntity(atualizado);
    }

    @Transactional
    public void deletar(Usuario titular, Long id) {
        if (!repository.existsByIdAndUsuario(id, titular)) {
            throw new RecursoNaoEncontradoException("Medicamento não encontrado com id: " + id);
        }
        repository.deleteById(id);
    }

    private Medicamento buscarEntidadeDoTitular(Usuario titular, Long id) {
        return repository.findByIdAndUsuario(id, titular)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Medicamento não encontrado com id: " + id));
    }

    private void validarDatas(LocalDate dataInicio, LocalDate dataFim) {
        if (dataFim != null && dataFim.isBefore(dataInicio)) {
            throw new RegraDeNegocioException("A data de fim não pode ser anterior à data de início");
        }
    }
}
