public class Avaliador extends Usuario {
  private ProcessoSeletivo[] processosSeletivos = new ProcessoSeletivo[10];
  
  public Avaliador(String nome, String email, String senha){
    super(nome, email, senha);
  }

  public ProcessoSeletivo criarProcessoSeletivo(
      String titulo, String descricao, int vagas, Etapa[] etapas) {
    ProcessoSeletivo processo = new ProcessoSeletivo(titulo, descricao, vagas, etapas, this);
    vincularProcesso(processo);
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

  void vincularProcesso(ProcessoSeletivo processo) {
    for (ProcessoSeletivo vinculado : processosSeletivos) {
      if (vinculado == processo) {
        return;
      }
    }
    for (int i = 0; i < processosSeletivos.length; i++) {
      if (processosSeletivos[i] == null) {
        processosSeletivos[i] = processo;
        return;
      }
    }
    ProcessoSeletivo[] processosAmpliados =
      new ProcessoSeletivo[processosSeletivos.length + 10];
    System.arraycopy(processosSeletivos, 0, processosAmpliados, 0, processosSeletivos.length);
    processosAmpliados[processosSeletivos.length] = processo;
    processosSeletivos = processosAmpliados;
  }

  void desvincularProcesso(ProcessoSeletivo processo) {
    for (int i = 0; i < processosSeletivos.length; i++) {
      if (processosSeletivos[i] == processo) {
        System.arraycopy(processosSeletivos, i + 1, processosSeletivos, i,
          processosSeletivos.length - i - 1);
        processosSeletivos[processosSeletivos.length - 1] = null;
        return;
      }
    }
  }

  public ProcessoSeletivo[] getProcessosSeletivos() {
    return processosSeletivos;
  }

  public void setNotaEtapa(Inscricao inscricao, Etapa etapa, double[] nota){
    validarVinculo(inscricao);
    inscricao.setNotaEtapa(etapa, nota);
  }

  public void avaliarInscricao(Inscricao inscricao, double[] nota){
    if (inscricao == null) {
      throw new IllegalArgumentException("A inscrição é obrigatória para avaliar a documentação.");
    }
    ProcessoSeletivo processo = inscricao.getProcessoSeletivo();
    validarVinculo(processo);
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
    ProcessoSeletivo processo = inscricao.getProcessoSeletivo();
    validarVinculo(processo);
    EtapaEntrevista entrevista = processo.getEtapaEntrevista();
    if (entrevista == null) {
      throw new IllegalStateException("O processo não possui etapa de Entrevista.");
    }
    entrevista.avaliar(inscricao, nota);
    processo.calcularNotaFinal(inscricao);
  }

  private void validarVinculo(Inscricao inscricao) {
    if (inscricao == null) {
      throw new IllegalArgumentException("A inscrição é obrigatória.");
    }
    validarVinculo(inscricao.getProcessoSeletivo());
  }

  private void validarVinculo(ProcessoSeletivo processo) {
    for (ProcessoSeletivo processoVinculado : processosSeletivos) {
      if (processoVinculado == processo) {
        return;
      }
    }
    throw new IllegalStateException("O avaliador não está vinculado a este processo.");
  }
}
