import java.time.LocalDate;
import javax.swing.UIManager;

public class Main {
  public static void main(String[] args) {
    try {
      UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
    } catch (Exception erro) {
      System.err.println("Não foi possível aplicar o LookAndFeel do sistema: " + erro.getMessage());
    }

    Aluno aluno = new Aluno("João", "joao@email.com", "senha");
    Avaliador avaliador = new Avaliador("Prof. Silva", "silva@email.com", "senha");
    UniSelect uniSelect = new UniSelect(
      new Aluno[] {aluno},
      new Avaliador[] {avaliador},
      new ProcessoSeletivo[10]
    );

    Documentacao documentacao = new Documentacao(
      1.0,
      LocalDate.now().minusDays(1),
      LocalDate.now().plusDays(30),
      new Documentacao.OpcoesDocumentos[] {
        Documentacao.OpcoesDocumentos.IRA,
        Documentacao.OpcoesDocumentos.HISTORICO,
        Documentacao.OpcoesDocumentos.CV,
        Documentacao.OpcoesDocumentos.CI
      }
    );
    documentacao.setNotaMinima(7.0);

    ProcessoSeletivo processo = avaliador.criarProcessoSeletivo(
      "Processo de Bolsas",
      "Processo aberto para teste da interface.",
      5,
      new Etapa[] {documentacao},
      ProcessoSeletivo.StatusProcesso.ABERTO
    );
    uniSelect.addProcesso(processo);
    MainFrame.abrir(uniSelect);
  }
}

class main {
  public static void main(String[] args) {
    Main.main(args);
  }
}
