import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTextArea;

public class PainelAluno extends JPanel {
  private final UniSelect uniSelect;
  private final Aluno aluno;
  private final JPanel processosCards;
  private final JPanel inscricoesCards;
  private final JPanel areaConteudo;
  private final CardLayout layoutConteudo;
  private final JPanel areaSecoes;
  private final CardLayout layoutSecoes;
  private String secaoAtual = "abertos";

  public PainelAluno(UniSelect uniSelect, Aluno aluno) {
    super(new BorderLayout(8, 8));
    this.uniSelect = uniSelect;
    this.aluno = aluno;
    setBackground(TemaUniSelect.FUNDO);
    setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

    layoutConteudo = new CardLayout();
    areaConteudo = new JPanel(layoutConteudo);
    processosCards = criarPainelCards();
    inscricoesCards = criarPainelCards();
    layoutSecoes = new CardLayout();
    areaSecoes = new JPanel(layoutSecoes);
    areaSecoes.add(criarSecao("Processos abertos",
      "Oportunidades disponíveis. O domínio ainda não valida o período permitido para inscrição.",
      processosCards), "abertos");
    areaSecoes.add(criarSecao("Minhas inscrições",
      "Acompanhe o status dos processos em que você se inscreveu.", inscricoesCards),
      "inscricoes");
    areaConteudo.add(areaSecoes, "lista");
    add(areaConteudo, BorderLayout.CENTER);
    atualizarCards();
  }

  private JPanel criarPainelCards() {
    JPanel painel = new PainelFluxo();
    painel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
    painel.setBackground(TemaUniSelect.FUNDO);
    return painel;
  }

  private JPanel criarSecao(String titulo, String descricao, JPanel cards) {
    JPanel secao = new JPanel(new BorderLayout(0, 18));
    secao.setBackground(TemaUniSelect.FUNDO);
    JPanel cabecalho = new JPanel();
    cabecalho.setOpaque(false);
    cabecalho.setLayout(new BoxLayout(cabecalho, BoxLayout.Y_AXIS));
    JLabel tituloLabel = new JLabel(titulo);
    TemaUniSelect.estilizarTitulo(tituloLabel);
    JLabel descricaoLabel = new JLabel(descricao);
    descricaoLabel.setForeground(TemaUniSelect.TEXTO_SECUNDARIO);
    cabecalho.add(tituloLabel);
    cabecalho.add(javax.swing.Box.createVerticalStrut(6));
    cabecalho.add(descricaoLabel);
    JScrollPane rolagem = new JScrollPane(cards);
    rolagem.setBorder(BorderFactory.createEmptyBorder());
    rolagem.getViewport().setBackground(TemaUniSelect.FUNDO);
    secao.add(cabecalho, BorderLayout.NORTH);
    secao.add(rolagem, BorderLayout.CENTER);
    return secao;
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
      JPanel dados = dadosProcesso(processo);
      cartao.add(dados, BorderLayout.CENTER);
      JButton inscrever = criarBotao("Inscrever-se");
      TemaUniSelect.estilizarBotaoPrimario(inscrever);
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
        JPanel dados = dadosProcesso(processo);
        dados.add(new JLabel("Nota final: não calculada pelo modelo atual"));
        dados.add(new JLabel("Status: " + inscricao.getStatus()));
        cartao.add(dados, BorderLayout.CENTER);
        JButton detalhes = criarBotao("Ver detalhes");
        detalhes.addActionListener(evento -> abrirDetalhes(inscricao));
        cartao.add(detalhes, BorderLayout.SOUTH);
        inscricoesCards.add(cartao);
      }
    }
    if (inscricoesCards.getComponentCount() == 0) {
      inscricoesCards.add(new JLabel("Você ainda não possui inscrições."));
    }
    atualizarPainel(processosCards);
    atualizarPainel(inscricoesCards);
  }

  private JPanel dadosProcesso(ProcessoSeletivo processo) {
    JPanel dados = new JPanel(new GridLayout(0, 1));
    dados.setOpaque(false);
    dados.add(titulo(processo.getTitulo()));
    dados.add(new JLabel("<html><font color='#667085'>"
      + quebrarTexto(descricao(processo), 42) + "</font></html>"));
    dados.add(new JLabel("Vagas disponíveis: " + processo.getVagas()));
    dados.add(new JLabel("Status: " + processo.getStatus()));
    return dados;
  }

  private void abrirDetalhes(Inscricao inscricao) {
    ProcessoSeletivo processo = inscricao.getProcessoSeletivo();
    JPanel detalhes = new JPanel(new BorderLayout(12, 12));
    detalhes.setBackground(TemaUniSelect.FUNDO);
    detalhes.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

    JPanel cabecalho = new JPanel(new BorderLayout());
    cabecalho.setOpaque(false);
    JButton voltar = criarBotao("Voltar");
    voltar.addActionListener(evento -> mostrarLista());
    cabecalho.add(voltar, BorderLayout.WEST);
    cabecalho.add(titulo(processo.getTitulo()), BorderLayout.CENTER);
    detalhes.add(cabecalho, BorderLayout.NORTH);

    JPanel conteudo = new JPanel();
    conteudo.setOpaque(false);
    conteudo.setLayout(new BoxLayout(conteudo, BoxLayout.Y_AXIS));
    conteudo.add(new JLabel("Descrição: " + descricao(processo)));
    conteudo.add(new JLabel("Status da inscrição: " + inscricao.getStatus()));
    conteudo.add(new JLabel("Nota final: não calculada pelo modelo atual"));
    conteudo.add(criarEtapas(processo, inscricao));

    Etapa etapaAtual = processo.getEtapaAtual();
    if (etapaAtual instanceof Documentacao) {
      conteudo.add(criarDocumentos(inscricao));
    } else if (etapaAtual == null) {
      conteudo.add(new JLabel("O domínio não identificou uma etapa ativa para a data atual."));
    }
    JScrollPane rolagem = new JScrollPane(conteudo);
    rolagem.setBorder(BorderFactory.createEmptyBorder());
    rolagem.getViewport().setBackground(TemaUniSelect.FUNDO);
    detalhes.add(rolagem, BorderLayout.CENTER);
    removerCard(areaConteudo, "detalhes-aluno");
    detalhes.setName("detalhes-aluno");
    areaConteudo.add(detalhes, "detalhes-aluno");
    layoutConteudo.show(areaConteudo, "detalhes-aluno");
    revalidate();
    repaint();
  }

  private JPanel criarEtapas(ProcessoSeletivo processo, Inscricao inscricao) {
    JPanel painel = new JPanel();
    painel.setLayout(new BoxLayout(painel, BoxLayout.Y_AXIS));
    painel.setBackground(TemaUniSelect.BRANCO);
    painel.setBorder(BorderFactory.createTitledBorder("Etapas"));
    int indice = 1;
    for (Etapa etapa : processo.getEtapas()) {
      if (etapa == null) {
        continue;
      }
      boolean atual = etapa == processo.getEtapaAtual();
      JPanel linha = new JPanel(new BorderLayout(12, 0));
      linha.setOpaque(true);
      linha.setBackground(atual ? TemaUniSelect.ROXO_CLARO : TemaUniSelect.BRANCO);
      linha.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
      JLabel numero = new JLabel(String.valueOf(indice++), JLabel.CENTER);
      numero.setOpaque(true);
      numero.setBackground(atual ? TemaUniSelect.ROXO : TemaUniSelect.FUNDO);
      numero.setForeground(atual ? Color.WHITE : TemaUniSelect.TEXTO_SECUNDARIO);
      numero.setBorder(BorderFactory.createEmptyBorder(5, 9, 5, 9));
      JPanel descricaoEtapa = new JPanel(new GridLayout(0, 1, 3, 3));
      descricaoEtapa.setOpaque(false);
      descricaoEtapa.add(new JLabel(etapa.getNome() + (atual ? "  •  ETAPA ATUAL" : "")));
      descricaoEtapa.add(new JLabel("Período: " + etapa.getDataInicioFormatada()
        + " até " + etapa.getDataFimFormatada()));
      descricaoEtapa.add(new JLabel("Nota: " + notaDaEtapa(inscricao, etapa)));
      if (etapa instanceof Documentacao) {
        descricaoEtapa.add(new JLabel("Nota mínima da etapa: " + etapa.getNotaMinima()));
        descricaoEtapa.add(new JLabel("Nota mínima do IRA: " + etapa.getNotaMinima()
          + " (o modelo reutiliza o limite da etapa)"));
      }
      linha.add(numero, BorderLayout.WEST);
      linha.add(descricaoEtapa, BorderLayout.CENTER);
      linha.setAlignmentX(LEFT_ALIGNMENT);
      painel.add(linha);
      painel.add(javax.swing.Box.createVerticalStrut(6));
    }
    return painel;
  }

  private JPanel criarDocumentos(Inscricao inscricao) {
    JTabbedPane documentos = new JTabbedPane();
    adicionarDocumento(documentos, inscricao, Documentacao.OpcoesDocumentos.HISTORICO);
    adicionarDocumento(documentos, inscricao, Documentacao.OpcoesDocumentos.CV);
    adicionarDocumento(documentos, inscricao, Documentacao.OpcoesDocumentos.CI);
    JPanel painel = new JPanel(new BorderLayout());
    painel.setBorder(BorderFactory.createTitledBorder("Documentos da etapa atual"));
    painel.add(documentos, BorderLayout.CENTER);
    return painel;
  }

  private void adicionarDocumento(JTabbedPane abas, Inscricao inscricao,
      Documentacao.OpcoesDocumentos opcao) {
    JTextArea texto = new JTextArea(documentoTexto(inscricao, opcao));
    texto.setEditable(false);
    texto.setLineWrap(true);
    texto.setWrapStyleWord(true);
    abas.addTab(nomeDocumento(opcao), new JScrollPane(texto));
  }

  private String documentoTexto(Inscricao inscricao, Documentacao.OpcoesDocumentos opcao) {
    Map<String, Double> documento = inscricao.getConsolidado().get(opcao);
    if (documento == null || documento.isEmpty()) {
      return "Nenhum documento enviado.";
    }
    return documento.keySet().iterator().next();
  }

  private String notaDaEtapa(Inscricao inscricao, Etapa etapa) {
    double[] notas = inscricao.getNotasPorEtapa().get(etapa);
    return notas == null || notas.length == 0 ? "Ainda não avaliada" : String.valueOf(notas[0]);
  }

  private void mostrarLista() {
    layoutConteudo.show(areaConteudo, "lista");
    layoutSecoes.show(areaSecoes, secaoAtual);
    atualizarCards();
    revalidate();
    repaint();
  }

  private void atualizarPainel(JPanel painel) {
    painel.revalidate();
    painel.repaint();
  }

  public void mostrarProcessosAbertos() {
    mostrarSecao("abertos");
  }

  public void mostrarMinhasInscricoes() {
    mostrarSecao("inscricoes");
  }

  private void mostrarSecao(String secao) {
    secaoAtual = secao;
    layoutConteudo.show(areaConteudo, "lista");
    layoutSecoes.show(areaSecoes, secao);
    atualizarCards();
    revalidate();
    repaint();
  }

  private void removerCard(JPanel area, String nome) {
    for (java.awt.Component componente : area.getComponents()) {
      if (nome.equals(componente.getName())) {
        area.remove(componente);
      }
    }
  }

  private String nomeDocumento(Documentacao.OpcoesDocumentos opcao) {
    return opcao == Documentacao.OpcoesDocumentos.HISTORICO ? "Histórico" : opcao.toString();
  }

  private String descricao(ProcessoSeletivo processo) {
    return processo.getDescricao() == null || processo.getDescricao().trim().isEmpty()
      ? "Não informada" : processo.getDescricao();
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
    return texto.length() <= tamanho ? texto : texto.substring(0, tamanho) + "...";
  }

  private void inscreverNoProcesso(ProcessoSeletivo processo) {
    if (encontrarInscricao(processo) != null) {
      JOptionPane.showMessageDialog(this, "Você já está inscrito neste processo.");
      return;
    }
    Documentacao documentacao = encontrarDocumentacao(processo);
    if (documentacao == null) {
      JOptionPane.showMessageDialog(this, "O processo não possui etapa de Documentação.",
        "Inscrição", JOptionPane.ERROR_MESSAGE);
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
    JOptionPane.showMessageDialog(this, "Inscrição realizada com sucesso.");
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
