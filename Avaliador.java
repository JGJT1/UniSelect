public class Avaliador extends Usuario {
  private ProcessoSeletivo[] processosSeletivos = new ProcessoSeletivo[10];
  
  public Avaliador(String nome, String email, String senha){
    super(nome, email, senha);
  }

  public ProcessoSeletivo criarProcessoSeletivo(String titulo, String descricao, int vagas, Etapa[] etapas, ProcessoSeletivo.StatusProcesso status){
    ProcessoSeletivo processo = new ProcessoSeletivo(titulo, descricao, vagas, etapas, status, this);

    appendProcesso(processo);
    return processo;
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
    for (Etapa etapa : inscricao.getProcessoSeletivo().getEtapas()){
      if (etapa == null){
        continue;
      }

      if (etapa instanceof Documentacao){
        inscricao.setNotaDocumentacao(nota);
      }
    }
  }
}
