import java.time.LocalDate;
import java.util.Arrays;
import java.util.Map;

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
    documentacao.setNotaMinima(7.0);
    Etapa[] etapas = {documentacao};

    UniSelect uniSelect = new UniSelect(alunos, avaliadores, new ProcessoSeletivo[10]);

    ProcessoSeletivo processo = avaliador1.criarProcessoSeletivo(
      "Bolsa de IC",
      "Descrição da bolsa de IC",
      1,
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

    for (ProcessoSeletivo processoAvaliador : avaliador1.getProcessosSeletivos()) {
      if (processoAvaliador == null){
        continue;
      }
      for (Inscricao i: processoAvaliador.getInscricoes()){
        if (i == null) {
          continue;
        }

        if (i.getAluno().equals(aluno1)){
          avaliador1.avaliarInscricao(i, new double[]{9.8, 8.5, 7.0});
        }
      }

    }

    printAll(uniSelect);
    InterfaceSwing.abrir(uniSelect);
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
        printNotasPorDocumento(inscricao);
        printNotasPorEtapa(inscricao);
      }
    }
  }

  private static void printNotasPorDocumento(Inscricao inscricao) {
    System.out.println("    Notas por documento:");
    for (Map.Entry<Documentacao.OpcoesDocumentos, Map<String, Double>> documento : inscricao.getConsolidado().entrySet()) {
      if (documento.getKey() == Documentacao.OpcoesDocumentos.IRA) {
        System.out.println("    - IRA (extraído do histórico): " + inscricao.getIra());
        continue;
      }

      if (documento.getValue().isEmpty()) {
        System.out.println("    - " + documento.getKey() + ": não enviado");
        continue;
      }

      for (Map.Entry<String, Double> informacao : documento.getValue().entrySet()) {
        System.out.println("    - " + documento.getKey()
          + " (" + informacao.getKey() + "): " + informacao.getValue());
      }
    }
  }

  private static void printNotasPorEtapa(Inscricao inscricao) {
    if (inscricao.getNotasPorEtapa().isEmpty()) {
      System.out.println("    Notas por etapa: ainda não avaliadas");
      return;
    }

    System.out.println("    Notas por etapa:");
    for (Etapa etapa : inscricao.getProcessoSeletivo().getEtapas()) {
      if (etapa == null) {
        continue;
      }

      double[] notas = inscricao.getNotasPorEtapa().get(etapa);
      if (notas == null) {
        System.out.println("    - " + etapa.getNome() + ": ainda não avaliada");
      } else {
        System.out.println("    - " + etapa.getNome() + ": " + Arrays.toString(notas));
      }
    }
  }
}
