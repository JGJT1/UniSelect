import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.BooleanSupplier;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

public class PainelAvaliador extends JPanel {
  private static final DateTimeFormatter FORMATO_DATA_ENTRADA = DateTimeFormatter
    .ofPattern("dd/MM/uuuu")
    .withResolverStyle(ResolverStyle.STRICT);
  private static final DateTimeFormatter FORMATO_DATA_HORA = DateTimeFormatter
    .ofPattern("dd/MM/uuuu HH:mm")
    .withResolverStyle(ResolverStyle.STRICT);

  private final UniSelect uniSelect;
  private final Avaliador avaliador;
  private final BooleanSupplier salvarAlteracoes;
  private final JPanel processosCards;
  private final CardLayout layoutConteudo;
  private final JPanel areaConteudo;
  private final CardLayout layoutSecoes;
  private final JPanel areaSecoes;
  private String secaoAtual = "processos";

  public PainelAvaliador(UniSelect uniSelect, Avaliador avaliador) {
    this(uniSelect, avaliador, () -> true);
  }

  public PainelAvaliador(UniSelect uniSelect, Avaliador avaliador,
      BooleanSupplier salvarAlteracoes) {
    super(new BorderLayout(8, 8));
    this.uniSelect = uniSelect;
    this.avaliador = avaliador;
    this.salvarAlteracoes = salvarAlteracoes;
    setBackground(Color.WHITE);
    setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

    layoutConteudo = new CardLayout();
    areaConteudo = new JPanel(layoutConteudo);
    processosCards = criarPainelCards();
    layoutSecoes = new CardLayout();
    areaSecoes = new JPanel(layoutSecoes);
    areaSecoes.add(criarSecao("Processos seletivos",
      "Acesse um processo para acompanhar as inscrições e avaliações.",
      new JScrollPane(processosCards)), "processos");
    areaSecoes.add(criarSecao("Criar processo",
      "Configure as informações iniciais e a etapa de documentação.",
      new JScrollPane(criarAbaCriacao())), "criar");
    areaConteudo.add(areaSecoes, "lista");
    add(areaConteudo, BorderLayout.CENTER);
    atualizarProcessos();
  }

  private JPanel criarSecao(String titulo, String descricao, java.awt.Component conteudo) {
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
    if (conteudo instanceof JScrollPane) {
      JScrollPane rolagem = (JScrollPane) conteudo;
      rolagem.setBorder(BorderFactory.createEmptyBorder());
      rolagem.getViewport().setBackground(TemaUniSelect.FUNDO);
    }
    secao.add(cabecalho, BorderLayout.NORTH);
    secao.add(conteudo, BorderLayout.CENTER);
    return secao;
  }

  private JPanel criarPainelCards() {
    JPanel painel = new PainelFluxo();
    painel.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
    painel.setBackground(TemaUniSelect.FUNDO);
    return painel;
  }

  private CartaoArredondado criarCartaoBase() {
    CartaoArredondado cartao = new CartaoArredondado();
    cartao.setLayout(new BorderLayout(8, 8));
    cartao.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
    return cartao;
  }

  private void atualizarProcessos() {
    processosCards.removeAll();
    for (ProcessoSeletivo processo : processosDoAvaliador()) {
      CartaoArredondado cartao = criarCartaoBase();
      JPanel dados = new JPanel(new GridLayout(0, 1));
      dados.setOpaque(false);
      dados.add(titulo(processo.getTitulo()));
      dados.add(new JLabel("<html><font color='#667085'>"
        + quebrarTexto(descricao(processo), 42) + "</font></html>"));
      dados.add(new JLabel("Vagas: " + processo.getVagas()));
      dados.add(new JLabel("Período: " + processo.getPeriodoFormatado()));
      dados.add(TemaUniSelect.criarRotuloStatusProcesso(processo.getStatus()));
      cartao.add(dados, BorderLayout.CENTER);
      JButton entrar = criarBotao("Entrar no processo");
      TemaUniSelect.estilizarBotaoPrimario(entrar);
      entrar.addActionListener(evento -> abrirProcesso(processo));
      cartao.add(entrar, BorderLayout.SOUTH);
      processosCards.add(cartao);
    }
    if (processosCards.getComponentCount() == 0) {
      processosCards.add(new JLabel("Nenhum processo criado por este avaliador."));
    }
    processosCards.revalidate();
    processosCards.repaint();
  }

  private void abrirProcesso(ProcessoSeletivo processo) {
    JPanel detalhes = new JPanel(new BorderLayout(12, 12));
    detalhes.setBackground(Color.WHITE);
    detalhes.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

    JPanel cabecalho = new JPanel(new BorderLayout());
    cabecalho.setOpaque(false);
    JButton voltar = criarBotao("Voltar aos processos");
    voltar.addActionListener(evento -> mostrarLista());
    cabecalho.add(voltar, BorderLayout.WEST);
    cabecalho.add(titulo(processo.getTitulo()), BorderLayout.CENTER);
    detalhes.add(cabecalho, BorderLayout.NORTH);

    JPanel conteudo = new JPanel();
    conteudo.setOpaque(false);
    conteudo.setLayout(new BoxLayout(conteudo, BoxLayout.Y_AXIS));
    conteudo.add(new JLabel("Descrição: " + descricao(processo)));
    conteudo.add(new JLabel("Vagas: " + processo.getVagas()
      + " | Status: " + processo.getStatus()));
    conteudo.add(new JLabel("Período: " + processo.getPeriodoFormatado()));
    conteudo.add(criarEtapas(processo));
    Etapa etapaAtual = processo.getEtapaAtual();
    if (etapaAtual == null) {
      conteudo.add(new JLabel("Este processo ainda não possui etapas configuradas."));
    } else {
      conteudo.add(new JLabel("Etapa atual: " + etapaAtual.getNome()));
    }
    if (processo.getEtapaEntrevista() != null) {
      conteudo.add(criarPainelAgendamentos(processo));
    }
    conteudo.add(new JLabel("Candidatos inscritos:"));

    boolean encontrou = false;
    for (Inscricao inscricao : processo.getInscricoes()) {
      if (inscricao != null) {
        conteudo.add(criarCartaoAluno(inscricao, processo, etapaAtual));
        encontrou = true;
      }
    }
    if (!encontrou) {
      conteudo.add(new JLabel("Nenhuma inscrição recebida."));
    }
    JTabbedPane abas = new JTabbedPane();
    abas.addTab("Gestão do processo", criarRolagem(conteudo));
    abas.addTab("Ranking e notas finais", criarRolagem(criarPainelRanking(processo)));
    detalhes.add(abas, BorderLayout.CENTER);
    removerCard(areaConteudo, "processo");
    detalhes.setName("processo");
    areaConteudo.add(detalhes, "processo");
    layoutConteudo.show(areaConteudo, "processo");
    revalidate();
    repaint();
  }

  private JPanel criarEtapas(ProcessoSeletivo processo) {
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
      JPanel info = new JPanel(new GridLayout(0, 1, 3, 3));
      info.setOpaque(false);
      info.add(new JLabel(etapa.getNome() + (atual ? "  •  ETAPA ATUAL" : "")));
      info.add(new JLabel("Período: " + etapa.getDataInicioFormatada()
        + " até " + etapa.getDataFimFormatada()));
      info.add(new JLabel("Peso: " + etapa.getPeso()));
      if (etapa instanceof Documentacao) {
        Documentacao documentacao = (Documentacao) etapa;
        info.add(new JLabel("Nota mínima da etapa: " + etapa.getNotaMinima()));
        info.add(new JLabel("IRA mínimo: " + documentacao.getIraMinima()));
        info.add(new JLabel("Documentos: "
          + java.util.Arrays.toString(documentacao.getDocumentosExigidos())));
      } else {
        info.add(new JLabel("Nota mínima: " + etapa.getNotaMinima()));
      }
      linha.add(numero, BorderLayout.WEST);
      linha.add(info, BorderLayout.CENTER);
      linha.setAlignmentX(LEFT_ALIGNMENT);
      painel.add(linha);
      painel.add(javax.swing.Box.createVerticalStrut(6));
    }
    return painel;
  }

  private JPanel criarPainelRanking(ProcessoSeletivo processo) {
    JPanel painel = new JPanel();
    painel.setBackground(TemaUniSelect.FUNDO);
    painel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
    painel.setLayout(new BoxLayout(painel, BoxLayout.Y_AXIS));

    List<Inscricao> ranking = new ArrayList<>();
    for (Inscricao inscricao : processo.getInscricoes()) {
      if (inscricao != null) {
        ranking.add(inscricao);
      }
    }
    ranking.sort((esquerda, direita) -> {
      Double notaEsquerda = esquerda.getNotaFinal();
      Double notaDireita = direita.getNotaFinal();
      if (notaEsquerda == null && notaDireita != null) {
        return 1;
      }
      if (notaEsquerda != null && notaDireita == null) {
        return -1;
      }
      if (notaEsquerda != null) {
        int comparacaoNotas = Double.compare(notaDireita, notaEsquerda);
        if (comparacaoNotas != 0) {
          return comparacaoNotas;
        }
      }
      return esquerda.getAluno().getNome().compareToIgnoreCase(direita.getAluno().getNome());
    });

    JPanel cabecalho = new JPanel(new GridLayout(1, 4, 8, 0));
    cabecalho.setBackground(TemaUniSelect.ROXO_CLARO);
    cabecalho.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
    cabecalho.add(new JLabel("Posição"));
    cabecalho.add(new JLabel("Candidato"));
    cabecalho.add(new JLabel("Notas parciais"));
    cabecalho.add(new JLabel("Nota final"));
    painel.add(cabecalho);

    if (ranking.isEmpty()) {
      painel.add(new JLabel("Ainda não há candidatos inscritos."));
      return painel;
    }

    for (int indice = 0; indice < ranking.size(); indice++) {
      Inscricao inscricao = ranking.get(indice);
      JPanel linha = new JPanel(new GridLayout(1, 4, 8, 0));
      linha.setBackground(TemaUniSelect.BRANCO);
      linha.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(TemaUniSelect.BORDA),
        BorderFactory.createEmptyBorder(10, 10, 10, 10)
      ));
      linha.add(new JLabel((indice + 1) + "º"));
      linha.add(new JLabel(inscricao.getAluno().getNome()));
      JLabel notasParciais = new JLabel(textoNotasParciais(inscricao, processo));
      notasParciais.setToolTipText(notasParciais.getText());
      linha.add(notasParciais);
      linha.add(new JLabel(textoNotaFinal(inscricao)));
      linha.setAlignmentX(LEFT_ALIGNMENT);
      painel.add(linha);
      painel.add(javax.swing.Box.createVerticalStrut(6));
    }
    return painel;
  }

  private String textoNotasParciais(Inscricao inscricao, ProcessoSeletivo processo) {
    StringBuilder texto = new StringBuilder();
    for (Etapa etapa : processo.getEtapas()) {
      if (etapa == null) {
        continue;
      }
      if (texto.length() > 0) {
        texto.append(" | ");
      }
      texto.append(etapa.getNome()).append(": ");
      Double nota = inscricao.getNotaEtapa(etapa);
      texto.append(nota == null ? "—" : String.format("%.2f", nota));
    }
    return texto.length() == 0 ? "—" : texto.toString();
  }

  private JScrollPane criarRolagem(java.awt.Component conteudo) {
    JScrollPane rolagem = new JScrollPane(conteudo);
    rolagem.setBorder(BorderFactory.createEmptyBorder());
    rolagem.getViewport().setBackground(TemaUniSelect.FUNDO);
    return rolagem;
  }

  private JPanel criarPainelAgendamentos(ProcessoSeletivo processo) {
    EtapaEntrevista entrevista = processo.getEtapaEntrevista();
    JPanel painel = new JPanel(new BorderLayout(8, 8));
    painel.setBackground(TemaUniSelect.BRANCO);
    painel.setBorder(BorderFactory.createCompoundBorder(
      BorderFactory.createLineBorder(TemaUniSelect.BORDA),
      BorderFactory.createEmptyBorder(12, 12, 12, 12)
    ));

    JPanel conteudo = new JPanel();
    conteudo.setOpaque(false);
    conteudo.setLayout(new BoxLayout(conteudo, BoxLayout.Y_AXIS));
    conteudo.add(new JLabel("Horários da entrevista: "
      + entrevista.getDataInicioFormatada() + " até " + entrevista.getDataFimFormatada()));

    if (processo.getStatus() != ProcessoSeletivo.StatusProcesso.ENCERRADO) {
      JPanel formulario = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
      formulario.setOpaque(false);
      JTextField dataHora = new JTextField(16);
      dataHora.setToolTipText("Formato: dd/MM/yyyy HH:mm");
      JButton adicionar = criarBotao("Adicionar horário");
      TemaUniSelect.estilizarBotaoPrimario(adicionar);
      adicionar.addActionListener(evento -> {
        try {
          LocalDateTime horario = LocalDateTime.parse(dataHora.getText().trim(), FORMATO_DATA_HORA);
          processo.adicionarHorarioEntrevista(horario);
          salvarAlteracoes.getAsBoolean();
          abrirProcesso(processo);
        } catch (DateTimeParseException erro) {
          JOptionPane.showMessageDialog(this, "Use o formato dd/MM/yyyy HH:mm.",
            "Horário de entrevista", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException | IllegalStateException erro) {
          JOptionPane.showMessageDialog(this, erro.getMessage(),
            "Horário de entrevista", JOptionPane.ERROR_MESSAGE);
        }
      });
      formulario.add(new JLabel("Data e hora:"));
      formulario.add(dataHora);
      formulario.add(adicionar);
      conteudo.add(formulario);
    } else {
      conteudo.add(new JLabel("O processo está encerrado; não é possível criar horários."));
    }

    List<Agendamento> horarios = new ArrayList<>(entrevista.getAgendamentos());
    horarios.sort(Comparator.comparing(Agendamento::getDataHora));
    if (horarios.isEmpty()) {
      conteudo.add(new JLabel("Nenhum horário cadastrado."));
    } else {
      for (Agendamento horario : horarios) {
        Inscricao inscricao = horario.getInscricao();
        String disponibilidade = horario.isDisponivel()
          ? "Disponível"
          : "Reservado por " + inscricao.getAluno().getNome();
        conteudo.add(new JLabel(horario.getDataHora().format(FORMATO_DATA_HORA)
          + " — " + disponibilidade));
      }
    }
    painel.add(titulo("Disponibilidade de entrevistas"), BorderLayout.NORTH);
    painel.add(conteudo, BorderLayout.CENTER);
    return painel;
  }

  private JPanel criarCartaoAluno(Inscricao inscricao, ProcessoSeletivo processo,
      Etapa etapaAtual) {
    CartaoArredondado cartao = criarCartaoBase();
    JPanel dados = new JPanel(new GridLayout(0, 1));
    dados.setOpaque(false);
    dados.add(titulo(inscricao.getAluno().getNome()));
    dados.add(new JLabel("Status: " + inscricao.getStatus()));
    dados.add(new JLabel("Documentos enviados: " + documentosEnviados(inscricao)));
    dados.add(new JLabel("Nota final: " + textoNotaFinal(inscricao)));
    if (!processo.isAtivo()) {
      dados.add(new JLabel(processo.getStatus() == ProcessoSeletivo.StatusProcesso.AGENDADO
        ? "O processo ainda não começou; avaliações indisponíveis."
        : "Processo encerrado; avaliações indisponíveis."));
      cartao.add(dados, BorderLayout.CENTER);
      return cartao;
    }
    cartao.add(dados, BorderLayout.CENTER);
    Documentacao documentacao = processo.getEtapaDocumentacao();
    boolean documentosProntos = documentacao != null
      && todosDocumentosEnviados(inscricao, processo);
    boolean etapaDocumentacaoDisponivel = etapaAtual instanceof Documentacao
      || (etapaAtual instanceof EtapaEntrevista
        && documentacao != null && inscricao.getNotaEtapa(documentacao) == null);
    if (documentosProntos && etapaDocumentacaoDisponivel) {
      if (inscricao.getStatus() == Inscricao.StatusIncricao.DESCLASSIFICADO) {
        dados.add(new JLabel("Desclassificado nos critérios da etapa de documentação."));
      } else {
        JButton avaliar = criarBotao("Avaliar documentos");
        TemaUniSelect.estilizarBotaoPrimario(avaliar);
        avaliar.addActionListener(evento -> abrirAvaliacaoDocumentacao(inscricao, processo));
        cartao.add(avaliar, BorderLayout.SOUTH);
      }
    } else if (etapaAtual instanceof EtapaEntrevista) {
      EtapaEntrevista entrevista = (EtapaEntrevista) etapaAtual;
      Agendamento agendamento = entrevista.getAgendamento(inscricao);
      if (!inscricao.isElegivelParaEntrevista()) {
        dados.add(new JLabel("Não aprovado para a etapa de entrevista."));
      } else if (agendamento == null) {
        dados.add(new JLabel("Aguardando agendamento da entrevista."));
      } else {
        JButton avaliar = criarBotao("Avaliar entrevista");
        TemaUniSelect.estilizarBotaoPrimario(avaliar);
        avaliar.addActionListener(evento -> abrirAvaliacao(inscricao, processo));
        cartao.add(avaliar, BorderLayout.SOUTH);
      }
    } else {
      String mensagem;
      if (etapaAtual instanceof Documentacao) {
        mensagem = "Aguardando envio dos documentos";
      } else if (etapaAtual == null) {
        mensagem = "Não há etapa para avaliar";
      } else if (inscricao.getStatus() == Inscricao.StatusIncricao.DESCLASSIFICADO) {
        mensagem = "Inscrição desclassificada";
      } else {
        mensagem = "Avaliação indisponível nesta etapa";
      }
      dados.add(new JLabel(mensagem));
    }
    return cartao;
  }

  private void abrirAvaliacao(Inscricao inscricao, ProcessoSeletivo processo) {
    if (processo.getEtapaAtual() instanceof EtapaEntrevista) {
      abrirAvaliacaoEntrevista(inscricao, processo);
      return;
    }

    abrirAvaliacaoDocumentacao(inscricao, processo);
  }

  private void abrirAvaliacaoDocumentacao(Inscricao inscricao, ProcessoSeletivo processo) {
    JPanel avaliacao = new JPanel(new BorderLayout(12, 12));
    avaliacao.setBackground(Color.WHITE);
    avaliacao.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
    JPanel cabecalho = new JPanel(new BorderLayout());
    cabecalho.setOpaque(false);
    JButton voltar = criarBotao("Voltar ao processo");
    voltar.addActionListener(evento -> abrirProcesso(processo));
    cabecalho.add(voltar, BorderLayout.WEST);
    cabecalho.add(titulo("Avaliar: " + inscricao.getAluno().getNome()), BorderLayout.CENTER);
    avaliacao.add(cabecalho, BorderLayout.NORTH);

    JPanel documentos = new JPanel(new GridLayout(0, 1, 8, 8));
    documentos.setBorder(BorderFactory.createTitledBorder("Avaliação por documento"));
    documentos.setBackground(TemaUniSelect.FUNDO);
    List<JTextField> camposNotas = new ArrayList<>();
    List<Documentacao.OpcoesDocumentos> opcoes = opcoesDocumentacao(processo);
    for (Documentacao.OpcoesDocumentos opcao : opcoes) {
      JPanel bloco = new JPanel(new BorderLayout(8, 8));
      bloco.setBackground(TemaUniSelect.BRANCO);
      bloco.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(TemaUniSelect.BORDA),
        BorderFactory.createEmptyBorder(10, 10, 10, 10)
      ));
      JTextArea texto = new JTextArea(documentoTexto(inscricao, opcao), 5, 40);
      texto.setEditable(false);
      texto.setLineWrap(true);
      texto.setWrapStyleWord(true);
      bloco.add(new JLabel(nomeDocumento(opcao)), BorderLayout.NORTH);
      bloco.add(new JScrollPane(texto), BorderLayout.CENTER);
      JTextField nota = new JTextField(notaExistente(inscricao, opcao));
      nota.setToolTipText("Nota de 0 a 10");
      bloco.add(nota, BorderLayout.SOUTH);
      documentos.add(bloco);
      camposNotas.add(nota);
    }
    JScrollPane rolagem = new JScrollPane(documentos);
    rolagem.setBorder(BorderFactory.createEmptyBorder());
    rolagem.getViewport().setBackground(TemaUniSelect.FUNDO);
    avaliacao.add(rolagem, BorderLayout.CENTER);

    JButton salvar = criarBotao("Salvar avaliação");
    TemaUniSelect.estilizarBotaoPrimario(salvar);
    salvar.addActionListener(evento -> salvarAvaliacao(inscricao, camposNotas));
    JPanel rodape = new JPanel(new FlowLayout(FlowLayout.RIGHT));
    rodape.add(salvar);
    avaliacao.add(rodape, BorderLayout.SOUTH);
    removerCard(areaConteudo, "avaliacao");
    avaliacao.setName("avaliacao");
    areaConteudo.add(avaliacao, "avaliacao");
    layoutConteudo.show(areaConteudo, "avaliacao");
    revalidate();
    repaint();
  }

  private void abrirAvaliacaoEntrevista(Inscricao inscricao, ProcessoSeletivo processo) {
    EtapaEntrevista entrevista = processo.getEtapaEntrevista();
    Agendamento agendamento = entrevista.getAgendamento(inscricao);
    JPanel avaliacao = new JPanel(new BorderLayout(12, 12));
    avaliacao.setBackground(Color.WHITE);
    avaliacao.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

    JPanel cabecalho = new JPanel(new BorderLayout());
    cabecalho.setOpaque(false);
    JButton voltar = criarBotao("Voltar ao processo");
    voltar.addActionListener(evento -> abrirProcesso(processo));
    cabecalho.add(voltar, BorderLayout.WEST);
    cabecalho.add(titulo("Entrevista: " + inscricao.getAluno().getNome()), BorderLayout.CENTER);
    avaliacao.add(cabecalho, BorderLayout.NORTH);

    JPanel conteudo = new JPanel(new GridLayout(0, 1, 8, 8));
    conteudo.setBackground(TemaUniSelect.BRANCO);
    conteudo.setBorder(BorderFactory.createCompoundBorder(
      BorderFactory.createLineBorder(TemaUniSelect.BORDA),
      BorderFactory.createEmptyBorder(20, 20, 20, 20)
    ));
    conteudo.add(new JLabel("Horário agendado: "
      + (agendamento == null ? "não informado"
        : agendamento.getDataHora().format(FORMATO_DATA_HORA))));
    conteudo.add(new JLabel("Nota mínima da entrevista: " + entrevista.getNotaMinima()));
    JTextField nota = new JTextField(notaExistenteEntrevista(inscricao, entrevista));
    nota.setToolTipText("Nota entre 0 e 10");
    conteudo.add(new JLabel("Nota da entrevista (0 a 10):"));
    conteudo.add(nota);
    avaliacao.add(conteudo, BorderLayout.CENTER);

    JButton salvar = criarBotao("Salvar avaliação da entrevista");
    TemaUniSelect.estilizarBotaoPrimario(salvar);
    salvar.addActionListener(evento -> salvarAvaliacaoEntrevista(inscricao, entrevista, nota));
    JPanel rodape = new JPanel(new FlowLayout(FlowLayout.RIGHT));
    rodape.add(salvar);
    avaliacao.add(rodape, BorderLayout.SOUTH);

    removerCard(areaConteudo, "avaliacao");
    avaliacao.setName("avaliacao");
    areaConteudo.add(avaliacao, "avaliacao");
    layoutConteudo.show(areaConteudo, "avaliacao");
    revalidate();
    repaint();
  }

  private void salvarAvaliacaoEntrevista(Inscricao inscricao, EtapaEntrevista entrevista,
      JTextField campoNota) {
    double nota;
    try {
      nota = Double.parseDouble(campoNota.getText().trim().replace(',', '.'));
      if (Double.isNaN(nota) || Double.isInfinite(nota) || nota < 0 || nota > 10) {
        throw new NumberFormatException();
      }
    } catch (NumberFormatException erro) {
      JOptionPane.showMessageDialog(this, "Informe uma nota entre 0 e 10.",
        "Avaliação da entrevista", JOptionPane.ERROR_MESSAGE);
      return;
    }

    try {
      avaliador.avaliarEntrevista(inscricao, nota);
    } catch (IllegalArgumentException | IllegalStateException erro) {
      JOptionPane.showMessageDialog(this, erro.getMessage(),
        "Avaliação da entrevista", JOptionPane.ERROR_MESSAGE);
      return;
    }
    if (salvarAlteracoes.getAsBoolean()) {
      JOptionPane.showMessageDialog(this,
        "Nota da entrevista salva. Nota final: " + textoNotaFinal(inscricao));
    }
    abrirProcesso(inscricao.getProcessoSeletivo());
  }

  private String notaExistenteEntrevista(Inscricao inscricao, EtapaEntrevista entrevista) {
    Double nota = inscricao.getNotaEtapa(entrevista);
    return nota == null ? "" : nota.toString();
  }

  private void salvarAvaliacao(Inscricao inscricao, List<JTextField> camposNotas) {
    double[] notas = new double[camposNotas.size()];
    try {
      for (int i = 0; i < camposNotas.size(); i++) {
        notas[i] = Double.parseDouble(camposNotas.get(i).getText().trim().replace(',', '.'));
        if (notas[i] < 0 || notas[i] > 10) {
          throw new NumberFormatException();
        }
      }
    } catch (NumberFormatException erro) {
      JOptionPane.showMessageDialog(this, "Informe todas as notas entre 0 e 10.",
        "Avaliação", JOptionPane.ERROR_MESSAGE);
      return;
    }
    try {
      avaliador.avaliarInscricao(inscricao, notas);
    } catch (IllegalArgumentException | IllegalStateException erro) {
      JOptionPane.showMessageDialog(this, erro.getMessage(),
        "Avaliação documental", JOptionPane.ERROR_MESSAGE);
      return;
    }
    if (salvarAlteracoes.getAsBoolean()) {
      JOptionPane.showMessageDialog(this,
        "Notas documentais salvas. Status: " + inscricao.getStatus()
          + ". Nota final: " + textoNotaFinal(inscricao));
    }
    abrirProcesso(inscricao.getProcessoSeletivo());
  }

  private List<Documentacao.OpcoesDocumentos> opcoesDocumentacao(ProcessoSeletivo processo) {
    List<Documentacao.OpcoesDocumentos> opcoes = new ArrayList<>();
    for (Etapa etapa : processo.getEtapas()) {
      if (etapa instanceof Documentacao) {
        for (Documentacao.OpcoesDocumentos opcao : ((Documentacao) etapa).getDocumentosExigidos()) {
          if (opcao != Documentacao.OpcoesDocumentos.IRA) {
            opcoes.add(opcao);
          }
        }
      }
    }
    return opcoes;
  }

  private String documentoTexto(Inscricao inscricao, Documentacao.OpcoesDocumentos opcao) {
    Map<String, Double> documento = inscricao.getConsolidado().get(opcao);
    if (documento == null || documento.isEmpty()) {
      return "Nenhum documento enviado.";
    }
    return documento.keySet().iterator().next();
  }

  private String notaExistente(Inscricao inscricao, Documentacao.OpcoesDocumentos opcao) {
    Map<String, Double> documento = inscricao.getConsolidado().get(opcao);
    if (documento == null || documento.isEmpty()) {
      return "";
    }
    Double nota = documento.values().iterator().next();
    return nota == null ? "" : nota.toString();
  }

  private boolean todosDocumentosEnviados(Inscricao inscricao, ProcessoSeletivo processo) {
    List<Documentacao.OpcoesDocumentos> opcoes = opcoesDocumentacao(processo);
    if (opcoes.isEmpty()) {
      return false;
    }
    for (Documentacao.OpcoesDocumentos opcao : opcoes) {
      Map<String, Double> documento = inscricao.getConsolidado().get(opcao);
      if (documento == null || documento.isEmpty()) {
        return false;
      }
    }
    return true;
  }

  private String nomeDocumento(Documentacao.OpcoesDocumentos opcao) {
    return opcao == Documentacao.OpcoesDocumentos.HISTORICO ? "Histórico" : opcao.toString();
  }

  private void mostrarLista() {
    layoutConteudo.show(areaConteudo, "lista");
    layoutSecoes.show(areaSecoes, secaoAtual);
    atualizarProcessos();
    revalidate();
    repaint();
  }

  private JPanel criarAbaCriacao() {
    JPanel painel = new JPanel(new GridBagLayout());
    painel.setBackground(TemaUniSelect.BRANCO);
    painel.setBorder(BorderFactory.createCompoundBorder(
      BorderFactory.createLineBorder(TemaUniSelect.BORDA),
      BorderFactory.createEmptyBorder(24, 24, 24, 24)
    ));
    GridBagConstraints c = new GridBagConstraints();
    c.insets = new Insets(5, 5, 5, 5);
    c.anchor = GridBagConstraints.WEST;
    c.fill = GridBagConstraints.HORIZONTAL;
    JTextField titulo = new JTextField(25);
    JTextArea descricao = new JTextArea(4, 25);
    descricao.setLineWrap(true);
    descricao.setWrapStyleWord(true);
    descricao.setBorder(BorderFactory.createCompoundBorder(
      BorderFactory.createLineBorder(TemaUniSelect.BORDA),
      BorderFactory.createEmptyBorder(8, 8, 8, 8)
    ));
    JTextField vagas = new JTextField(8);
    ConfiguracaoEtapaDocumentacao configuracaoEtapa = new ConfiguracaoEtapaDocumentacao();
    ConfiguracaoEtapaEntrevista configuracaoEntrevista = new ConfiguracaoEtapaEntrevista();
    adicionarCampo(painel, c, 0, "Título:", titulo);
    adicionarCampo(painel, c, 1, "Descrição (opcional):", new JScrollPane(descricao));
    adicionarCampo(painel, c, 2, "Vagas:", vagas);
    adicionarCampo(painel, c, 3, "Etapa:", configuracaoEtapa);
    adicionarCampo(painel, c, 4, "Etapa opcional:", configuracaoEntrevista);
    JButton salvar = criarBotao("Salvar");
    TemaUniSelect.estilizarBotaoPrimario(salvar);
    c.gridx = 1;
    c.gridy = 5;
    c.fill = GridBagConstraints.NONE;
    c.weightx = 0;
    painel.add(salvar, c);
    salvar.addActionListener(evento ->
      salvarProcesso(titulo, descricao, vagas, configuracaoEtapa, configuracaoEntrevista));
    return painel;
  }

  private void adicionarCampo(JPanel painel, GridBagConstraints c, int linha,
      String rotulo, java.awt.Component campo) {
    c.gridx = 0;
    c.gridy = linha;
    c.weightx = 0;
    painel.add(new JLabel(rotulo), c);
    c.gridx = 1;
    c.weightx = 1;
    painel.add(campo, c);
  }

  private void salvarProcesso(JTextField titulo, JTextArea descricao, JTextField vagas,
      ConfiguracaoEtapaDocumentacao configuracaoEtapa,
      ConfiguracaoEtapaEntrevista configuracaoEntrevista) {
    int quantidade;
    try {
      quantidade = Integer.parseInt(vagas.getText().trim());
    } catch (NumberFormatException erro) {
      JOptionPane.showMessageDialog(this, "Informe um número válido de vagas.",
        "Criar processo", JOptionPane.ERROR_MESSAGE);
      return;
    }
    if (titulo.getText().trim().isEmpty() || quantidade <= 0) {
      JOptionPane.showMessageDialog(this, "Título e vagas devem ser preenchidos corretamente.",
        "Criar processo", JOptionPane.ERROR_MESSAGE);
      return;
    }
    Documentacao documentacao;
    EtapaEntrevista entrevista;
    try {
      documentacao = configuracaoEtapa.criarEtapa();
      entrevista = configuracaoEntrevista.criarEtapa();
      if (entrevista != null
          && !entrevista.getDataInicio().isAfter(documentacao.getDataFim())) {
        throw new IllegalArgumentException(
          "A etapa de entrevista deve começar depois do término da documentação.");
      }
    } catch (IllegalArgumentException erro) {
      JOptionPane.showMessageDialog(this, erro.getMessage(),
        "Configuração da etapa", JOptionPane.ERROR_MESSAGE);
      return;
    }
    Etapa[] etapas = entrevista == null
      ? new Etapa[] {documentacao}
      : new Etapa[] {documentacao, entrevista};
    ProcessoSeletivo processo = avaliador.criarProcessoSeletivo(
      titulo.getText().trim(), descricao.getText().trim(), quantidade,
      etapas
    );
    uniSelect.addProcesso(processo);
    boolean salvo = salvarAlteracoes.getAsBoolean();
    titulo.setText("");
    descricao.setText("");
    vagas.setText("");
    configuracaoEtapa.limpar();
    configuracaoEntrevista.limpar();
    atualizarProcessos();
    if (salvo) {
      JOptionPane.showMessageDialog(this, "Processo salvo com etapa de Documentação.");
    }
  }

  private class ConfiguracaoEtapaDocumentacao extends JPanel {
    private final JTextField peso = new JTextField("60.0", 8);
    private final JTextField notaMinima = new JTextField("7.0", 8);
    private final JTextField iraMinima = new JTextField("7.0", 8);
    private final JTextField dataInicio = new JTextField(
      DataSistema.hoje().plusDays(1).format(FORMATO_DATA_ENTRADA), 10);
    private final JTextField dataFim = new JTextField(
      DataSistema.hoje().plusDays(30).format(FORMATO_DATA_ENTRADA), 10);
    private final JCheckBox incluirIra = new JCheckBox("IRA", true);
    private final JCheckBox incluirHistorico = new JCheckBox("Histórico", true);
    private final JCheckBox incluirCv = new JCheckBox("CV", true);
    private final JCheckBox incluirCi = new JCheckBox("CI", true);

    private ConfiguracaoEtapaDocumentacao() {
      super(new GridBagLayout());
      setBackground(TemaUniSelect.BRANCO);
      setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(TemaUniSelect.BORDA),
        BorderFactory.createEmptyBorder(10, 10, 10, 10)
      ));

      GridBagConstraints c = new GridBagConstraints();
      c.insets = new Insets(3, 3, 3, 3);
      c.anchor = GridBagConstraints.WEST;
      c.fill = GridBagConstraints.HORIZONTAL;
      adicionarCampo(this, c, 0, "Peso:", peso);
      adicionarCampo(this, c, 1, "Nota mínima (0–10):", notaMinima);
      adicionarCampo(this, c, 2, "IRA mínimo (0–10):", iraMinima);
      adicionarCampo(this, c, 3, "Data de início (dd/MM/yyyy):", dataInicio);
      adicionarCampo(this, c, 4, "Data de término (dd/MM/yyyy):", dataFim);

      JPanel documentos = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
      documentos.setOpaque(false);
      documentos.add(incluirIra);
      documentos.add(incluirHistorico);
      documentos.add(incluirCv);
      documentos.add(incluirCi);
      adicionarCampo(this, c, 5, "Documentos exigidos:", documentos);
    }

    private Documentacao criarEtapa() {
      final double pesoEtapa;
      final double notaMinimaEtapa;
      final double iraMinimaEtapa;
      final LocalDate inicio;
      final LocalDate fim;
      try {
        pesoEtapa = Double.parseDouble(peso.getText().trim().replace(',', '.'));
        notaMinimaEtapa = Double.parseDouble(notaMinima.getText().trim().replace(',', '.'));
        iraMinimaEtapa = Double.parseDouble(iraMinima.getText().trim().replace(',', '.'));
        inicio = LocalDate.parse(dataInicio.getText().trim(), FORMATO_DATA_ENTRADA);
        fim = LocalDate.parse(dataFim.getText().trim(), FORMATO_DATA_ENTRADA);
      } catch (NumberFormatException | DateTimeParseException erro) {
        throw new IllegalArgumentException(
          "Confira o peso, as notas mínimas e as datas no formato dd/MM/yyyy.");
      }

      if (Double.isNaN(pesoEtapa) || Double.isInfinite(pesoEtapa) || pesoEtapa <= 0) {
        throw new IllegalArgumentException("O peso da etapa deve ser um número maior que zero.");
      }
      if (Double.isNaN(notaMinimaEtapa) || Double.isInfinite(notaMinimaEtapa)
          || notaMinimaEtapa < 0 || notaMinimaEtapa > 10) {
        throw new IllegalArgumentException("A nota mínima deve estar entre 0 e 10.");
      }
      if (Double.isNaN(iraMinimaEtapa) || Double.isInfinite(iraMinimaEtapa)
          || iraMinimaEtapa < 0 || iraMinimaEtapa > 10) {
        throw new IllegalArgumentException("O IRA mínimo deve estar entre 0 e 10.");
      }
      if (fim.isBefore(inicio)) {
        throw new IllegalArgumentException("A data de término não pode ser anterior à data de início.");
      }

      List<Documentacao.OpcoesDocumentos> documentos = new ArrayList<>();
      if (incluirIra.isSelected()) {
        documentos.add(Documentacao.OpcoesDocumentos.IRA);
      }
      if (incluirHistorico.isSelected()) {
        documentos.add(Documentacao.OpcoesDocumentos.HISTORICO);
      }
      if (incluirCv.isSelected()) {
        documentos.add(Documentacao.OpcoesDocumentos.CV);
      }
      if (incluirCi.isSelected()) {
        documentos.add(Documentacao.OpcoesDocumentos.CI);
      }
      if (documentos.isEmpty()) {
        throw new IllegalArgumentException("Selecione ao menos um documento exigido.");
      }
      if (incluirIra.isSelected() && !incluirHistorico.isSelected()) {
        throw new IllegalArgumentException("Para exigir o IRA, também é necessário exigir o Histórico.");
      }

      Documentacao etapa = new Documentacao(
        pesoEtapa, inicio, fim,
        documentos.toArray(new Documentacao.OpcoesDocumentos[0])
      );
      etapa.setNotaMinima(notaMinimaEtapa);
      etapa.setIraMinima(iraMinimaEtapa);
      return etapa;
    }

    private void limpar() {
      peso.setText("60.0");
      notaMinima.setText("7.0");
      iraMinima.setText("7.0");
      dataInicio.setText(DataSistema.hoje().plusDays(1).format(FORMATO_DATA_ENTRADA));
      dataFim.setText(DataSistema.hoje().plusDays(30).format(FORMATO_DATA_ENTRADA));
      incluirIra.setSelected(true);
      incluirHistorico.setSelected(true);
      incluirCv.setSelected(true);
      incluirCi.setSelected(true);
    }
  }

  private class ConfiguracaoEtapaEntrevista extends JPanel {
    private final JCheckBox incluirEtapa = new JCheckBox("Incluir etapa de Entrevista", true);
    private final JPanel campos = new JPanel(new GridBagLayout());
    private final JTextField peso = new JTextField("40.0", 8);
    private final JTextField notaMinima = new JTextField("0.0", 8);
    private final JTextField dataInicio = new JTextField(
      DataSistema.hoje().plusDays(31).format(FORMATO_DATA_ENTRADA), 10);
    private final JTextField dataFim = new JTextField(
      DataSistema.hoje().plusDays(45).format(FORMATO_DATA_ENTRADA), 10);
    private final List<java.awt.Component> controles = new ArrayList<>();

    private ConfiguracaoEtapaEntrevista() {
      super(new BorderLayout(0, 6));
      setBackground(TemaUniSelect.BRANCO);
      setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(TemaUniSelect.BORDA),
        BorderFactory.createEmptyBorder(10, 10, 10, 10)
      ));
      incluirEtapa.setOpaque(false);
      add(incluirEtapa, BorderLayout.NORTH);
      campos.setOpaque(false);
      GridBagConstraints c = new GridBagConstraints();
      c.insets = new Insets(3, 3, 3, 3);
      c.anchor = GridBagConstraints.WEST;
      c.fill = GridBagConstraints.HORIZONTAL;
      adicionarCampo(campos, c, 0, "Peso:", peso);
      adicionarCampo(campos, c, 1, "Nota mínima (0–10):", notaMinima);
      adicionarCampo(campos, c, 2, "Data de início (dd/MM/yyyy):", dataInicio);
      adicionarCampo(campos, c, 3, "Data de término (dd/MM/yyyy):", dataFim);
      controles.add(campos);
      controles.add(peso);
      controles.add(notaMinima);
      controles.add(dataInicio);
      controles.add(dataFim);
      add(campos, BorderLayout.CENTER);
      incluirEtapa.addActionListener(evento -> atualizarDisponibilidade());
      atualizarDisponibilidade();
    }

    private void atualizarDisponibilidade() {
      for (java.awt.Component controle : controles) {
        controle.setEnabled(incluirEtapa.isSelected());
      }
    }

    private EtapaEntrevista criarEtapa() {
      if (!incluirEtapa.isSelected()) {
        return null;
      }

      final double pesoEtapa;
      final double notaMinimaEtapa;
      final LocalDate inicio;
      final LocalDate fim;
      try {
        pesoEtapa = Double.parseDouble(peso.getText().trim().replace(',', '.'));
        notaMinimaEtapa = Double.parseDouble(notaMinima.getText().trim().replace(',', '.'));
        inicio = LocalDate.parse(dataInicio.getText().trim(), FORMATO_DATA_ENTRADA);
        fim = LocalDate.parse(dataFim.getText().trim(), FORMATO_DATA_ENTRADA);
      } catch (NumberFormatException | DateTimeParseException erro) {
        throw new IllegalArgumentException(
          "Confira os dados da entrevista e use datas no formato dd/MM/yyyy.");
      }
      if (Double.isNaN(pesoEtapa) || Double.isInfinite(pesoEtapa) || pesoEtapa <= 0) {
        throw new IllegalArgumentException("O peso da entrevista deve ser maior que zero.");
      }
      if (Double.isNaN(notaMinimaEtapa) || Double.isInfinite(notaMinimaEtapa)
          || notaMinimaEtapa < 0 || notaMinimaEtapa > 10) {
        throw new IllegalArgumentException("A nota mínima da entrevista deve estar entre 0 e 10.");
      }
      if (fim.isBefore(inicio)) {
        throw new IllegalArgumentException("O término da entrevista não pode preceder o início.");
      }
      EtapaEntrevista etapa = new EtapaEntrevista(pesoEtapa, inicio, fim);
      etapa.setNotaMinima(notaMinimaEtapa);
      return etapa;
    }

    private void limpar() {
      incluirEtapa.setSelected(true);
      atualizarDisponibilidade();
      peso.setText("40.0");
      notaMinima.setText("0.0");
      dataInicio.setText(DataSistema.hoje().plusDays(31).format(FORMATO_DATA_ENTRADA));
      dataFim.setText(DataSistema.hoje().plusDays(45).format(FORMATO_DATA_ENTRADA));
    }
  }

  private List<ProcessoSeletivo> processosDoAvaliador() {
    List<ProcessoSeletivo> processos = new ArrayList<>();
    for (ProcessoSeletivo processo : avaliador.getProcessosSeletivos()) {
      if (processo != null) {
        processos.add(processo);
      }
    }
    return processos;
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

  public void mostrarProcessos() {
    mostrarSecao("processos");
  }

  public void mostrarCriacao() {
    mostrarSecao("criar");
  }

  private void mostrarSecao(String secao) {
    secaoAtual = secao;
    layoutConteudo.show(areaConteudo, "lista");
    layoutSecoes.show(areaSecoes, secao);
    atualizarProcessos();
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

  private String quebrarTexto(String texto, int tamanho) {
    return texto.length() <= tamanho ? texto : texto.substring(0, tamanho) + "...";
  }

  private String documentosEnviados(Inscricao inscricao) {
    int quantidade = 0;
    for (Map<String, Double> documento : inscricao.getConsolidado().values()) {
      if (!documento.isEmpty()) {
        quantidade++;
      }
    }
    return quantidade + " tipo(s)";
  }

  private String textoNotaFinal(Inscricao inscricao) {
    if (inscricao.getStatus() == Inscricao.StatusIncricao.DESCLASSIFICADO) {
      return "Desclassificado";
    }
    Double nota = inscricao.getNotaFinal();
    return nota == null ? "Aguardando avaliações completas" : String.format("%.2f", nota);
  }
}
