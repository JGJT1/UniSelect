import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.BooleanSupplier;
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
  private static final DateTimeFormatter FORMATO_DATA_HORA =
    DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

  private final UniSelect uniSelect;
  private final Aluno aluno;
  private final BooleanSupplier salvarAlteracoes;
  private final JPanel processosCards;
  private final JPanel inscricoesCards;
  private final JPanel areaConteudo;
  private final CardLayout layoutConteudo;
  private final JPanel areaSecoes;
  private final CardLayout layoutSecoes;
  private String secaoAtual = "abertos";

  public PainelAluno(UniSelect uniSelect, Aluno aluno) {
    this(uniSelect, aluno, () -> true);
  }

  public PainelAluno(UniSelect uniSelect, Aluno aluno, BooleanSupplier salvarAlteracoes) {
    super(new BorderLayout(8, 8));
    this.uniSelect = uniSelect;
    this.aluno = aluno;
    this.salvarAlteracoes = salvarAlteracoes;
    setBackground(TemaUniSelect.FUNDO);
    setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

    layoutConteudo = new CardLayout();
    areaConteudo = new JPanel(layoutConteudo);
    processosCards = criarPainelCards();
    inscricoesCards = criarPainelCards();
    layoutSecoes = new CardLayout();
    areaSecoes = new JPanel(layoutSecoes);
    areaSecoes.add(criarSecao("Processos seletivos",
      "Acompanhe os períodos e inscreva-se enquanto a etapa de Documentação estiver aberta.",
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
    for (ProcessoSeletivo processo : processosVisiveis()) {
      CartaoArredondado cartao = criarCartaoBase();
      JPanel dados = dadosProcesso(processo);
      cartao.add(dados, BorderLayout.CENTER);
      boolean jaInscrito = encontrarInscricao(processo) != null;
      JButton inscrever = criarBotao(jaInscrito ? "Inscrição realizada" : "Inscrever-se");
      if (processo.isInscricaoAberta() && !jaInscrito) {
        TemaUniSelect.estilizarBotaoPrimario(inscrever);
        inscrever.addActionListener(evento -> inscreverNoProcesso(processo));
      } else {
        inscrever.setEnabled(false);
        dados.add(new JLabel(jaInscrito
          ? "Você já está inscrito neste processo."
          : processo.getMensagemInscricaoIndisponivel()));
      }
      cartao.add(inscrever, BorderLayout.SOUTH);
      processosCards.add(cartao);
    }
    if (processosCards.getComponentCount() == 0) {
      processosCards.add(new JLabel("Nenhum processo seletivo cadastrado."));
    }

    inscricoesCards.removeAll();
    for (Inscricao inscricao : aluno.getInscricoes()) {
      if (inscricao != null) {
        ProcessoSeletivo processo = inscricao.getProcessoSeletivo();
        CartaoArredondado cartao = criarCartaoBase();
        JPanel dados = dadosProcesso(processo);
        dados.add(new JLabel("Nota final: " + textoNotaFinal(inscricao)));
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
    dados.add(new JLabel("Período: " + processo.getPeriodoFormatado()));
    dados.add(TemaUniSelect.criarRotuloStatusProcesso(processo.getStatus()));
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
    conteudo.add(new JLabel("Nota final: " + textoNotaFinal(inscricao)));
    conteudo.add(criarEtapas(processo, inscricao));

    Etapa etapaAtual = processo.getEtapaAtual();
    if (processo.getEtapaDocumentacao() != null) {
      conteudo.add(criarDocumentos(inscricao));
    }
    if (etapaAtual == null) {
      conteudo.add(new JLabel("Este processo ainda não possui etapas configuradas."));
    }
    if (processo.getEtapaEntrevista() != null) {
      conteudo.add(criarPainelAgendamento(inscricao));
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
        Documentacao documentacao = (Documentacao) etapa;
        descricaoEtapa.add(new JLabel("Nota mínima da etapa: " + etapa.getNotaMinima()));
        descricaoEtapa.add(new JLabel("IRA mínimo: " + documentacao.getIraMinima()));
      }
      linha.add(numero, BorderLayout.WEST);
      linha.add(descricaoEtapa, BorderLayout.CENTER);
      linha.setAlignmentX(LEFT_ALIGNMENT);
      painel.add(linha);
      painel.add(javax.swing.Box.createVerticalStrut(6));
    }
    return painel;
  }

  private JPanel criarPainelAgendamento(Inscricao inscricao) {
    ProcessoSeletivo processo = inscricao.getProcessoSeletivo();
    EtapaEntrevista entrevista = processo.getEtapaEntrevista();
    JPanel painel = new JPanel();
    painel.setLayout(new BoxLayout(painel, BoxLayout.Y_AXIS));
    painel.setBackground(TemaUniSelect.BRANCO);
    painel.setBorder(BorderFactory.createCompoundBorder(
      BorderFactory.createTitledBorder("Agendamento da entrevista"),
      BorderFactory.createEmptyBorder(8, 8, 8, 8)
    ));

    Agendamento agendamentoAtual = entrevista.getAgendamento(inscricao);
    if (agendamentoAtual != null) {
      painel.add(new JLabel("Seu horário: "
        + agendamentoAtual.getDataHora().format(FORMATO_DATA_HORA)));
    }

    if (!processo.isAtivo()) {
      painel.add(new JLabel("O processo está encerrado; os horários não podem ser alterados."));
      return painel;
    }
    if (inscricao.getStatus() == Inscricao.StatusIncricao.DESCLASSIFICADO) {
      painel.add(new JLabel("Você foi desclassificado e não pode agendar a entrevista."));
      return painel;
    }
    if (!inscricao.isElegivelParaEntrevista()) {
      painel.add(new JLabel("O agendamento será liberado após a aprovação na documentação e no IRA."));
      return painel;
    }

    List<Agendamento> horariosDisponiveis = new ArrayList<>();
    for (Agendamento horario : entrevista.getAgendamentos()) {
      if (horario.isDisponivel()
          && !horario.getDataHora().toLocalDate().isBefore(DataSistema.hoje())) {
        horariosDisponiveis.add(horario);
      }
    }
    horariosDisponiveis.sort(Comparator.comparing(Agendamento::getDataHora));
    if (horariosDisponiveis.isEmpty()) {
      painel.add(new JLabel(agendamentoAtual == null
        ? "Não há horários disponíveis no momento."
        : "Não há outros horários disponíveis para troca."));
      return painel;
    }

    for (Agendamento horario : horariosDisponiveis) {
      JPanel linha = new JPanel(new BorderLayout(8, 0));
      linha.setOpaque(false);
      linha.add(new JLabel(horario.getDataHora().format(FORMATO_DATA_HORA)), BorderLayout.CENTER);
      JButton selecionar = criarBotao(agendamentoAtual == null ? "Agendar" : "Trocar horário");
      selecionar.addActionListener(evento -> {
        try {
          entrevista.agendar(inscricao, horario);
          salvarAlteracoes.getAsBoolean();
          atualizarCards();
          abrirDetalhes(inscricao);
        } catch (IllegalArgumentException | IllegalStateException erro) {
          JOptionPane.showMessageDialog(this, erro.getMessage(),
            "Agendamento da entrevista", JOptionPane.ERROR_MESSAGE);
        }
      });
      linha.add(selecionar, BorderLayout.EAST);
      painel.add(linha);
      painel.add(javax.swing.Box.createVerticalStrut(6));
    }
    return painel;
  }

  private JPanel criarDocumentos(Inscricao inscricao) {
    JTabbedPane documentos = new JTabbedPane();
    Documentacao documentacao = inscricao.getProcessoSeletivo().getEtapaDocumentacao();
    for (Documentacao.OpcoesDocumentos opcao : documentacao.getDocumentosExigidos()) {
      if (opcao != Documentacao.OpcoesDocumentos.IRA) {
        adicionarDocumento(documentos, inscricao, opcao);
      }
    }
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
    Double nota = inscricao.getNotaEtapa(etapa);
    return nota == null ? "Ainda não avaliada" : String.valueOf(nota);
  }

  private String textoNotaFinal(Inscricao inscricao) {
    Double nota = inscricao.getNotaFinal();
    return nota == null ? "Aguardando avaliações completas" : String.format("%.2f", nota);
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

  public void mostrarProcessos() {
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
    if (!processo.isInscricaoAberta()) {
      JOptionPane.showMessageDialog(this,
        processo.getMensagemInscricaoIndisponivel(),
        "Inscrição", JOptionPane.ERROR_MESSAGE);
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
      if (documento.trim().isEmpty()) {
        JOptionPane.showMessageDialog(this, "O conteúdo do documento não pode ficar vazio.",
          "Inscrição", JOptionPane.ERROR_MESSAGE);
        return;
      }
      documentos.add(documento.trim());
    }
    try {
      aluno.inscrever(processo);
    } catch (IllegalArgumentException | IllegalStateException erro) {
      JOptionPane.showMessageDialog(this, erro.getMessage(),
        "Inscrição", JOptionPane.ERROR_MESSAGE);
      return;
    }
    boolean salvo = salvarAlteracoes.getAsBoolean();
    Inscricao inscricao = encontrarInscricao(processo);
    if (inscricao != null) {
      try {
        inscricao.enviarDocumentos(documentos.toArray(new String[0]));
        salvo = salvarAlteracoes.getAsBoolean();
      } catch (IllegalArgumentException | IllegalStateException erro) {
        JOptionPane.showMessageDialog(this, erro.getMessage(),
          "Documentos da inscrição", JOptionPane.ERROR_MESSAGE);
        return;
      }
    }
    atualizarCards();
    if (salvo && inscricao != null
        && inscricao.getStatus() == Inscricao.StatusIncricao.DESCLASSIFICADO) {
      JOptionPane.showMessageDialog(this,
        "Inscrição registrada, mas o IRA informado está abaixo do mínimo exigido.",
        "Inscrição desclassificada", JOptionPane.WARNING_MESSAGE);
    } else if (salvo) {
      JOptionPane.showMessageDialog(this, "Inscrição realizada com sucesso.");
    }
  }

  private List<ProcessoSeletivo> processosVisiveis() {
    List<ProcessoSeletivo> processos = new ArrayList<>();
    for (ProcessoSeletivo processo : uniSelect.getProcessos()) {
      processos.add(processo);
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
