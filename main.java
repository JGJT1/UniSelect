import java.time.LocalDate;

public class main {
  public static void main(String[] args) {
    Aluno aluno1 = new Aluno("João", "joao@email.com", "senha123");
    Aluno aluno2 = new Aluno("Maria", "maria@email.com", "senha456");
    Aluno[] alunos = {aluno1, aluno2};

    Avaliador avaliador1 = new Avaliador("Carlos", "carlos@email.com", "senha789");
    Avaliador[] avaliadores = {avaliador1};
    
    LocalDate dataInicio = java.time.LocalDate.of(2026, 8, 17);
    LocalDate dataFim = java.time.LocalDate.of(2026, 8, 28);

    Etapa documentacao = new Etapa("Documentação", Etapa.tipoEtapa.DOCUMENTOS, 1, 7.0, dataInicio, dataFim);
    Etapa[] etapas = {documentacao};

    UniSelect uniSelect = new UniSelect(alunos, avaliadores, new ProcessoSeletivo[10]);

    ProcessoSeletivo processo = avaliador1.criarProcessoSeletivo(
      "Bolsa de IC",
      "Descrição da bolsa de IC",
      2,
      etapas,
      ProcessoSeletivo.StatusProcesso.ABERTO
    );
    uniSelect.addProcesso(processo);

    for (ProcessoSeletivo processoVisivel : uniSelect.getProcessos()) {
      if (processoVisivel.getTitulo().equals("Bolsa de IC")){
        aluno1.inscrever(processoVisivel);
        aluno2.inscrever(processoVisivel);
      }
    }

    for (Inscricao i: aluno1.getInscricoes()){
      processo = i.getProcessoSeletivo();
      if (processo.getTitulo().equals("Bolsa de IC")){
      
      }
    }
  }
}
