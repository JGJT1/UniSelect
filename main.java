import java.io.IOException;
import javax.swing.JOptionPane;
import javax.swing.UIManager;

public class Main {
  public static void main(String[] args) {
    try {
      UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
    } catch (Exception erro) {
      System.err.println("Não foi possível aplicar o LookAndFeel do sistema: " + erro.getMessage());
    }

    UniSelect uniSelect;
    try {
      uniSelect = PersistenciaJson.carregar();
    } catch (IOException erro) {
      JOptionPane.showMessageDialog(null,
        "Não foi possível carregar os dados locais do UniSelect: " + erro.getMessage(),
        "Erro de persistência", JOptionPane.ERROR_MESSAGE);
      return;
    }

    if (uniSelect == null) {
      uniSelect = criarDadosDemonstracao();
      try {
        PersistenciaJson.salvar(uniSelect);
      } catch (IOException erro) {
        JOptionPane.showMessageDialog(null,
          "Os dados iniciais foram carregados apenas nesta sessão. "
            + "Não foi possível salvá-los: " + erro.getMessage(),
          "Erro de persistência", JOptionPane.ERROR_MESSAGE);
      }
    }
    MainFrame.abrir(uniSelect);
  }

  private static UniSelect criarDadosDemonstracao() {
    Aluno aluno = new Aluno("João", "joao@email.com", "senha");
    Aluno aluna = new Aluno("Marina Costa", "marina@email.com", "senha");
    Aluno aluno2 = new Aluno("Lucas Almeida", "lucas@email.com", "senha");
    Aluno aluna2 = new Aluno("Ana Beatriz Lima", "ana@email.com", "senha");
    Avaliador avaliador = new Avaliador("Prof. Silva", "silva@email.com", "senha");
    UniSelect uniSelect = new UniSelect(
      new Aluno[] {aluno, aluna, aluno2, aluna2},
      new Avaliador[] {avaliador},
      new ProcessoSeletivo[10]
    );
    Documentacao documentacao = new Documentacao(
      60.0,
      DataSistema.hoje().minusDays(1),
      DataSistema.hoje().plusDays(15),
      new Documentacao.OpcoesDocumentos[] {
        Documentacao.OpcoesDocumentos.IRA,
        Documentacao.OpcoesDocumentos.HISTORICO,
        Documentacao.OpcoesDocumentos.CV,
        Documentacao.OpcoesDocumentos.CI
      }
    );
    documentacao.setNotaMinima(7.0);
    documentacao.setIraMinima(7.0);
    EtapaEntrevista entrevista = new EtapaEntrevista(
      40.0,
      DataSistema.hoje().plusDays(16),
      DataSistema.hoje().plusDays(30)
    );
    entrevista.setNotaMinima(0.0);

    ProcessoSeletivo processo = avaliador.criarProcessoSeletivo(
      "Processo de Bolsas",
      "Processo aberto para teste da interface.",
      2,
      new Etapa[] {documentacao, entrevista}
    );
    uniSelect.addProcesso(processo);
    return uniSelect;
  }
}
