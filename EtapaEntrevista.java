import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class EtapaEntrevista extends Etapa {
  private final List<Agendamento> agendamentos = new ArrayList<>();

  public EtapaEntrevista(double peso, LocalDate dataInicio, LocalDate dataFim) {
    super("Entrevista", peso, dataInicio, dataFim);
    if (dataInicio == null || dataFim == null || dataFim.isBefore(dataInicio)) {
      throw new IllegalArgumentException("O período da entrevista é inválido.");
    }
  }

  @Override
  public Double calcularNota(Inscricao inscricao) {
    if (getAgendamento(inscricao) == null) {
      return null;
    }
    return inscricao.getNotaEtapa(this);
  }

  public List<Agendamento> getAgendamentos() {
    return Collections.unmodifiableList(agendamentos);
  }

  void restaurarAgendamento(LocalDateTime dataHora, Inscricao inscricao) {
    Objects.requireNonNull(dataHora, "O horário do agendamento é obrigatório.");
    if (agendamentos.stream().anyMatch(agendamento ->
        agendamento.getDataHora().equals(dataHora))) {
      throw new IllegalArgumentException("Esse horário já foi cadastrado.");
    }
    Agendamento agendamento = new Agendamento(dataHora);
    if (inscricao != null) {
      agendamento.reservar(inscricao);
    }
    agendamentos.add(agendamento);
  }

  void adicionarHorario(LocalDateTime dataHora) {
    Objects.requireNonNull(dataHora, "Informe a data e o horário da entrevista.");
    LocalDate data = dataHora.toLocalDate();
    if (data.isBefore(DataSistema.hoje())
        || data.isBefore(getDataInicio())
        || data.isAfter(getDataFim())) {
      throw new IllegalArgumentException(
        "O horário precisa estar entre hoje e o período definido para a etapa de entrevista.");
    }
    if (agendamentos.stream().anyMatch(agendamento ->
        agendamento.getDataHora().equals(dataHora))) {
      throw new IllegalArgumentException("Esse horário já foi cadastrado.");
    }
    agendamentos.add(new Agendamento(dataHora));
  }

  public void agendar(Inscricao inscricao, Agendamento agendamento) {
    Objects.requireNonNull(inscricao, "A inscrição é obrigatória.");
    if (inscricao.getProcessoSeletivo() == null
        || inscricao.getProcessoSeletivo().getEtapaEntrevista() != this) {
      throw new IllegalArgumentException("A inscrição não pertence a este processo.");
    }
    if (!inscricao.getProcessoSeletivo().isAtivo()) {
      throw new IllegalStateException("O processo não está em período de agendamento.");
    }
    if (!inscricao.isElegivelParaEntrevista()) {
      throw new IllegalStateException(
        "O candidato precisa ser aprovado na documentação e atender ao IRA mínimo.");
    }
    if (agendamento == null || !agendamentos.contains(agendamento)) {
      throw new IllegalArgumentException("O horário selecionado não pertence a esta etapa.");
    }
    if (agendamento.getDataHora().toLocalDate().isBefore(DataSistema.hoje())) {
      throw new IllegalStateException("Não é possível reservar um horário que já passou.");
    }
    if (!agendamento.isDisponivel() && agendamento.getInscricao() != inscricao) {
      throw new IllegalStateException("Este horário já foi reservado por outro candidato.");
    }

    for (Agendamento horario : agendamentos) {
      if (horario != agendamento && horario.getInscricao() == inscricao) {
        horario.liberar(inscricao);
      }
    }
    agendamento.reservar(inscricao);
  }

  public Agendamento getAgendamento(Inscricao inscricao) {
    for (Agendamento agendamento : agendamentos) {
      if (agendamento.getInscricao() == inscricao) {
        return agendamento;
      }
    }
    return null;
  }

  public void liberarAgendamento(Inscricao inscricao) {
    for (Agendamento agendamento : agendamentos) {
      agendamento.liberar(inscricao);
    }
  }

  public void avaliar(Inscricao inscricao, double nota) {
    if (inscricao == null || !inscricao.isElegivelParaEntrevista()) {
      throw new IllegalStateException("O candidato não está aprovado para a etapa de entrevista.");
    }
    if (!inscricao.getProcessoSeletivo().isAtivo()) {
      throw new IllegalStateException("O processo não está em período de avaliação.");
    }
    if (getAgendamento(inscricao) == null) {
      throw new IllegalStateException("O candidato precisa ter um horário de entrevista reservado.");
    }
    if (Double.isNaN(nota) || Double.isInfinite(nota) || nota < 0 || nota > 10) {
      throw new IllegalArgumentException("A nota da entrevista deve estar entre 0 e 10.");
    }
    inscricao.setNotaEtapa(this, new double[] {nota});
    if (nota < getNotaMinima()) {
      inscricao.setStatus(Inscricao.StatusIncricao.DESCLASSIFICADO);
    } else {
      inscricao.atualizarStatusDocumentacao();
    }
  }
}
