import java.time.LocalDateTime;
import java.util.Objects;

public class Agendamento {
  private final LocalDateTime dataHora;
  private Inscricao inscricao;

  public Agendamento(LocalDateTime dataHora) {
    this.dataHora = Objects.requireNonNull(dataHora, "O horário do agendamento é obrigatório.");
  }

  public LocalDateTime getDataHora() {
    return dataHora;
  }

  public Inscricao getInscricao() {
    return inscricao;
  }

  public boolean isDisponivel() {
    return inscricao == null;
  }

  void reservar(Inscricao inscricao) {
    Objects.requireNonNull(inscricao, "A inscrição é obrigatória.");
    if (this.inscricao != null && this.inscricao != inscricao) {
      throw new IllegalStateException("Este horário já foi reservado por outro candidato.");
    }
    this.inscricao = inscricao;
  }

  void liberar(Inscricao inscricao) {
    if (this.inscricao == inscricao) {
      this.inscricao = null;
    }
  }
}
