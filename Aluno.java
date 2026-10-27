public class Aluno extends Usuario {
  private Inscricao[] inscricoes = new Inscricao[10];


  public Aluno(String nome, String email, String senha){
    super(nome, email, senha);
  }

  public void inscrever(ProcessoSeletivo processoSeletivo){
    Inscricao inscricao = processoSeletivo.inscrever(this);
    appendInscricao(inscricao);
  }

  // public Submissao enviarSubmissao(Inscricao inscricao, String texto){
  //   return new Submissao(inscricao, texto);
  // }

  private void appendInscricao(Inscricao inscricao) {
    for (int i = 0; i < inscricoes.length; i++) {
      if (inscricoes[i] == null) {
        inscricoes[i] = inscricao;
        return;
      }
    }
  }

  public Inscricao[] getInscricoes() {
    return inscricoes;
  }
}
