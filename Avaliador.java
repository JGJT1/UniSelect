public class Avaliador extends Usuario {
  private ProcessoSeletivo processoSeletivo;
  
  Avaliador(String nome, String email, String senha){
    super(nome, email, senha);
  }

  // public ProcessoSeletivo criarProcesso(){
  //   return new ProcessoSeletivo();
  // }

  // public Avaliacao avaliar(Aluno aluno, Etapa etapa, double nota){
  //   return new Avaliacao(aluno, etapa, nota);
  // }

  public void setProcessoSeletivo(ProcessoSeletivo processoSeletivo){
    this.processoSeletivo = processoSeletivo;
  }
}
