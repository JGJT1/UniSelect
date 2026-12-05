import java.time.LocalDate;
import java.time.LocalDateTime;

public class ProcessoSeletivo {
  enum StatusProcesso {
    AGENDADO,
    ABERTO,
    ENCERRADO
  }

  private String titulo;
  private String descricao;
  private int vagas;
  private StatusProcesso status;
  private Avaliador[] avaliadores = new Avaliador[10];
  private Etapa[] etapas = new Etapa[4];
  private Inscricao[] inscricoes = new Inscricao[10];

  public ProcessoSeletivo(String titulo, String descricao, int vagas, Etapa[] etapas, StatusProcesso status, Avaliador avaliador){
    this.titulo = titulo;
    this.descricao = descricao;
    this.vagas = vagas;
    this.etapas = etapas;
    this.status = status;
    this.avaliadores[0] = avaliador;
  }

  public void adicionarHorarioEntrevista(LocalDateTime dataHora) {
    if (status != StatusProcesso.ABERTO) {
      throw new IllegalStateException("Só é possível criar horários em um processo aberto.");
    }
    EtapaEntrevista entrevista = getEtapaEntrevista();
    if (entrevista == null) {
      throw new IllegalStateException("O processo não possui etapa de Entrevista.");
    }
    entrevista.adicionarHorario(dataHora);
  }

  public Double calcularNotaFinal(Inscricao inscricao) {
    if (inscricao == null || inscricao.getProcessoSeletivo() != this) {
      throw new IllegalArgumentException("A inscrição não pertence a este processo.");
    }
    if (inscricao.getStatus() == Inscricao.StatusIncricao.DESCLASSIFICADO) {
      inscricao.setNotaFinal(null);
      return null;
    }

    double somaPonderada = 0;
    double somaPesos = 0;
    for (Etapa etapa : etapas) {
      if (etapa == null) {
        continue;
      }
      Double nota = etapa.calcularNota(inscricao);
      if (nota == null) {
        inscricao.setNotaFinal(null);
        return null;
      }
      double peso = etapa.getPeso();
      if (Double.isNaN(peso) || Double.isInfinite(peso) || peso <= 0) {
        throw new IllegalStateException("Todas as etapas precisam ter peso maior que zero.");
      }
      somaPonderada += nota * peso;
      somaPesos += peso;
    }
    if (somaPesos == 0) {
      inscricao.setNotaFinal(null);
      return null;
    }

    double notaFinal = somaPonderada / somaPesos;
    inscricao.setNotaFinal(notaFinal);
    return notaFinal;
  }

  public Inscricao inscrever(Aluno aluno) {
    if (aluno == null) {
      throw new IllegalArgumentException("O aluno é obrigatório para realizar a inscrição.");
    }
    if (!isInscricaoAberta()) {
      throw new IllegalStateException(
        "A inscrição só pode ser realizada enquanto a primeira etapa estiver acontecendo.");
    }
    for (Inscricao inscricao : inscricoes) {
      if (inscricao != null && inscricao.getAluno().getEmail().equalsIgnoreCase(aluno.getEmail())) {
        throw new IllegalStateException("Este aluno já está inscrito no processo.");
      }
    }
    Inscricao inscricao = new Inscricao(aluno, this);
    appendInscricao(inscricao);
    return inscricao;
  }


  public void addAvaliador(Avaliador avaliador) {
    for (int i = 0; i < avaliadores.length; i++) {
      if (avaliadores[i] == null) {
        avaliadores[i] = avaliador;
        return;
      }
    }
  }

  public String getTitulo() {
    return titulo;
  }
  public void setTitulo(String titulo) {
    this.titulo = titulo;
  }
  public String getDescricao() {
    return descricao;
  }
  public void setDescricao(String descricao) {
    this.descricao = descricao;
  }
  public int getVagas() {
    return vagas;
  }
  public void setVagas(int vagas) {
    this.vagas = vagas;
  }
  public StatusProcesso getStatus() {
    return status;
  }
  public void setStatus(StatusProcesso status) {
    this.status = status;
  }
  public Etapa[] getEtapas(){
    return etapas;
  }
  public Etapa getEtapa(int i){
    return etapas[i];
  }

  public boolean isPrimeiraEtapa(){
    return isInscricaoAberta();
  }

  public Etapa getEtapaAtual(){
    LocalDate agora = DataSistema.hoje();
    for (Etapa etapa : etapas) {
      if (etapa != null
          && !agora.isBefore(etapa.getDataInicio())
          && !agora.isAfter(etapa.getDataFim())) {
        return etapa;
      }
    }
    for (Etapa etapa : etapas) {
      if (etapa != null && etapa.getDataInicio().isAfter(agora)) {
        return etapa;
      }
    }
    for (int i = etapas.length - 1; i >= 0; i--) {
      if (etapas[i] != null) {
        return etapas[i];
      }
    }
    return null;
  }

  public boolean isInscricaoAberta() {
    if (status != StatusProcesso.ABERTO || etapas.length == 0 || etapas[0] == null) {
      return false;
    }
    LocalDate hoje = DataSistema.hoje();
    return !hoje.isBefore(etapas[0].getDataInicio())
      && !hoje.isAfter(etapas[0].getDataFim());
  }

  public Documentacao getEtapaDocumentacao() {
    for (Etapa etapa : etapas) {
      if (etapa instanceof Documentacao) {
        return (Documentacao) etapa;
      }
    }
    return null;
  }

  public EtapaEntrevista getEtapaEntrevista() {
    for (Etapa etapa : etapas) {
      if (etapa instanceof EtapaEntrevista) {
        return (EtapaEntrevista) etapa;
      }
    }
    return null;
  }

  public Inscricao[] getInscricoes() {
    return inscricoes;
  }

  private void appendInscricao(Inscricao inscricao) {
    for (int i = 0; i < inscricoes.length; i++) {
      if (inscricoes[i] == null) {
        inscricoes[i] = inscricao;
        return;
      }
    }
    Inscricao[] expandidas = new Inscricao[inscricoes.length + 10];
    System.arraycopy(inscricoes, 0, expandidas, 0, inscricoes.length);
    expandidas[inscricoes.length] = inscricao;
    inscricoes = expandidas;
  }
}
