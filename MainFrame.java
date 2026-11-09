import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Dimension;
import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

public class MainFrame extends JFrame {
  private static final String INICIAL = "inicial";
  private final UniSelect uniSelect;
  private final JPanel areaCentral;
  private final CardLayout cardLayout;

  public MainFrame(UniSelect uniSelect) {
    super("UniSelect");
    this.uniSelect = uniSelect;
    this.cardLayout = new CardLayout();
    this.areaCentral = new JPanel(cardLayout);
    this.areaCentral.setBackground(Color.WHITE);
    getContentPane().setBackground(Color.WHITE);

    setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    setLayout(new BorderLayout());
    add(criarCabecalho(), BorderLayout.NORTH);

    areaCentral.add(criarPainelInicial(), INICIAL);
    add(areaCentral, BorderLayout.CENTER);
    setMinimumSize(new Dimension(760, 500));
    setSize(900, 600);
    setLocationRelativeTo(null);
  }

  public static void abrir(UniSelect uniSelect) {
    SwingUtilities.invokeLater(() -> new MainFrame(uniSelect).setVisible(true));
  }

  private JPanel criarCabecalho() {
    JPanel cabecalho = new JPanel(new FlowLayout(FlowLayout.LEFT));
    cabecalho.setBackground(Color.WHITE);
    cabecalho.setBorder(BorderFactory.createEmptyBorder(16, 24, 16, 24));
    cabecalho.add(new JLabel("Usuário:"));

    JComboBox<UsuarioMock> usuarios = new JComboBox<>();
    usuarios.addItem(new UsuarioMock("Selecionar Usuário...", null));
    for (Aluno aluno : uniSelect.getAlunos()) {
      if (aluno != null) {
        usuarios.addItem(new UsuarioMock("Aluno: " + aluno.getNome(), aluno));
      }
    }
    for (Avaliador avaliador : uniSelect.getAvaliadores()) {
      if (avaliador != null) {
        usuarios.addItem(new UsuarioMock("Avaliador: " + avaliador.getNome(), avaliador));
      }
    }

    usuarios.addActionListener(evento -> trocarUsuario((UsuarioMock) usuarios.getSelectedItem()));
    cabecalho.add(usuarios);
    return cabecalho;
  }

  private void trocarUsuario(UsuarioMock usuario) {
    if (usuario == null || usuario.usuario == null) {
      cardLayout.show(areaCentral, INICIAL);
    } else if (usuario.usuario instanceof Aluno) {
      String chave = "aluno-" + System.identityHashCode(usuario.usuario);
      areaCentral.add(new PainelAluno(uniSelect, (Aluno) usuario.usuario), chave);
      cardLayout.show(areaCentral, chave);
    } else {
      String chave = "avaliador-" + System.identityHashCode(usuario.usuario);
      areaCentral.add(new PainelAvaliador(uniSelect, (Avaliador) usuario.usuario), chave);
      cardLayout.show(areaCentral, chave);
    }
  }

  private JPanel criarPainelInicial() {
    JPanel painel = new JPanel(new BorderLayout());
    painel.setBackground(Color.WHITE);
    painel.setBorder(BorderFactory.createEmptyBorder(32, 24, 32, 24));
    painel.add(new JLabel("Selecione um usuário para começar.", JLabel.CENTER), BorderLayout.CENTER);
    return painel;
  }

  private static class UsuarioMock {
    private final String descricao;
    private final Usuario usuario;

    private UsuarioMock(String descricao, Usuario usuario) {
      this.descricao = descricao;
      this.usuario = usuario;
    }

    @Override
    public String toString() {
      return descricao;
    }
  }
}
