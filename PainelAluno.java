import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;

public class PainelAluno extends JPanel {
  private final UniSelect uniSelect;
  private final Aluno aluno;
  private final JPanel processosCards;
  private final JPanel inscricoesCards;

  public PainelAluno(UniSelect uniSelect, Aluno aluno) {
    super(new BorderLayout(8, 8));
    this.uniSelect = uniSelect;
    this.aluno = aluno;
    setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

    processosCards = criarPainelCards();
    inscricoesCards = criarPainelCards();
    JTabbedPane abas = new JTabbedPane();
    abas.addTab("Processos Abertos", new JScrollPane(processosCards));
    abas.addTab("Minhas Inscrições", new JScrollPane(inscricoesCards));
    add(abas, BorderLayout.CENTER);
    atualizarCards();
  }

  private JPanel criarPainelCards() {
    JPanel painel = new JPanel();
    painel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
    painel.setLayout(new LayoutFluxo(FlowLayout.LEFT, 18, 18));
    painel.setBackground(new Color(245, 246, 248));
    return painel;
  }

  private CartaoArredondado criarCartaoBase() {
    CartaoArredondado cartao = new CartaoArredondado();
    cartao.setLayout(new BorderLayout(8, 8));
    return cartao;
  }

  private void atualizarCards() {
    processosCards.removeAll();
    for (ProcessoSeletivo processo : processosAbertos()) {
      CartaoArredondado cartao = criarCartaoBase();
      JPanel dados = new JPanel(new GridLayout(0, 1));
      dados.setOpaque(false);
      dados.add(titulo(processo.getTitulo()));
      dados.add(new JLabel("<html><font color='#667085'>"
        + quebrarTexto(descricao(processo), 42) + "</font></html>"));
      dados.add(new JLabel("Vagas disponíveis: " + processo.getVagas()));
      dados.add(new JLabel("<html><font color='#14804A'>● Processo aberto</font></html>"));
      cartao.add(dados, BorderLayout.CENTER);

      JButton inscrever = criarBotao("Inscrever-se");
      inscrever.addActionListener(evento -> inscreverNoProcesso(processo));
      cartao.add(inscrever, BorderLayout.SOUTH);
      processosCards.add(cartao);
    }
    if (processosCards.getComponentCount() == 0) {
      processosCards.add(new JLabel("Nenhum processo aberto."));
    }

    inscricoesCards.removeAll();
    for (Inscricao inscricao : aluno.getInscricoes()) {
      if (inscricao != null) {
        ProcessoSeletivo processo = inscricao.getProcessoSeletivo();
        CartaoArredondado cartao = criarCartaoBase();
        JPanel dados = new JPanel(new GridLayout(0, 1));
        dados.setOpaque(false);
        dados.add(titulo(processo.getTitulo()));
        dados.add(new JLabel("<html><font color='#667085'>"
          + quebrarTexto(descricao(processo), 42) + "</font></html>"));
        dados.add(new JLabel("Nota final: " + inscricao.getNotaFinal()));
        dados.add(new JLabel("<html><font color='#344054'>● Status: "
          + inscricao.getStatus() + "</font></html>"));
        cartao.add(dados, BorderLayout.CENTER);
        inscricoesCards.add(cartao);
      }

    }
    if (inscricoesCards.getComponentCount() == 0) {
      inscricoesCards.add(new JLabel("Você ainda não possui inscrições."));
    }
    processosCards.revalidate();
    processosCards.repaint();
    inscricoesCards.revalidate();
    inscricoesCards.repaint();
  }

  private String descricao(ProcessoSeletivo processo) {
    return processo.getDescricao() == null || processo.getDescricao().trim().isEmpty()
      ? "Não informada"
      : processo.getDescricao();
  }

  private JLabel titulo(String texto) {
    JLabel label = new JLabel("<html><font size='+1'><b>" + texto + "</b></font></html>");
    label.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));
    return label;
  }

  private JButton criarBotao(String texto) {
    JButton botao = new JButton(texto);
    botao.setFocusPainted(false);
    botao.setBackground(new Color(24, 94, 224));
    botao.setForeground(Color.WHITE);
    return botao;
  }

  private String quebrarTexto(String texto, int tamanho) {
    if (texto.length() <= tamanho) {
      return texto;
    }
    return texto.substring(0, tamanho) + "...";
  }

  private void inscreverNoProcesso(ProcessoSeletivo processo) {
    if (encontrarInscricao(processo) != null) {
      JOptionPane.showMessageDialog(this, "Você já está inscrito neste processo.", "Inscrição", JOptionPane.INFORMATION_MESSAGE);
      return;
    }
    Documentacao documentacao = encontrarDocumentacao(processo);
    if (documentacao == null) {
      JOptionPane.showMessageDialog(this, "O processo não possui etapa de Documentação.", "Inscrição", JOptionPane.ERROR_MESSAGE);
      return;
    }

    List<String> documentos = new ArrayList<>();
    for (Documentacao.OpcoesDocumentos opcao : documentacao.getDocumentosExigidos()) {
      if (opcao == Documentacao.OpcoesDocumentos.IRA) {
        continue;
      }
      String documento = JOptionPane.showInputDialog(this, "Informe o conteúdo de " + opcao + ":");
      if (documento == null) {
        return;
      }
      documentos.add(documento);
    }

    aluno.inscrever(processo);
    Inscricao inscricao = encontrarInscricao(processo);
    if (inscricao != null) {
      inscricao.enviarDocumentos(documentos.toArray(new String[0]));
    }
    atualizarCards();
    JOptionPane.showMessageDialog(this, "Inscrição realizada com sucesso.", "Inscrição", JOptionPane.INFORMATION_MESSAGE);
  }

  private List<ProcessoSeletivo> processosAbertos() {
    List<ProcessoSeletivo> processos = new ArrayList<>();
    for (ProcessoSeletivo processo : uniSelect.getProcessos()) {
      if (processo.getStatus() == ProcessoSeletivo.StatusProcesso.ABERTO) {
        processos.add(processo);
      }
    }
    return processos;
  }

  private Inscricao encontrarInscricao(ProcessoSeletivo processo) {
    for (Inscricao inscricao : aluno.getInscricoes()) {
      if (inscricao != null && inscricao.getProcessoSeletivo() == processo) {
        return inscricao;
      }
    }
    return null;
  }

  private Documentacao encontrarDocumentacao(ProcessoSeletivo processo) {
    for (Etapa etapa : processo.getEtapas()) {
      if (etapa instanceof Documentacao) {
        return (Documentacao) etapa;
      }
    }
    return null;
  }
}
