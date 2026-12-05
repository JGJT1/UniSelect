import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;

public class PainelAdministrativo extends JPanel {
  private final UniSelect uniSelect;
  private final Consumer<Usuario> usuarioCadastrado;
  private final BooleanSupplier salvarAlteracoes;
  private final JComboBox<ProcessoSeletivo> seletorProcessos = new JComboBox<>();
  private final JComboBox<Avaliador> seletorAvaliadores = new JComboBox<>();
  private final DefaultListModel<Avaliador> modeloVinculos = new DefaultListModel<>();
  private final JList<Avaliador> listaVinculos = new JList<>(modeloVinculos);

  public PainelAdministrativo(UniSelect uniSelect, Consumer<Usuario> usuarioCadastrado,
      BooleanSupplier salvarAlteracoes) {
    super(new BorderLayout(0, 16));
    this.uniSelect = uniSelect;
    this.usuarioCadastrado = usuarioCadastrado;
    this.salvarAlteracoes = salvarAlteracoes;
    setBackground(TemaUniSelect.FUNDO);
    setBorder(BorderFactory.createEmptyBorder(10, 4, 10, 4));

    JPanel conteudo = new JPanel();
    conteudo.setOpaque(false);
    conteudo.setLayout(new BoxLayout(conteudo, BoxLayout.Y_AXIS));
    conteudo.add(criarCartaoCadastro());
    conteudo.add(Box.createVerticalStrut(16));
    conteudo.add(criarCartaoVinculos());

    JScrollPane rolagem = new JScrollPane(conteudo);
    rolagem.setBorder(BorderFactory.createEmptyBorder());
    rolagem.getViewport().setBackground(TemaUniSelect.FUNDO);
    add(rolagem, BorderLayout.CENTER);
    atualizarSeletores();
  }

  private JPanel criarCartaoCadastro() {
    JPanel cartao = criarCartao();
    cartao.setLayout(new BorderLayout(0, 14));
    cartao.add(criarTituloSecao("Cadastrar usuário",
      "Crie um perfil de aluno ou avaliador para uso no sistema."), BorderLayout.NORTH);

    JPanel formulario = new JPanel(new GridBagLayout());
    formulario.setOpaque(false);
    GridBagConstraints c = new GridBagConstraints();
    c.insets = new Insets(5, 5, 5, 12);
    c.anchor = GridBagConstraints.WEST;
    c.fill = GridBagConstraints.HORIZONTAL;
    c.gridx = 0;
    c.gridy = 0;
    c.weightx = 0;
    formulario.add(new JLabel("Tipo de perfil:"), c);
    JComboBox<String> tipo = new JComboBox<>(new String[] {"Aluno", "Avaliador"});
    c.gridx = 1;
    c.weightx = 1;
    formulario.add(tipo, c);

    JTextField nome = new JTextField(24);
    JTextField email = new JTextField(24);
    JPasswordField senha = new JPasswordField(24);
    adicionarCampo(formulario, c, 1, "Nome:", nome);
    adicionarCampo(formulario, c, 2, "E-mail:", email);
    adicionarCampo(formulario, c, 3, "Senha:", senha);

    JButton cadastrar = criarBotaoPrimario("Cadastrar usuário");
    cadastrar.addActionListener(evento ->
      cadastrarUsuario(tipo, nome, email, senha));
    JPanel rodape = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
    rodape.setOpaque(false);
    rodape.add(cadastrar);

    JPanel corpo = new JPanel(new BorderLayout(0, 8));
    corpo.setOpaque(false);
    corpo.add(formulario, BorderLayout.CENTER);
    corpo.add(rodape, BorderLayout.SOUTH);
    cartao.add(corpo, BorderLayout.CENTER);
    return cartao;
  }

  private JPanel criarCartaoVinculos() {
    JPanel cartao = criarCartao();
    cartao.setLayout(new BorderLayout(0, 14));
    cartao.add(criarTituloSecao("Vincular avaliadores a processos",
      "Gerencie quais avaliadores podem visualizar e avaliar cada processo."),
      BorderLayout.NORTH);

    JPanel formulario = new JPanel(new GridBagLayout());
    formulario.setOpaque(false);
    GridBagConstraints c = new GridBagConstraints();
    c.insets = new Insets(5, 5, 5, 10);
    c.anchor = GridBagConstraints.WEST;
    c.fill = GridBagConstraints.HORIZONTAL;
    c.gridx = 0;
    c.gridy = 0;
    c.weightx = 0;
    formulario.add(new JLabel("Processo seletivo:"), c);
    c.gridx = 1;
    c.weightx = 1;
    formulario.add(seletorProcessos, c);

    c.gridx = 0;
    c.gridy = 1;
    c.weightx = 0;
    formulario.add(new JLabel("Avaliador:"), c);
    c.gridx = 1;
    c.weightx = 1;
    formulario.add(seletorAvaliadores, c);

    JButton adicionar = criarBotaoPrimario("Adicionar vínculo");
    adicionar.addActionListener(evento -> adicionarVinculo());
    c.gridx = 2;
    c.gridy = 1;
    c.weightx = 0;
    c.insets = new Insets(5, 0, 5, 5);
    formulario.add(adicionar, c);

    listaVinculos.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
    listaVinculos.setVisibleRowCount(4);
    listaVinculos.setCellRenderer(new DefaultListCellRenderer() {
      @Override
      public java.awt.Component getListCellRendererComponent(JList<?> lista, Object valor,
          int indice, boolean selecionado, boolean foco) {
        super.getListCellRendererComponent(lista, valor, indice, selecionado, foco);
        setText(valor == null ? "" : ((Avaliador) valor).getNome()
          + " — " + ((Avaliador) valor).getEmail());
        return this;
      }
    });
    JScrollPane rolagemVinculos = new JScrollPane(listaVinculos);
    rolagemVinculos.setPreferredSize(new Dimension(400, 110));
    rolagemVinculos.setBorder(BorderFactory.createTitledBorder("Vínculos existentes"));

    JButton remover = criarBotao("Remover selecionados");
    remover.addActionListener(evento -> removerVinculos());
    JPanel rodape = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
    rodape.setOpaque(false);
    rodape.add(remover);

    JPanel corpo = new JPanel(new BorderLayout(0, 8));
    corpo.setOpaque(false);
    corpo.add(formulario, BorderLayout.NORTH);
    corpo.add(rolagemVinculos, BorderLayout.CENTER);
    corpo.add(rodape, BorderLayout.SOUTH);
    cartao.add(corpo, BorderLayout.CENTER);
    seletorProcessos.addActionListener(evento -> atualizarVinculos());
    return cartao;
  }

  private JPanel criarCartao() {
    JPanel cartao = new JPanel();
    cartao.setBackground(TemaUniSelect.BRANCO);
    cartao.setBorder(BorderFactory.createCompoundBorder(
      BorderFactory.createLineBorder(TemaUniSelect.BORDA),
      BorderFactory.createEmptyBorder(18, 20, 18, 20)
    ));
    cartao.setAlignmentX(LEFT_ALIGNMENT);
    return cartao;
  }

  private JPanel criarTituloSecao(String titulo, String descricao) {
    JPanel cabecalho = new JPanel();
    cabecalho.setOpaque(false);
    cabecalho.setLayout(new BoxLayout(cabecalho, BoxLayout.Y_AXIS));
    JLabel tituloLabel = new JLabel(titulo);
    tituloLabel.setForeground(TemaUniSelect.TEXTO);
    tituloLabel.setFont(tituloLabel.getFont().deriveFont(java.awt.Font.BOLD, 18f));
    JLabel descricaoLabel = new JLabel(descricao);
    descricaoLabel.setForeground(TemaUniSelect.TEXTO_SECUNDARIO);
    cabecalho.add(tituloLabel);
    cabecalho.add(Box.createVerticalStrut(5));
    cabecalho.add(descricaoLabel);
    return cabecalho;
  }

  private void adicionarCampo(JPanel formulario, GridBagConstraints c, int linha,
      String rotulo, java.awt.Component campo) {
    c.gridx = 0;
    c.gridy = linha;
    c.weightx = 0;
    c.insets = new Insets(5, 5, 5, 12);
    formulario.add(new JLabel(rotulo), c);
    c.gridx = 1;
    c.weightx = 1;
    formulario.add(campo, c);
  }

  private void cadastrarUsuario(JComboBox<String> tipo, JTextField nome,
      JTextField email, JPasswordField senha) {
    String nomeInformado = nome.getText().trim();
    String emailInformado = email.getText().trim();
    String senhaInformada = new String(senha.getPassword());
    if (nomeInformado.isEmpty() || emailInformado.isEmpty() || senhaInformada.trim().isEmpty()) {
      JOptionPane.showMessageDialog(this, "Preencha nome, e-mail e senha.",
        "Cadastro de usuário", JOptionPane.ERROR_MESSAGE);
      return;
    }

    Usuario usuario = "Aluno".equals(tipo.getSelectedItem())
      ? new Aluno(nomeInformado, emailInformado, senhaInformada)
      : new Avaliador(nomeInformado, emailInformado, senhaInformada);
    try {
      if (usuario instanceof Aluno) {
        uniSelect.addAluno((Aluno) usuario);
      } else {
        uniSelect.addAvaliador((Avaliador) usuario);
      }
    } catch (IllegalArgumentException | IllegalStateException erro) {
      JOptionPane.showMessageDialog(this, erro.getMessage(),
        "Cadastro de usuário", JOptionPane.ERROR_MESSAGE);
      return;
    }

    usuarioCadastrado.accept(usuario);
    boolean salvo = salvarAlteracoes.getAsBoolean();
    nome.setText("");
    email.setText("");
    senha.setText("");
    if (salvo) {
      JOptionPane.showMessageDialog(this,
        "Usuário cadastrado e incluído no seletor do cabeçalho.");
    }
    atualizarSeletores();
  }

  private void adicionarVinculo() {
    ProcessoSeletivo processo = (ProcessoSeletivo) seletorProcessos.getSelectedItem();
    Avaliador avaliador = (Avaliador) seletorAvaliadores.getSelectedItem();
    if (processo == null || avaliador == null) {
      JOptionPane.showMessageDialog(this, "Selecione um processo e um avaliador.",
        "Vínculo de avaliador", JOptionPane.WARNING_MESSAGE);
      return;
    }
    for (Avaliador vinculado : processo.getAvaliadores()) {
      if (vinculado == avaliador) {
        JOptionPane.showMessageDialog(this,
          "Este avaliador já está vinculado a este processo.",
          "Vínculo de avaliador", JOptionPane.WARNING_MESSAGE);
        return;
      }
    }
    processo.addAvaliador(avaliador);
    atualizarVinculos();
    if (salvarAlteracoes.getAsBoolean()) {
      JOptionPane.showMessageDialog(this, "Vínculo de avaliador atualizado.");
    }
  }

  private void removerVinculos() {
    ProcessoSeletivo processo = (ProcessoSeletivo) seletorProcessos.getSelectedItem();
    List<Avaliador> selecionados = new ArrayList<>(listaVinculos.getSelectedValuesList());
    if (processo == null || selecionados.isEmpty()) {
      JOptionPane.showMessageDialog(this, "Selecione ao menos um vínculo para remover.",
        "Vínculo de avaliador", JOptionPane.WARNING_MESSAGE);
      return;
    }
    for (Avaliador avaliador : selecionados) {
      processo.removerAvaliador(avaliador);
    }
    atualizarVinculos();
    if (salvarAlteracoes.getAsBoolean()) {
      JOptionPane.showMessageDialog(this, "Vínculo(s) removido(s).");
    }
  }

  private void atualizarSeletores() {
    ProcessoSeletivo processoSelecionado =
      (ProcessoSeletivo) seletorProcessos.getSelectedItem();
    Avaliador avaliadorSelecionado =
      (Avaliador) seletorAvaliadores.getSelectedItem();
    seletorProcessos.removeAllItems();
    for (ProcessoSeletivo processo : uniSelect.getProcessos()) {
      seletorProcessos.addItem(processo);
    }
    seletorAvaliadores.removeAllItems();
    for (Avaliador avaliador : uniSelect.getAvaliadores()) {
      if (avaliador != null) {
        seletorAvaliadores.addItem(avaliador);
      }
    }
    if (processoSelecionado != null) {
      seletorProcessos.setSelectedItem(processoSelecionado);
    }
    if (avaliadorSelecionado != null) {
      seletorAvaliadores.setSelectedItem(avaliadorSelecionado);
    }
    atualizarVinculos();
  }

  private void atualizarVinculos() {
    modeloVinculos.clear();
    ProcessoSeletivo processo = (ProcessoSeletivo) seletorProcessos.getSelectedItem();
    if (processo != null) {
      for (Avaliador avaliador : processo.getAvaliadores()) {
        modeloVinculos.addElement(avaliador);
      }
    }
  }

  private JButton criarBotao(String texto) {
    JButton botao = new JButton(texto);
    botao.setFocusPainted(false);
    return botao;
  }

  private JButton criarBotaoPrimario(String texto) {
    JButton botao = criarBotao(texto);
    TemaUniSelect.estilizarBotaoPrimario(botao);
    return botao;
  }
}
