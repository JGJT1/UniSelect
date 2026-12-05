public class Avaliador extends Usuario {
  private ProcessoSeletivo[] processosSeletivos = new ProcessoSeletivo[10];
  
  public Avaliador(String nome, String email, String senha){
    super(nome, email, senha);
  }

  public ProcessoSeletivo criarProcessoSeletivo(
      String titulo, String descricao, int vagas, Etapa[] etapas) {
    ProcessoSeletivo processo = new ProcessoSeletivo(titulo, descricao, vagas, etapas, this);

    appendProcesso(processo);
    return processo;
  }

  @Deprecated
  public ProcessoSeletivo criarProcessoSeletivo(String titulo, String descricao, int vagas,
      Etapa[] etapas, ProcessoSeletivo.StatusProcesso status) {
    return criarProcessoSeletivo(titulo, descricao, vagas, etapas);
  }

  public void adicionarAvaliador(Avaliador avaliador, ProcessoSeletivo processo){
    processo.addAvaliador(avaliador);
  }

  private void appendProcesso(ProcessoSeletivo processo) {
    for (int i = 0; i < processosSeletivos.length; i++) {
      if (processosSeletivos[i] == null) {
        processosSeletivos[i] = processo;
        return;
      }
    }
  }

  public ProcessoSeletivo[] getProcessosSeletivos() {
    return processosSeletivos;
  }

  public void setNotaEtapa(Inscricao inscricao, Etapa etapa, double[] nota){
    inscricao.setNotaEtapa(etapa, nota);
  }

  public void avaliarInscricao(Inscricao inscricao, double[] nota){
    if (inscricao == null) {
      throw new IllegalArgumentException("A inscrição é obrigatória para avaliar a documentação.");
    }
    ProcessoSeletivo processo = inscricao.getProcessoSeletivo();
    if (!processo.isAtivo()) {
      throw new IllegalStateException("O processo não está em período de avaliação.");
    }
    if (processo.getEtapaDocumentacao() == null) {
      throw new IllegalStateException("O processo não possui etapa de Documentação.");
    }
    inscricao.setNotaDocumentacao(nota);
    processo.calcularNotaFinal(inscricao);
  }

  public void avaliarEntrevista(Inscricao inscricao, double nota) {
    if (inscricao == null) {
      throw new IllegalArgumentException("A inscrição é obrigatória para avaliar a entrevista.");
    }
    EtapaEntrevista entrevista = inscricao.getProcessoSeletivo().getEtapaEntrevista();
    if (entrevista == null) {
      throw new IllegalStateException("O processo não possui etapa de Entrevista.");
    }
    entrevista.avaliar(inscricao, nota);
    inscricao.getProcessoSeletivo().calcularNotaFinal(inscricao);
  }
}
