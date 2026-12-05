import java.io.IOException;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.MatteBorder;

public class MainFrame extends JFrame {
  private final UniSelect uniSelect;
  private final JPanel areaCentral;
  private final JPanel navegacao;
  private final JPanel perfil;
  private final List<javax.swing.JButton> botoesNavegacao = new ArrayList<>();
  private UsuarioMock usuarioAtual;
  private JComboBox<UsuarioMock> usuarios;
  private boolean atualizandoData;
  private JLabel tituloCabecalho;
  private JLabel subtituloCabecalho;

  public MainFrame(UniSelect uniSelect) {
    super("UniSelect");
    this.uniSelect = uniSelect;
    this.areaCentral = new JPanel(new BorderLayout());
    this.navegacao = new JPanel();
    this.perfil = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));

    setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    getContentPane().setBackground(TemaUniSelect.FUNDO);
    setLayout(new BorderLayout());

    add(criarNavegacaoLateral(), BorderLayout.WEST);
    JPanel areaTrabalho = new JPanel(new BorderLayout());
    areaTrabalho.add(criarCabecalho(), BorderLayout.NORTH);
    areaCentral.setBackground(TemaUniSelect.FUNDO);
    areaCentral.setBorder(BorderFactory.createEmptyBorder(26, 30, 30, 30));
    areaCentral.add(criarPainelInicial(), BorderLayout.CENTER);
    areaTrabalho.add(areaCentral, BorderLayout.CENTER);
    add(areaTrabalho, BorderLayout.CENTER);

    setMinimumSize(new Dimension(780, 560));
    setSize(1100, 720);
    setLocationRelativeTo(null);
  }

  public static void abrir(UniSelect uniSelect) {
    SwingUtilities.invokeLater(() -> new MainFrame(uniSelect).setVisible(true));
  }

  private JPanel criarNavegacaoLateral() {
    JPanel barraLateral = new JPanel();
    barraLateral.setLayout(new BoxLayout(barraLateral, BoxLayout.Y_AXIS));
    barraLateral.setBackground(TemaUniSelect.BRANCO);
    barraLateral.setBorder(new MatteBorder(0, 0, 0, 1, TemaUniSelect.BORDA));
    barraLateral.setPreferredSize(new Dimension(230, 0));
    barraLateral.setMinimumSize(new Dimension(190, 0));

    JPanel marca = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
    marca.setOpaque(false);
    marca.setBorder(BorderFactory.createEmptyBorder(25, 18, 30, 12));
    JLabel icone = new JLabel("U", SwingConstants.CENTER);
    icone.setOpaque(true);
    icone.setBackground(TemaUniSelect.ROXO);
    icone.setForeground(Color.WHITE);
    icone.setFont(icone.getFont().deriveFont(Font.BOLD, 18f));
    icone.setPreferredSize(new Dimension(36, 36));
    JLabel nome = new JLabel("UniSelect");
    nome.setForeground(TemaUniSelect.TEXTO);
    nome.setFont(nome.getFont().deriveFont(Font.BOLD, 17f));
    marca.add(icone);
    marca.add(nome);
    barraLateral.add(marca);

    JLabel secao = new JLabel("NAVEGAÇÃO");
    secao.setForeground(TemaUniSelect.TEXTO_SECUNDARIO);
    secao.setFont(secao.getFont().deriveFont(Font.BOLD, 10f));
    secao.setBorder(BorderFactory.createEmptyBorder(0, 22, 10, 10));
    secao.setAlignmentX(LEFT_ALIGNMENT);
    barraLateral.add(secao);

    navegacao.setLayout(new BoxLayout(navegacao, BoxLayout.Y_AXIS));
    navegacao.setOpaque(false);
    navegacao.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
    navegacao.setAlignmentX(LEFT_ALIGNMENT);
    barraLateral.add(navegacao);
    barraLateral.add(Box.createVerticalGlue());

    perfil.setOpaque(false);
    perfil.setBorder(BorderFactory.createCompoundBorder(
      new MatteBorder(1, 0, 0, 0, TemaUniSelect.BORDA),
      BorderFactory.createEmptyBorder(16, 16, 18, 12)
    ));
    perfil.setPreferredSize(new Dimension(230, 69));
    perfil.setMaximumSize(new Dimension(Integer.MAX_VALUE, 69));
    perfil.setAlignmentX(LEFT_ALIGNMENT);
    barraLateral.add(perfil);
    atualizarPerfil(null);
    return barraLateral;
  }

  private JPanel criarCabecalho() {
    JPanel cabecalho = new JPanel(new BorderLayout(16, 0));
    cabecalho.setBackground(TemaUniSelect.BRANCO);
    cabecalho.setBorder(BorderFactory.createCompoundBorder(
      new MatteBorder(0, 0, 1, 0, TemaUniSelect.BORDA),
      BorderFactory.createEmptyBorder(12, 30, 12, 30)
    ));

    JPanel titulo = new JPanel();
    titulo.setOpaque(false);
    titulo.setLayout(new BoxLayout(titulo, BoxLayout.Y_AXIS));
    tituloCabecalho = new JLabel("Painel administrativo");
    tituloCabecalho.setForeground(TemaUniSelect.TEXTO);
    tituloCabecalho.setFont(tituloCabecalho.getFont().deriveFont(Font.BOLD, 16f));
    subtituloCabecalho = new JLabel("Gestão de usuários e processos seletivos");
    subtituloCabecalho.setForeground(TemaUniSelect.TEXTO_SECUNDARIO);
    subtituloCabecalho.setFont(subtituloCabecalho.getFont().deriveFont(11f));
    titulo.add(tituloCabecalho);
    titulo.add(Box.createVerticalStrut(3));
    titulo.add(subtituloCabecalho);
    cabecalho.add(titulo, BorderLayout.WEST);

    JPanel controles = new JPanel(new FlowLayout(FlowLayout.RIGHT, 16, 0));
    controles.setOpaque(false);

    JPanel controleData = new JPanel(new GridLayout(0, 1, 0, 4));
    controleData.setOpaque(false);
    JLabel legendaData = new JLabel("DATA DO SISTEMA");
    legendaData.setForeground(TemaUniSelect.TEXTO_SECUNDARIO);
    legendaData.setFont(legendaData.getFont().deriveFont(Font.BOLD, 9f));
    JSpinner seletorData = new JSpinner(new javax.swing.SpinnerDateModel(
      paraDate(DataSistema.hoje()), null, null, Calendar.DAY_OF_MONTH));
    JSpinner.DateEditor editorData = new JSpinner.DateEditor(seletorData, "dd/MM/yyyy");
    seletorData.setEditor(editorData);
    editorData.getTextField().setColumns(9);
    JButton dataReal = new JButton("Hoje");
    dataReal.setFocusPainted(false);
    JPanel linhaData = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
    linhaData.setOpaque(false);
    linhaData.add(seletorData);
    linhaData.add(dataReal);
    controleData.add(legendaData);
    controleData.add(linhaData);
    seletorData.addChangeListener(evento -> {
      if (atualizandoData) {
        return;
      }
      Date dataEscolhida = (Date) seletorData.getValue();
      LocalDate localDate = dataEscolhida.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
      DataSistema.definirData(localDate);
      recarregarUsuarioSelecionado();
    });
    dataReal.addActionListener(evento -> {
      DataSistema.usarDataReal();
      atualizandoData = true;
      seletorData.setValue(paraDate(LocalDate.now()));
      atualizandoData = false;
      recarregarUsuarioSelecionado();
    });

    JPanel seletor = new JPanel(new GridLayout(0, 1, 0, 4));
    seletor.setOpaque(false);
    JLabel legenda = new JLabel("USUÁRIO DE DEMONSTRAÇÃO");
    legenda.setForeground(TemaUniSelect.TEXTO_SECUNDARIO);
    legenda.setFont(legenda.getFont().deriveFont(Font.BOLD, 9f));
    usuarios = new JComboBox<>();
    usuarios.addItem(new UsuarioMock("Selecionar perfil...", null));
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
    usuarioAtual = (UsuarioMock) usuarios.getSelectedItem();
    usuarios.addActionListener(evento ->
      trocarUsuario((UsuarioMock) usuarios.getSelectedItem())
    );
    seletor.add(legenda);
    seletor.add(usuarios);
    controles.add(controleData);
    controles.add(seletor);
    cabecalho.add(controles, BorderLayout.EAST);
    return cabecalho;
  }

  private void trocarUsuario(UsuarioMock selecao) {
    usuarioAtual = selecao;
    areaCentral.removeAll();
    navegacao.removeAll();
    botoesNavegacao.clear();

    if (selecao == null || selecao.usuario == null) {
      tituloCabecalho.setText("Painel administrativo");
      subtituloCabecalho.setText("Gestão de usuários e processos seletivos");
      areaCentral.add(criarPainelInicial(), BorderLayout.CENTER);
      atualizarPerfil(null);
    } else if (selecao.usuario instanceof Aluno) {
      Aluno aluno = (Aluno) selecao.usuario;
      PainelAluno painelAluno = new PainelAluno(uniSelect, aluno, this::salvarEstado);
      tituloCabecalho.setText("Área do candidato");
      subtituloCabecalho.setText("Acompanhe processos e inscrições");
      areaCentral.add(painelAluno, BorderLayout.CENTER);
      adicionarRotuloNavegacao("CANDIDATO");
      adicionarBotaoNavegacao("Processos seletivos", painelAluno::mostrarProcessos, true);
      adicionarBotaoNavegacao("Minhas inscrições", painelAluno::mostrarMinhasInscricoes, false);
      atualizarPerfil(aluno);
    } else if (selecao.usuario instanceof Avaliador) {
      Avaliador avaliador = (Avaliador) selecao.usuario;
      PainelAvaliador painelAvaliador =
        new PainelAvaliador(uniSelect, avaliador, this::salvarEstado);
      tituloCabecalho.setText("Área do avaliador");
      subtituloCabecalho.setText("Gerencie processos e candidaturas");
      areaCentral.add(painelAvaliador, BorderLayout.CENTER);
      adicionarRotuloNavegacao("AVALIADOR");
      adicionarBotaoNavegacao("Processos seletivos", painelAvaliador::mostrarProcessos, true);
      adicionarBotaoNavegacao("Criar processo", painelAvaliador::mostrarCriacao, false);
      atualizarPerfil(avaliador);
    }

    navegacao.revalidate();
    navegacao.repaint();
    areaCentral.revalidate();
    areaCentral.repaint();
  }

  private void recarregarUsuarioSelecionado() {
    if (usuarioAtual != null) {
      trocarUsuario(usuarioAtual);
    }
  }

  private Date paraDate(LocalDate data) {
    return Date.from(data.atStartOfDay(ZoneId.systemDefault()).toInstant());
  }

  private void adicionarRotuloNavegacao(String texto) {
    JLabel rotulo = new JLabel(texto);
    rotulo.setForeground(TemaUniSelect.TEXTO_SECUNDARIO);
    rotulo.setFont(rotulo.getFont().deriveFont(Font.BOLD, 10f));
    rotulo.setBorder(BorderFactory.createEmptyBorder(12, 10, 8, 8));
    rotulo.setAlignmentX(LEFT_ALIGNMENT);
    navegacao.add(rotulo);
  }

  private void adicionarBotaoNavegacao(String texto, Runnable acao, boolean selecionado) {
    javax.swing.JButton botao = new javax.swing.JButton(texto);
    TemaUniSelect.estilizarBotaoNavegacao(botao, selecionado);
    botao.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
    botao.addActionListener(evento -> {
      acao.run();
      for (javax.swing.JButton outro : botoesNavegacao) {
        TemaUniSelect.estilizarBotaoNavegacao(outro, outro == botao);
      }
      navegacao.revalidate();
      navegacao.repaint();
    });
    botoesNavegacao.add(botao);
    navegacao.add(botao);
  }

  private void atualizarPerfil(Usuario usuario) {
    perfil.removeAll();
    if (usuario == null) {
      perfil.add(new JLabel("Nenhum perfil selecionado."), BorderLayout.CENTER);
    } else {
      JLabel avatar = new Avatar(iniciais(usuario.getNome()));
      JPanel dados = new JPanel();
      dados.setOpaque(false);
      dados.setLayout(new BoxLayout(dados, BoxLayout.Y_AXIS));
      JLabel nome = new JLabel(usuario.getNome());
      nome.setForeground(TemaUniSelect.TEXTO);
      nome.setFont(nome.getFont().deriveFont(Font.BOLD, 11f));
      JLabel papel = new JLabel(usuario instanceof Aluno ? "Aluno" : "Avaliador");
      papel.setForeground(TemaUniSelect.TEXTO_SECUNDARIO);
      papel.setFont(papel.getFont().deriveFont(10f));
      dados.add(nome);
      dados.add(Box.createVerticalStrut(4));
      dados.add(papel);
      perfil.add(avatar);
      perfil.add(dados);
    }
    perfil.revalidate();
    perfil.repaint();
  }

  private String iniciais(String nome) {
    String[] partes = nome.trim().split("\\s+");
    if (partes.length == 0 || partes[0].isEmpty()) {
      return "U";
    }

    String primeira = partes[0].substring(0, 1);
    return partes.length > 1
      ? primeira + partes[partes.length - 1].substring(0, 1)
      : primeira;
  }

  private static class Avatar extends JLabel {
    private Avatar(String texto) {
      super(texto, SwingConstants.CENTER);
      setOpaque(false);
      setBackground(TemaUniSelect.ROXO_CLARO);
      setForeground(TemaUniSelect.ROXO);
      setFont(getFont().deriveFont(Font.BOLD, 11f));
      setPreferredSize(new Dimension(34, 34));
      setMinimumSize(new Dimension(34, 34));
      setMaximumSize(new Dimension(34, 34));
    }

    @Override
    protected void paintComponent(Graphics graphics) {
      Graphics2D contexto = (Graphics2D) graphics.create();
      contexto.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
      contexto.setColor(getBackground());
      contexto.fillOval(0, 0, getWidth() - 1, getHeight() - 1);
      contexto.dispose();
      super.paintComponent(graphics);
    }
  }

  private JPanel criarPainelInicial() {
    return new PainelAdministrativo(
      uniSelect, this::adicionarUsuarioSeletor, this::salvarEstado
    );
  }

  private void adicionarUsuarioSeletor(Usuario usuario) {
    for (int indice = 0; indice < usuarios.getItemCount(); indice++) {
      if (usuarios.getItemAt(indice).usuario == usuario) {
        return;
      }
    }
    String tipo = usuario instanceof Aluno ? "Aluno: " : "Avaliador: ";
    usuarios.addItem(new UsuarioMock(tipo + usuario.getNome(), usuario));
  }

  private boolean salvarEstado() {
    try {
      PersistenciaJson.salvar(uniSelect);
      return true;
    } catch (IOException erro) {
      JOptionPane.showMessageDialog(this,
        "Não foi possível salvar os dados locais do UniSelect: " + erro.getMessage(),
        "Erro de persistência", JOptionPane.ERROR_MESSAGE);
      return false;
    }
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
