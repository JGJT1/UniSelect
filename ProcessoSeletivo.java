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
  private Etapa[] etapas = new Etapa[4];
  private Inscricao[] inscricoes = new Inscricao[10];

  public ProcessoSeletivo(String titulo, String descricao, int vagas, Etapa[] etapas, StatusProcesso status){
    this.titulo = titulo;
    this.descricao = descricao;
    this.vagas = vagas;
    this.etapas = etapas;
    this.status = status;
  }

  public double calcularNotaFinal(Inscricao inscricao){
    return 0;
  }

  public void inscrever(Aluno aluno) {
    appendInscricao(aluno);
  }

  // public ResultadoSelecao gerarResultado(){
  //   return new ResultadoSelecao();
  // }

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
  public Etapa getEtapas(int i){
    return etapas[i];
  }
  public boolean isPrimeiraEtapa(){
    return getEtapaAtual() == etapas[0];
  }

  private Etapa getEtapaAtual(){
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

  private void appendInscricao(Aluno aluno) {
    for (int i = 0; i < inscricoes.length; i++) {
      if (inscricoes[i] == null) {
        Inscricao inscricao = new Inscricao(aluno, this);
        inscricoes[i] = inscricao;
        return;
      }
    }
  }
}
