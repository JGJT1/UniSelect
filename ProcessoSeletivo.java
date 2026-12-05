import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class ProcessoSeletivo {
  enum StatusProcesso {
    AGENDADO,
    ABERTO,
    EM_ANDAMENTO {
      @Override
      public String toString() {
        return "EM ANDAMENTO";
      }
    },
    ENCERRADO
  }

  private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

  private String titulo;
  private String descricao;
  private int vagas;
  private Avaliador[] avaliadores = new Avaliador[10];
  private Etapa[] etapas = new Etapa[4];
  private Inscricao[] inscricoes = new Inscricao[10];

  public ProcessoSeletivo(String titulo, String descricao, int vagas, Etapa[] etapas,
      Avaliador avaliador) {
    this.titulo = titulo;
    this.descricao = descricao;
    this.vagas = vagas;
    this.etapas = etapas;
    this.avaliadores[0] = avaliador;
  }

  @Deprecated
  public ProcessoSeletivo(String titulo, String descricao, int vagas, Etapa[] etapas,
      StatusProcesso status, Avaliador avaliador) {
    this(titulo, descricao, vagas, etapas, avaliador);
  }

  public void adicionarHorarioEntrevista(LocalDateTime dataHora) {
    if (getStatus() == StatusProcesso.ENCERRADO) {
      throw new IllegalStateException("Não é possível criar horários em um processo encerrado.");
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
      throw new IllegalStateException(getMensagemInscricaoIndisponivel());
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
    if (avaliador == null) {
      throw new IllegalArgumentException("O avaliador é obrigatório.");
    }
    for (Avaliador associado : avaliadores) {
      if (associado == avaliador) {
        avaliador.vincularProcesso(this);
        return;
      }
    }
    for (int i = 0; i < avaliadores.length; i++) {
      if (avaliadores[i] == null) {
        avaliadores[i] = avaliador;
        avaliador.vincularProcesso(this);
        return;
      }
    }
    Avaliador[] avaliadoresAmpliados = new Avaliador[avaliadores.length + 10];
    System.arraycopy(avaliadores, 0, avaliadoresAmpliados, 0, avaliadores.length);
    avaliadoresAmpliados[avaliadores.length] = avaliador;
    avaliadores = avaliadoresAmpliados;
    avaliador.vincularProcesso(this);
  }

  public void removerAvaliador(Avaliador avaliador) {
    if (avaliador == null) {
      return;
    }
    for (int i = 0; i < avaliadores.length; i++) {
      if (avaliadores[i] == avaliador) {
        System.arraycopy(avaliadores, i + 1, avaliadores, i, avaliadores.length - i - 1);
        avaliadores[avaliadores.length - 1] = null;
        avaliador.desvincularProcesso(this);
        return;
      }
    }
  }

  public Avaliador[] getAvaliadores() {
    int quantidade = 0;
    for (Avaliador avaliador : avaliadores) {
      if (avaliador != null) {
        quantidade++;
      }
    }
    Avaliador[] associados = new Avaliador[quantidade];
    int indice = 0;
    for (Avaliador avaliador : avaliadores) {
      if (avaliador != null) {
        associados[indice++] = avaliador;
      }
    }
    return associados;
  }

  void restaurarInscricao(Inscricao inscricao) {
    appendInscricao(inscricao);
  }

  public String getTitulo() {
    return titulo;
  }

  @Override
  public String toString() {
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
    Documentacao documentacao = getEtapaDocumentacao();
    if (documentacao == null || documentacao.getDataInicio() == null
        || documentacao.getDataFim() == null) {
      return StatusProcesso.AGENDADO;
    }

    LocalDate hoje = DataSistema.hoje();
    if (hoje.isBefore(documentacao.getDataInicio())) {
      return StatusProcesso.AGENDADO;
    }
    if (!hoje.isAfter(documentacao.getDataFim())) {
      return StatusProcesso.ABERTO;
    }

    LocalDate dataFimProcesso = getDataFim();
    if (dataFimProcesso == null || hoje.isAfter(dataFimProcesso)) {
      return StatusProcesso.ENCERRADO;
    }
    return StatusProcesso.EM_ANDAMENTO;
  }

  public boolean isAtivo() {
    StatusProcesso statusAtual = getStatus();
    return statusAtual == StatusProcesso.ABERTO
      || statusAtual == StatusProcesso.EM_ANDAMENTO;
  }

  public LocalDate getDataInicio() {
    Documentacao documentacao = getEtapaDocumentacao();
    if (documentacao != null) {
      return documentacao.getDataInicio();
    }
    LocalDate dataInicio = null;
    for (Etapa etapa : etapas) {
      if (etapa != null && etapa.getDataInicio() != null
          && (dataInicio == null || etapa.getDataInicio().isBefore(dataInicio))) {
        dataInicio = etapa.getDataInicio();
      }
    }
    return dataInicio;
  }

  public LocalDate getDataFim() {
    LocalDate dataFim = null;
    for (Etapa etapa : etapas) {
      if (etapa != null && etapa.getDataFim() != null
          && (dataFim == null || etapa.getDataFim().isAfter(dataFim))) {
        dataFim = etapa.getDataFim();
      }
    }
    return dataFim;
  }

  public String getPeriodoFormatado() {
    LocalDate dataInicio = getDataInicio();
    LocalDate dataFim = getDataFim();
    if (dataInicio == null || dataFim == null) {
      return "Não definido";
    }
    return dataInicio.format(FORMATO_DATA) + " a " + dataFim.format(FORMATO_DATA);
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
    return getStatus() == StatusProcesso.ABERTO;
  }

  public String getMensagemInscricaoIndisponivel() {
    return getStatus() == StatusProcesso.AGENDADO
      ? "Inscrições ainda não iniciadas."
      : "Período de inscrições encerrado.";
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
