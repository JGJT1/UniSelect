import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

public class PainelAvaliador extends JPanel {
  private final UniSelect uniSelect;
  private final Avaliador avaliador;
  private final JPanel processosCards;
  private final JPanel areaInterna;
  private final List<ProcessoSeletivo> processosDoAvaliador = new ArrayList<>();

  public PainelAvaliador(UniSelect uniSelect, Avaliador avaliador) {
    super(new BorderLayout(8, 8));
    this.uniSelect = uniSelect;
    this.avaliador = avaliador;
    setBackground(Color.WHITE);
    setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

    JTabbedPane abas = new JTabbedPane();
    processosCards = criarPainelCards();
    areaInterna = new JPanel(new BorderLayout());
    abas.addTab("Gerenciar Processos", new JScrollPane(processosCards));
    abas.addTab("Criar Processo", criarAbaCriacao());
    add(abas, BorderLayout.CENTER);
    atualizarProcessos();
  }

  private JPanel criarPainelCards() {
    JPanel painel = new JPanel();
    painel.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
    painel.setLayout(new LayoutFluxo(FlowLayout.LEFT, 18, 18));
    painel.setBackground(new Color(245, 246, 248));
    return painel;
  }

  private CartaoArredondado criarCartaoBase() {
    CartaoArredondado cartao = new CartaoArredondado();
    cartao.setLayout(new BorderLayout(8, 8));
    cartao.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
    return cartao;
  }

  private void atualizarProcessos() {
    processosDoAvaliador.clear();
    processosCards.removeAll();
    for (ProcessoSeletivo processo : avaliador.getProcessosSeletivos()) {
      if (processo != null) {
        processosDoAvaliador.add(processo);
        CartaoArredondado cartao = criarCartaoBase();
        JPanel dados = new JPanel(new GridLayout(0, 1));
        dados.setOpaque(false);
        dados.add(titulo(processo.getTitulo()));
        dados.add(new JLabel("<html><font color='#667085'>"
          + quebrarTexto(descricao(processo), 42) + "</font></html>"));
        dados.add(new JLabel("Vagas: " + processo.getVagas()));
        dados.add(new JLabel("<html><font color='#14804A'>● " + processo.getStatus() + "</font></html>"));
        cartao.add(dados, BorderLayout.CENTER);
        JButton entrar = criarBotao("Entrar no processo");
        entrar.addActionListener(evento -> abrirProcesso(processo));
        cartao.add(entrar, BorderLayout.SOUTH);
        processosCards.add(cartao);
      }
    }
    if (processosCards.getComponentCount() == 0) {
      processosCards.add(new JLabel("Nenhum processo criado por este avaliador."));
    }
    processosCards.revalidate();
    processosCards.repaint();
  }

  private void abrirProcesso(ProcessoSeletivo processo) {
    areaInterna.removeAll();
    JPanel cabecalho = new JPanel(new BorderLayout(8, 8));
    JButton voltar = new JButton("Voltar aos processos");
    voltar.addActionListener(evento -> mostrarListaProcessos());
    cabecalho.add(voltar, BorderLayout.WEST);
    cabecalho.add(new JLabel("<html><b>" + processo.getTitulo() + "</b></html>"), BorderLayout.CENTER);
    areaInterna.add(cabecalho, BorderLayout.NORTH);

    JPanel conteudo = criarPainelCards();
    JPanel resumo = criarCartaoBase();
    JPanel dados = new JPanel(new GridLayout(0, 1));
    dados.setOpaque(false);
    dados.add(new JLabel("Descrição: " + descricao(processo)));
    dados.add(new JLabel("Vagas: " + processo.getVagas()));
    dados.add(new JLabel("Status: " + processo.getStatus()));
    resumo.add(dados, BorderLayout.CENTER);
    conteudo.add(resumo);

    for (Inscricao inscricao : processo.getInscricoes()) {
      if (inscricao != null) {
        CartaoArredondado inscricaoCard = criarCartaoBase();
        JPanel dadosInscricao = new JPanel(new GridLayout(0, 1));
        dadosInscricao.setOpaque(false);
        dadosInscricao.add(titulo("Aluno: " + inscricao.getAluno().getNome()));
        dadosInscricao.add(new JLabel("<html><font color='#344054'>● Status: "
          + inscricao.getStatus() + "</font></html>"));
        dadosInscricao.add(new JLabel("Documentos enviados: " + documentosEnviados(inscricao)));
        inscricaoCard.add(dadosInscricao, BorderLayout.CENTER);
        conteudo.add(inscricaoCard);
      }
    }
    if (processo.getInscricoes()[0] == null) {
      conteudo.add(new JLabel("Nenhuma inscrição recebida."));
    }
    areaInterna.add(new JScrollPane(conteudo), BorderLayout.CENTER);
    setLayout(new BorderLayout());
    removeAll();
    add(areaInterna, BorderLayout.CENTER);
    revalidate();
    repaint();
  }

  private void mostrarListaProcessos() {
    removeAll();
    JTabbedPane abas = new JTabbedPane();
    abas.addTab("Gerenciar Processos", new JScrollPane(processosCards));
    abas.addTab("Criar Processo", criarAbaCriacao());
    add(abas, BorderLayout.CENTER);
    revalidate();
    repaint();
  }

  private JPanel criarAbaCriacao() {
    JPanel painel = new JPanel(new GridBagLayout());
    GridBagConstraints c = new GridBagConstraints();
    c.insets = new Insets(5, 5, 5, 5);
    c.anchor = GridBagConstraints.WEST;
    c.fill = GridBagConstraints.HORIZONTAL;

    JTextField titulo = new JTextField(25);
    JTextArea descricao = new JTextArea(4, 25);
    descricao.setLineWrap(true);
    descricao.setWrapStyleWord(true);
    JTextField vagas = new JTextField(8);
    adicionarCampo(painel, c, 0, "Título:", titulo);
    adicionarCampo(painel, c, 1, "Descrição (opcional):", new JScrollPane(descricao));
    adicionarCampo(painel, c, 2, "Vagas:", vagas);

    JButton salvar = new JButton("Salvar");
    c.gridx = 1;
    c.gridy = 3;
    c.fill = GridBagConstraints.NONE;
    painel.add(salvar, c);
    salvar.addActionListener(evento -> salvarProcesso(titulo, descricao, vagas));
    return painel;
  }

  private void adicionarCampo(JPanel painel, GridBagConstraints c, int linha, String rotulo, java.awt.Component campo) {
    c.gridx = 0;
    c.gridy = linha;
    painel.add(new JLabel(rotulo), c);
    c.gridx = 1;
    painel.add(campo, c);
  }

  private void salvarProcesso(JTextField titulo, JTextArea descricao, JTextField vagas) {
    String nome = titulo.getText().trim();
    int quantidade;
    try {
      quantidade = Integer.parseInt(vagas.getText().trim());
    } catch (NumberFormatException erro) {
      JOptionPane.showMessageDialog(this, "Informe um número válido de vagas.", "Criar processo", JOptionPane.ERROR_MESSAGE);
      return;
    }
    if (nome.isEmpty() || quantidade <= 0) {
      JOptionPane.showMessageDialog(this, "Título e vagas devem ser preenchidos corretamente.", "Criar processo", JOptionPane.ERROR_MESSAGE);
      return;
    }

    Documentacao documentacao = new Documentacao(
      1.0, LocalDate.now().minusDays(1), LocalDate.now().plusDays(30),
      new Documentacao.OpcoesDocumentos[] {
        Documentacao.OpcoesDocumentos.IRA,
        Documentacao.OpcoesDocumentos.HISTORICO,
        Documentacao.OpcoesDocumentos.CV,
        Documentacao.OpcoesDocumentos.CI
      }
    );
    documentacao.setNotaMinima(7.0);
    ProcessoSeletivo processo = avaliador.criarProcessoSeletivo(
      nome, descricao.getText().trim(), quantidade, new Etapa[] {documentacao},
      ProcessoSeletivo.StatusProcesso.ABERTO
    );
    uniSelect.addProcesso(processo);
    titulo.setText("");
    descricao.setText("");
    vagas.setText("");
    atualizarProcessos();
    JOptionPane.showMessageDialog(this, "Processo salvo com etapa de Documentação.", "Criar processo", JOptionPane.INFORMATION_MESSAGE);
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
    return botao;
  }

  private String quebrarTexto(String texto, int tamanho) {
    if (texto.length() <= tamanho) {
      return texto;
    }
    return texto.substring(0, tamanho) + "...";
  }

  private String documentosEnviados(Inscricao inscricao) {
    int quantidade = 0;
    for (java.util.Map<String, Double> documento : inscricao.getConsolidado().values()) {
      if (!documento.isEmpty()) {
        quantidade++;
      }
    }
    return quantidade + " tipo(s)";
  }
}
