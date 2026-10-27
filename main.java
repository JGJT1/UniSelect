import java.time.LocalDate;

public class main {
  public static void main(String[] args) {
    Aluno aluno1 = new Aluno("João", "joao@email.com", "senha123");
    Aluno aluno2 = new Aluno("Maria", "maria@email.com", "senha456");
    Aluno[] alunos = {aluno1, aluno2};

    Avaliador avaliador1 = new Avaliador("Carlos", "carlos@email.com", "senha789");
    Avaliador[] avaliadores = {avaliador1};
    
    LocalDate dataInicio = LocalDate.now().minusDays(1);
    LocalDate dataFim = LocalDate.now().plusDays(1);

    Documentacao.OpcoesDocumentos[] documentosExigidos = {
      Documentacao.OpcoesDocumentos.IRA,
      Documentacao.OpcoesDocumentos.HISTORICO,
      Documentacao.OpcoesDocumentos.CV,
      Documentacao.OpcoesDocumentos.CI
    };
    Etapa documentacao = new Documentacao(1, dataInicio, dataFim, documentosExigidos);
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
      if (i == null) {
        continue;
      }

      processo = i.getProcessoSeletivo();
      if (processo.getTitulo().equals("Bolsa de IC")){
        i.enviarDocumentos(new String[]{"histórico lorem ipsum dolor --> IRA - INDIVIDUAL: 9.8010", "cv", "ci"});
      }
    }

    printAll(uniSelect);
  }

  private static void printAll(UniSelect uniSelect) {
    System.out.println("\n========== RESUMO GERAL DO UNSELECT ==========");
    printAlunos(uniSelect);
    printAvaliadores(uniSelect);
    printProcessos(uniSelect);
    System.out.println("========== FIM DO RESUMO ==========");
  }

  private static void printAlunos(UniSelect uniSelect) {
    System.out.println("Alunos cadastrados:");
    for (Aluno aluno : uniSelect.getAlunos()) {
      if (aluno == null) {
        continue;
      }

      System.out.println("- " + aluno.getNome() + " (" + aluno.getEmail() + ")");
      for (Inscricao inscricao : aluno.getInscricoes()) {
        if (inscricao == null) {
          continue;
        }

        System.out.println("  Inscrição: " + inscricao.getProcessoSeletivo().getTitulo()
          + " | status: " + inscricao.getStatus()
          + " | IRA: " + inscricao.getIra()
          + " | documentos: " + inscricao.getConsolidado().keySet());
      }
    }
  }

  private static void printAvaliadores(UniSelect uniSelect) {
    System.out.println("\nAvaliadores cadastrados:");
    for (Avaliador avaliador : uniSelect.getAvaliadores()) {
      if (avaliador == null) {
        continue;
      }

      System.out.println("- " + avaliador.getNome() + " (" + avaliador.getEmail() + ")");
    }
  }

  private static void printProcessos(UniSelect uniSelect) {
    System.out.println("\nProcessos seletivos:");
    for (ProcessoSeletivo processoVisivel : uniSelect.getProcessos()) {
      if (processoVisivel == null) {
        continue;
      }

      System.out.println("- " + processoVisivel.getTitulo()
        + " | status: " + processoVisivel.getStatus()
        + " | vagas: " + processoVisivel.getVagas());
      System.out.println("  Descrição: " + processoVisivel.getDescricao());

      System.out.println("  Etapas:");
      for (Etapa etapa : processoVisivel.getEtapas()) {
        if (etapa == null) {
          continue;
        }

        String etapaAtual = processoVisivel.getEtapaAtual() == etapa ? " (ATIVA)" : "";
        System.out.println("  - " + etapa.getNome() + etapaAtual
          + " | período: " + etapa.getDataInicio() + " até " + etapa.getDataFim()
          + " | peso: " + etapa.getPeso());
      }

      System.out.println("  Inscrições recebidas:");
      for (Inscricao inscricao : processoVisivel.getInscricoes()) {
        if (inscricao == null) {
          continue;
        }

        System.out.println("  - " + inscricao.getAluno().getNome()
          + " | status: " + inscricao.getStatus()
          + " | documentos: " + inscricao.getConsolidado().keySet());
      }
    }
  }
}
