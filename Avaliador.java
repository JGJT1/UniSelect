public class Avaliador extends Usuario {
  private ProcessoSeletivo[] processoSeletivo = new ProcessoSeletivo[10];
  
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
    for (int i = 0; i < processoSeletivo.length; i++) {
      if (processoSeletivo[i] == null) {
        processoSeletivo[i] = processo;
        return;
      }
    }
  }

  public ProcessoSeletivo[] getProcessosSeletivo() {
    return processoSeletivo;
  }

  public void setNotaEtapa(Inscricao inscricao, Etapa etapa, double[] nota){
    inscricao.setNotaEtapa(etapa, nota);
  }
}
