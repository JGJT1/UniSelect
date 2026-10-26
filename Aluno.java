public class Aluno extends Usuario {
  private Inscricao[] inscricoes = new Inscricao[10];


  public Aluno(String nome, String email, String senha){
    super(nome, email, senha);
  }

  public void inscrever(ProcessoSeletivo processoSeletivo){
    processoSeletivo.inscrever(this);
    appendInscricao(processoSeletivo);
  }

  // public Submissao enviarSubmissao(Inscricao inscricao, String texto){
  //   return new Submissao(inscricao, texto);
  // }

  private void appendInscricao(ProcessoSeletivo processoSeletivo) {
    for (int i = 0; i < inscricoes.length; i++) {
      if (inscricoes[i] == null) {
        inscricoes[i] = new Inscricao(this, processoSeletivo);
        return;
      }
    }
  }

  public Inscricao[] getInscricoes() {
    return inscricoes;
  }
}
