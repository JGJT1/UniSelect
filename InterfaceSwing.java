import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

public class InterfaceSwing extends JFrame {
  private final JPanel painelArea;

  public InterfaceSwing(UniSelect uniSelect) {
    super("UniSelect");

    painelArea = new JPanel(new BorderLayout());
    painelArea.add(criarPainelInicial(), BorderLayout.CENTER);

    setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    setLayout(new BorderLayout());
    add(criarBarraNavegacao(uniSelect), BorderLayout.NORTH);
    add(painelArea, BorderLayout.CENTER);
    setSize(700, 450);
    setLocationRelativeTo(null);
  }

  public static void abrir(UniSelect uniSelect) {
    SwingUtilities.invokeLater(() -> {
      InterfaceSwing janela = new InterfaceSwing(uniSelect);
      janela.setVisible(true);
    });
  }

  private JPanel criarBarraNavegacao(UniSelect uniSelect) {
    JPanel barra = new JPanel(new FlowLayout(FlowLayout.LEFT));

    JComboBox<Aluno> selecaoAlunos = new JComboBox<>();
    for (Aluno aluno : uniSelect.getAlunos()) {
      if (aluno != null) {
        selecaoAlunos.addItem(aluno);
      }
    }
    selecaoAlunos.addActionListener(evento -> {
      Aluno aluno = (Aluno) selecaoAlunos.getSelectedItem();
      if (aluno != null) {
        mostrarArea(criarAreaAluno(aluno));
      }
    });

    JComboBox<Avaliador> selecaoAvaliadores = new JComboBox<>();
    for (Avaliador avaliador : uniSelect.getAvaliadores()) {
      if (avaliador != null) {
        selecaoAvaliadores.addItem(avaliador);
      }
    }
    selecaoAvaliadores.addActionListener(evento -> {
      Avaliador avaliador = (Avaliador) selecaoAvaliadores.getSelectedItem();
      if (avaliador != null) {
        mostrarArea(criarAreaAvaliador(avaliador));
      }
    });

    barra.add(new JLabel("Aluno:"));
    barra.add(selecaoAlunos);
    barra.add(new JLabel("Avaliador:"));
    barra.add(selecaoAvaliadores);
    return barra;
  }

  private void mostrarArea(JPanel area) {
    painelArea.removeAll();
    painelArea.add(area, BorderLayout.CENTER);
    painelArea.revalidate();
    painelArea.repaint();
  }

  private JPanel criarPainelInicial() {
    JPanel painel = new JPanel(new BorderLayout());
    painel.add(new JLabel(
      "Selecione um aluno ou avaliador para acessar sua área.",
      SwingConstants.CENTER
    ), BorderLayout.CENTER);
    return painel;
  }

  private JPanel criarAreaAluno(Aluno aluno) {
    return criarAreaUsuario("Área do aluno", aluno.getNome(), aluno.getEmail());
  }

  private JPanel criarAreaAvaliador(Avaliador avaliador) {
    return criarAreaUsuario(
      "Área do avaliador",
      avaliador.getNome(),
      avaliador.getEmail()
    );
  }

  private JPanel criarAreaUsuario(String titulo, String nome, String email) {
    JPanel painel = new JPanel(new BorderLayout(10, 10));
    painel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

    JLabel labelTitulo = new JLabel(titulo + ": " + nome, SwingConstants.CENTER);
    labelTitulo.setFont(new Font(labelTitulo.getFont().getName(), Font.BOLD, 20));
    painel.add(labelTitulo, BorderLayout.NORTH);

    JPanel dados = new JPanel(new GridLayout(0, 1));
    dados.add(new JLabel("Nome: " + nome));
    dados.add(new JLabel("E-mail: " + email));
    painel.add(new JScrollPane(dados), BorderLayout.CENTER);
    return painel;
  }
}
