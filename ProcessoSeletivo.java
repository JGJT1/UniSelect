import java.time.LocalDate;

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

  public double calcularNotaFinal(Inscricao inscricao){
    return 0;
  }

  public Inscricao inscrever(Aluno aluno) {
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
    return getEtapaAtual() == etapas[0];
  }

  public Etapa getEtapaAtual(){
    LocalDate agora = LocalDate.now();
    for (Etapa etapa : etapas) {
      if (etapa != null && etapa.getDataInicio().isBefore(agora) && etapa.getDataFim().isAfter(agora)) {
        return etapa;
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
  }
}
