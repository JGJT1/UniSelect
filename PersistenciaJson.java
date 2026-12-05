import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

public final class PersistenciaJson {
  private PersistenciaJson() {
  }

  public static UniSelect carregar() throws IOException {
    return carregar(arquivoPadrao());
  }

  static UniSelect carregar(Path arquivo) throws IOException {
    if (!Files.exists(arquivo)) {
      return null;
    }

    try (BufferedReader leitor = Files.newBufferedReader(arquivo, StandardCharsets.UTF_8)) {
      StringBuilder json = new StringBuilder();
      char[] buffer = new char[4096];
      int quantidade;
      while ((quantidade = leitor.read(buffer)) != -1) {
        json.append(buffer, 0, quantidade);
      }
      Estado estado = JsonNativo.converter(JsonNativo.analisar(json.toString()), Estado.class);
      if (estado == null) {
        throw new IOException("O arquivo de dados do UniSelect está vazio ou inválido.");
      }
      return reconstruir(estado);
    } catch (IllegalArgumentException erro) {
      throw new IOException("Não foi possível interpretar o arquivo de dados do UniSelect.", erro);
    }
  }

  public static void salvar(UniSelect uniSelect) throws IOException {
    salvar(uniSelect, arquivoPadrao());
  }

  static void salvar(UniSelect uniSelect, Path arquivo) throws IOException {
    if (uniSelect == null) {
      throw new IllegalArgumentException("O estado do UniSelect é obrigatório.");
    }

    Estado estado = criarEstado(uniSelect);
    Path caminho = arquivo.toAbsolutePath();
    Path pasta = caminho.getParent();
    Files.createDirectories(pasta);
    Path temporario = Files.createTempFile(pasta, "uniselect-", ".tmp");
    try {
      try (BufferedWriter escritor =
          Files.newBufferedWriter(temporario, StandardCharsets.UTF_8)) {
        escritor.write(JsonNativo.serializar(estado));
      }
      try {
        Files.move(temporario, caminho,
          StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
      } catch (AtomicMoveNotSupportedException erro) {
        Files.move(temporario, caminho, StandardCopyOption.REPLACE_EXISTING);
      }
    } finally {
      Files.deleteIfExists(temporario);
    }
  }

  private static Path arquivoPadrao() {
    return Paths.get(System.getProperty("user.home"), ".uniselect", "dados.json");
  }

  private static Estado criarEstado(UniSelect uniSelect) throws IOException {
    Estado estado = new Estado();
    Map<Aluno, Integer> idsAlunos = new IdentityHashMap<>();
    Map<Avaliador, Integer> idsAvaliadores = new IdentityHashMap<>();

    for (Aluno aluno : uniSelect.getAlunos()) {
      if (aluno != null) {
        idsAlunos.put(aluno, estado.alunos.size());
        estado.alunos.add(
          new UsuarioData(aluno.id, aluno.getNome(), aluno.getEmail(), aluno.getSenha()));
      }
    }
    for (Avaliador avaliador : uniSelect.getAvaliadores()) {
      if (avaliador != null) {
        idsAvaliadores.put(avaliador, estado.avaliadores.size());
        estado.avaliadores.add(new UsuarioData(
          avaliador.id, avaliador.getNome(), avaliador.getEmail(), avaliador.getSenha()));
      }
    }
    ProcessoSeletivo[] processos = uniSelect.getProcessos();
    for (ProcessoSeletivo processo : processos) {
      estado.processos.add(criarProcessoData(
        processo, idsAlunos, idsAvaliadores
      ));
    }
    return estado;
  }

  private static ProcessoData criarProcessoData(ProcessoSeletivo processo,
      Map<Aluno, Integer> idsAlunos, Map<Avaliador, Integer> idsAvaliadores)
      throws IOException {
    ProcessoData dados = new ProcessoData();
    dados.titulo = processo.getTitulo();
    dados.descricao = processo.getDescricao();
    dados.vagas = processo.getVagas();

    for (Avaliador avaliador : processo.getAvaliadores()) {
      dados.avaliadores.add(referencia(idsAvaliadores.get(avaliador), "avaliador"));
    }

    Etapa[] etapas = processo.getEtapas();
    for (Etapa etapa : etapas) {
      dados.etapas.add(etapa == null ? null : criarEtapaData(etapa));
    }

    Map<Inscricao, Integer> idsInscricoes = new IdentityHashMap<>();
    Inscricao[] inscricoes = processo.getInscricoes();
    for (Inscricao inscricao : inscricoes) {
      if (inscricao != null) {
        idsInscricoes.put(inscricao, dados.inscricoes.size());
        dados.inscricoes.add(criarInscricaoData(inscricao, idsAlunos, etapas));
      }
    }

    for (int indiceEtapa = 0; indiceEtapa < etapas.length; indiceEtapa++) {
      if (!(etapas[indiceEtapa] instanceof EtapaEntrevista)) {
        continue;
      }
      EtapaData etapaData = dados.etapas.get(indiceEtapa);
      EtapaEntrevista entrevista = (EtapaEntrevista) etapas[indiceEtapa];
      for (Agendamento agendamento : entrevista.getAgendamentos()) {
        AgendamentoData agendamentoData = new AgendamentoData();
        agendamentoData.dataHora = agendamento.getDataHora().toString();
        agendamentoData.inscricao = agendamento.getInscricao() == null
          ? -1
          : referencia(idsInscricoes.get(agendamento.getInscricao()), "inscrição");
        etapaData.agendamentos.add(agendamentoData);
      }
    }
    return dados;
  }

  private static EtapaData criarEtapaData(Etapa etapa) throws IOException {
    EtapaData dados = new EtapaData();
    dados.nome = etapa.getNome();
    dados.peso = etapa.getPeso();
    dados.notaMinima = etapa.getNotaMinima();
    if (etapa.getDataInicio() == null || etapa.getDataFim() == null) {
      throw new IOException("As datas da etapa " + etapa.getNome() + " são obrigatórias.");
    }
    dados.dataInicio = etapa.getDataInicio().toString();
    dados.dataFim = etapa.getDataFim().toString();
    if (etapa instanceof Documentacao) {
      Documentacao documentacao = (Documentacao) etapa;
      dados.tipo = "DOCUMENTACAO";
      dados.iraMinima = documentacao.getIraMinima();
      for (Documentacao.OpcoesDocumentos opcao : documentacao.getDocumentosExigidos()) {
        if (opcao == null) {
          throw new IOException("A etapa de Documentação contém um tipo de documento inválido.");
        }
        dados.documentos.add(opcao.name());
      }
    } else if (etapa instanceof EtapaEntrevista) {
      dados.tipo = "ENTREVISTA";
    } else {
      throw new IOException("Tipo de etapa não suportado para persistência: "
        + etapa.getClass().getName());
    }
    return dados;
  }

  private static InscricaoData criarInscricaoData(Inscricao inscricao,
      Map<Aluno, Integer> idsAlunos, Etapa[] etapas) throws IOException {
    InscricaoData dados = new InscricaoData();
    dados.aluno = referencia(idsAlunos.get(inscricao.getAluno()), "aluno");
    dados.data = inscricao.getData().toString();
    dados.status = inscricao.getStatus().name();
    dados.notaFinal = inscricao.getNotaFinal();
    dados.ira = inscricao.getIra();
    dados.iraEncontrado = inscricao.isIraEncontrado();

    for (Map.Entry<Documentacao.OpcoesDocumentos, Map<String, Double>> entrada
        : inscricao.getConsolidado().entrySet()) {
      DocumentoData documento = new DocumentoData();
      documento.tipo = entrada.getKey().name();
      documento.conteudos.putAll(entrada.getValue());
      dados.documentos.add(documento);
    }

    for (Map.Entry<Etapa, double[]> entrada : inscricao.getNotasPorEtapa().entrySet()) {
      NotaEtapaData nota = new NotaEtapaData();
      nota.etapa = indiceEtapa(etapas, entrada.getKey());
      if (nota.etapa < 0) {
        throw new IOException("Uma nota referencia uma etapa que não pertence ao processo.");
      }
      nota.notas = entrada.getValue();
      dados.notas.add(nota);
    }
    return dados;
  }

  private static int indiceEtapa(Etapa[] etapas, Etapa procurada) {
    for (int indice = 0; indice < etapas.length; indice++) {
      if (etapas[indice] == procurada) {
        return indice;
      }
    }
    return -1;
  }

  private static UniSelect reconstruir(Estado estado) throws IOException {
    List<UsuarioData> alunosSalvos = lista(estado.alunos);
    List<UsuarioData> avaliadoresSalvos = lista(estado.avaliadores);
    List<ProcessoData> processosSalvos = lista(estado.processos);
    Aluno[] alunos = new Aluno[alunosSalvos.size()];
    Avaliador[] avaliadores = new Avaliador[avaliadoresSalvos.size()];
    ProcessoSeletivo[] processos = new ProcessoSeletivo[processosSalvos.size()];

    for (int indice = 0; indice < alunos.length; indice++) {
      UsuarioData dados = obrigatorio(alunosSalvos.get(indice), "aluno");
      alunos[indice] = new Aluno(dados.nome, dados.email, dados.senha);
      alunos[indice].id = dados.id;
    }
    for (int indice = 0; indice < avaliadores.length; indice++) {
      UsuarioData dados = obrigatorio(avaliadoresSalvos.get(indice), "avaliador");
      avaliadores[indice] = new Avaliador(dados.nome, dados.email, dados.senha);
      avaliadores[indice].id = dados.id;
    }

    List<Etapa[]> etapasPorProcesso = new ArrayList<>();
    for (int indiceProcesso = 0; indiceProcesso < processos.length; indiceProcesso++) {
      ProcessoData dados = obrigatorio(processosSalvos.get(indiceProcesso), "processo");
      List<EtapaData> etapasSalvas = lista(dados.etapas);
      Etapa[] etapas = new Etapa[etapasSalvas.size()];
      for (int indiceEtapa = 0; indiceEtapa < etapas.length; indiceEtapa++) {
        EtapaData etapaData = etapasSalvas.get(indiceEtapa);
        etapas[indiceEtapa] = etapaData == null ? null : reconstruirEtapa(etapaData);
      }
      etapasPorProcesso.add(etapas);

      List<Integer> idsAvaliadores = lista(dados.avaliadores);
      Avaliador responsavel = idsAvaliadores.isEmpty()
        ? null
        : obter(avaliadores, idsAvaliadores.get(0), "avaliador");
      ProcessoSeletivo processo = new ProcessoSeletivo(
        dados.titulo, dados.descricao, dados.vagas, etapas, responsavel
      );
      if (responsavel != null) {
        responsavel.vincularProcesso(processo);
      }
      for (int indiceAvaliador = 1; indiceAvaliador < idsAvaliadores.size(); indiceAvaliador++) {
        processo.addAvaliador(obter(avaliadores, idsAvaliadores.get(indiceAvaliador), "avaliador"));
      }
      processos[indiceProcesso] = processo;
    }

    UniSelect uniSelect = new UniSelect(alunos, avaliadores, processos);
    for (int indiceProcesso = 0; indiceProcesso < processos.length; indiceProcesso++) {
      restaurarInscricoes(processos[indiceProcesso], processosSalvos.get(indiceProcesso),
        etapasPorProcesso.get(indiceProcesso), alunos);
    }
    return uniSelect;
  }

  private static Etapa reconstruirEtapa(EtapaData dados) throws IOException {
    java.time.LocalDate inicio = data(dados.dataInicio, "início da etapa");
    java.time.LocalDate fim = data(dados.dataFim, "término da etapa");
    Etapa etapa;
    if ("DOCUMENTACAO".equals(dados.tipo)) {
      List<String> nomesDocumentos = lista(dados.documentos);
      Documentacao.OpcoesDocumentos[] documentos =
        new Documentacao.OpcoesDocumentos[nomesDocumentos.size()];
      for (int indice = 0; indice < documentos.length; indice++) {
        documentos[indice] = Documentacao.OpcoesDocumentos.valueOf(nomesDocumentos.get(indice));
      }
      Documentacao documentacao = new Documentacao(dados.peso, inicio, fim, documentos);
      documentacao.setIraMinima(dados.iraMinima);
      etapa = documentacao;
    } else if ("ENTREVISTA".equals(dados.tipo)) {
      etapa = new EtapaEntrevista(dados.peso, inicio, fim);
    } else {
      throw new IOException("Tipo de etapa desconhecido no arquivo: " + dados.tipo);
    }
    etapa.setNome(dados.nome);
    etapa.setNotaMinima(dados.notaMinima);
    return etapa;
  }

  private static void restaurarInscricoes(ProcessoSeletivo processo, ProcessoData dados,
      Etapa[] etapas, Aluno[] alunos) throws IOException {
    List<InscricaoData> inscricoesSalvas = lista(dados.inscricoes);
    List<Inscricao> inscricoes = new ArrayList<>();
    for (InscricaoData inscricaoData : inscricoesSalvas) {
      InscricaoData salvo = obrigatorio(inscricaoData, "inscrição");
      Aluno aluno = obter(alunos, salvo.aluno, "aluno");
      Inscricao inscricao = new Inscricao(
        aluno, processo, data(salvo.data, "data da inscrição")
      );
      if (salvo.status == null) {
        throw new IOException("Status de inscrição ausente no arquivo.");
      }
      try {
        inscricao.setStatus(Inscricao.StatusIncricao.valueOf(salvo.status));
      } catch (IllegalArgumentException erro) {
        throw new IOException("Status de inscrição inválido no arquivo.", erro);
      }
      inscricao.setNotaFinal(salvo.notaFinal);
      inscricao.restaurarIra(salvo.ira, salvo.iraEncontrado);
      restaurarDocumentos(inscricao, salvo.documentos);
      restaurarNotas(inscricao, etapas, salvo.notas);
      processo.restaurarInscricao(inscricao);
      aluno.restaurarInscricao(inscricao);
      inscricoes.add(inscricao);
    }

    List<EtapaData> etapasSalvas = lista(dados.etapas);
    for (int indiceEtapa = 0; indiceEtapa < etapas.length; indiceEtapa++) {
      if (!(etapas[indiceEtapa] instanceof EtapaEntrevista)) {
        continue;
      }
      EtapaData etapaData = etapasSalvas.get(indiceEtapa);
      EtapaEntrevista entrevista = (EtapaEntrevista) etapas[indiceEtapa];
      for (AgendamentoData agendamentoData : lista(etapaData.agendamentos)) {
        if (agendamentoData == null || agendamentoData.inscricao == null) {
          throw new IOException("Agendamento inválido no arquivo de dados.");
        }
        Inscricao inscricao = agendamentoData.inscricao < 0
          ? null
          : obter(inscricoes.toArray(new Inscricao[0]), agendamentoData.inscricao, "inscrição");
        try {
          entrevista.restaurarAgendamento(
            java.time.LocalDateTime.parse(agendamentoData.dataHora), inscricao
          );
        } catch (java.time.DateTimeException | IllegalArgumentException erro) {
          throw new IOException("Agendamento inválido no arquivo de dados.", erro);
        }
      }
    }
  }

  private static void restaurarDocumentos(Inscricao inscricao,
      List<DocumentoData> documentosSalvos) throws IOException {
    for (DocumentoData documento : lista(documentosSalvos)) {
      if (documento == null || documento.tipo == null || documento.conteudos == null) {
        throw new IOException("Documento inválido no arquivo de dados.");
      }
      Documentacao.OpcoesDocumentos tipo;
      try {
        tipo = Documentacao.OpcoesDocumentos.valueOf(documento.tipo);
      } catch (IllegalArgumentException erro) {
        throw new IOException("Tipo de documento inválido no arquivo.", erro);
      }
      Map<String, Double> conteudos = inscricao.getConsolidado().get(tipo);
      if (conteudos == null) {
        throw new IOException("Tipo de documento não suportado no estado atual.");
      }
      conteudos.putAll(documento.conteudos);
    }
  }

  private static void restaurarNotas(Inscricao inscricao, Etapa[] etapas,
      List<NotaEtapaData> notasSalvas) throws IOException {
    for (NotaEtapaData nota : lista(notasSalvas)) {
      if (nota == null) {
        throw new IOException("Nota inválida no arquivo de dados.");
      }
      Etapa etapa = obter(etapas, nota.etapa, "etapa");
      if (nota.notas == null || nota.notas.length == 0) {
        throw new IOException("A nota salva para uma etapa está vazia.");
      }
      inscricao.setNotaEtapa(etapa, nota.notas);
    }
  }

  private static java.time.LocalDate data(String valor, String campo) throws IOException {
    try {
      return java.time.LocalDate.parse(valor);
    } catch (java.time.DateTimeException erro) {
      throw new IOException("Data inválida no arquivo (" + campo + ").", erro);
    }
  }

  private static int referencia(Integer indice, String tipo) throws IOException {
    if (indice == null || indice < 0) {
      throw new IOException("Referência inválida para " + tipo + ".");
    }
    return indice;
  }

  private static <T> T obter(T[] valores, Integer indice, String tipo) throws IOException {
    if (indice == null || indice < 0 || indice >= valores.length || valores[indice] == null) {
      throw new IOException("Referência inválida para " + tipo + ".");
    }
    return valores[indice];
  }

  private static <T> T obrigatorio(T valor, String tipo) throws IOException {
    if (valor == null) {
      throw new IOException("Registro de " + tipo + " inválido no arquivo.");
    }
    return valor;
  }

  private static <T> List<T> lista(List<T> valores) {
    return valores == null ? Collections.<T>emptyList() : valores;
  }

  private static class Estado {
    private List<UsuarioData> alunos = new ArrayList<>();
    private List<UsuarioData> avaliadores = new ArrayList<>();
    private List<ProcessoData> processos = new ArrayList<>();
  }

  private static class UsuarioData {
    private int id;
    private String nome;
    private String email;
    private String senha;

    private UsuarioData() {
    }

    private UsuarioData(int id, String nome, String email, String senha) {
      this.id = id;
      this.nome = nome;
      this.email = email;
      this.senha = senha;
    }
  }

  private static class ProcessoData {
    private String titulo;
    private String descricao;
    private int vagas;
    private List<Integer> avaliadores = new ArrayList<>();
    private List<EtapaData> etapas = new ArrayList<>();
    private List<InscricaoData> inscricoes = new ArrayList<>();
  }

  private static class EtapaData {
    private String tipo;
    private String nome;
    private double peso;
    private double notaMinima;
    private String dataInicio;
    private String dataFim;
    private double iraMinima;
    private List<String> documentos = new ArrayList<>();
    private List<AgendamentoData> agendamentos = new ArrayList<>();
  }

  private static class InscricaoData {
    private Integer aluno;
    private String data;
    private String status;
    private Double notaFinal;
    private double ira;
    private boolean iraEncontrado;
    private List<DocumentoData> documentos = new ArrayList<>();
    private List<NotaEtapaData> notas = new ArrayList<>();
  }

  private static class DocumentoData {
    private String tipo;
    private Map<String, Double> conteudos = new java.util.LinkedHashMap<>();
  }

  private static class NotaEtapaData {
    private Integer etapa;
    private double[] notas;
  }

  private static class AgendamentoData {
    private String dataHora;
    private Integer inscricao = -1;
  }
}
