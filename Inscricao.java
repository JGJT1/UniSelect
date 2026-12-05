import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Inscricao {
  public enum StatusIncricao {
    INSCRITO, APTO, DESCLASSIFICADO, CLASSIFICADO, CLASSIFICAVEL
  }

  private static final Pattern PADRAO_IRA =
    Pattern.compile("(?i)ira\\s*-\\s*individual\\s*:\\s*(\\d+(?:[.,]\\d+)?)");

  private final LocalDate data;
  private StatusIncricao status;
  private Double notaFinal;
  private final Aluno aluno;
  private final ProcessoSeletivo processoSeletivo;
  private double ira;
  private boolean iraEncontrado;
  private final Map<Documentacao.OpcoesDocumentos, Map<String, Double>> consolidado;
  private final Map<Etapa, double[]> notasPorEtapa;

  public Inscricao(Aluno aluno, ProcessoSeletivo processoSeletivo) {
    this(aluno, processoSeletivo, DataSistema.hoje());
  }

  Inscricao(Aluno aluno, ProcessoSeletivo processoSeletivo, LocalDate data) {
    this.aluno = aluno;
    this.processoSeletivo = processoSeletivo;
    this.data = data;
    this.status = StatusIncricao.INSCRITO;
    this.consolidado = new HashMap<>();
    for (Documentacao.OpcoesDocumentos opcao : Documentacao.OpcoesDocumentos.values()) {
      this.consolidado.put(opcao, new HashMap<>());
    }
    this.notasPorEtapa = new HashMap<>();
  }

  void restaurarIra(double ira, boolean iraEncontrado) {
    this.ira = ira;
    this.iraEncontrado = iraEncontrado;
  }

  public void enviarDocumentos(String[] documentos) {
    Documentacao documentacao = getEtapaDocumentacao();
    List<Documentacao.OpcoesDocumentos> exigidos = new ArrayList<>();
    for (Documentacao.OpcoesDocumentos opcao : documentacao.getDocumentosExigidos()) {
      if (opcao != Documentacao.OpcoesDocumentos.IRA) {
        exigidos.add(opcao);
      }
    }
    if (documentos == null || documentos.length != exigidos.size()) {
      throw new IllegalArgumentException("A quantidade de documentos enviados está incorreta.");
    }

    for (int i = 0; i < exigidos.size(); i++) {
      String textoDocumento = documentos[i] == null ? "" : documentos[i].trim();
      if (textoDocumento.isEmpty()) {
        throw new IllegalArgumentException("Os documentos enviados não podem estar vazios.");
      }
      Documentacao.OpcoesDocumentos opcao = exigidos.get(i);
      Map<String, Double> infoDocumento = new HashMap<>();
      infoDocumento.put(textoDocumento, null);
      consolidado.put(opcao, infoDocumento);
      if (opcao == Documentacao.OpcoesDocumentos.HISTORICO) {
        extrairIra(textoDocumento);
      }
    }
    validarIra();
  }

  private void extrairIra(String textoHistorico) {
    Matcher buscador = PADRAO_IRA.matcher(textoHistorico);
    if (buscador.find()) {
      ira = Double.parseDouble(buscador.group(1).replace(',', '.'));
      iraEncontrado = true;
    } else {
      ira = 0;
      iraEncontrado = false;
    }
  }

  public void setNotaDocumentacao(double[] notas) {
    Documentacao documentacao = getEtapaDocumentacao();
    List<Documentacao.OpcoesDocumentos> documentosAvaliados = new ArrayList<>();
    for (Documentacao.OpcoesDocumentos opcao : documentacao.getDocumentosExigidos()) {
      if (opcao != Documentacao.OpcoesDocumentos.IRA) {
        documentosAvaliados.add(opcao);
      }
    }
    if (notas == null || notas.length != documentosAvaliados.size() || notas.length == 0) {
      throw new IllegalArgumentException("Informe uma nota para cada documento avaliado.");
    }

    double soma = 0;
    for (int i = 0; i < documentosAvaliados.size(); i++) {
      double nota = notas[i];
      if (Double.isNaN(nota) || Double.isInfinite(nota) || nota < 0 || nota > 10) {
        throw new IllegalArgumentException("As notas documentais devem estar entre 0 e 10.");
      }
      Documentacao.OpcoesDocumentos opcao = documentosAvaliados.get(i);
      Map<String, Double> infoDocumento = consolidado.get(opcao);
      if (infoDocumento == null || infoDocumento.isEmpty()) {
        throw new IllegalStateException("Um documento exigido ainda não foi enviado.");
      }
      String documento = infoDocumento.keySet().iterator().next();
      infoDocumento.put(documento, nota);
      soma += nota;
    }

    setNotaEtapa(documentacao, new double[] {soma / documentosAvaliados.size()});
    atualizarStatusDocumentacao();
  }

  private Documentacao getEtapaDocumentacao() {
    Documentacao documentacao = processoSeletivo.getEtapaDocumentacao();
    if (documentacao == null) {
      throw new IllegalStateException("O processo seletivo não possui etapa de Documentação.");
    }
    return documentacao;
  }

  private boolean iraAtendeMinimo(Documentacao documentacao) {
    for (Documentacao.OpcoesDocumentos opcao : documentacao.getDocumentosExigidos()) {
      if (opcao == Documentacao.OpcoesDocumentos.IRA) {
        return iraEncontrado && ira >= documentacao.getIraMinima();
      }
    }
    return true;
  }

  private void validarIra() {
    atualizarStatusDocumentacao();
  }

  public void atualizarStatusDocumentacao() {
    Documentacao documentacao = getEtapaDocumentacao();
    Double notaDocumentacao = getNotaEtapa(documentacao);
    if (!iraAtendeMinimo(documentacao)
        || (notaDocumentacao != null && notaDocumentacao < documentacao.getNotaMinima())) {
      status = StatusIncricao.DESCLASSIFICADO;
      notaFinal = null;
      EtapaEntrevista entrevista = processoSeletivo.getEtapaEntrevista();
      if (entrevista != null) {
        entrevista.liberarAgendamento(this);
      }
    } else if (notaDocumentacao != null) {
      status = StatusIncricao.APTO;
    } else {
      status = StatusIncricao.INSCRITO;
    }
  }

  public boolean isElegivelParaEntrevista() {
    if (status == StatusIncricao.DESCLASSIFICADO) {
      return false;
    }
    Documentacao documentacao = processoSeletivo.getEtapaDocumentacao();
    if (documentacao == null) {
      return false;
    }
    Double notaDocumentacao = getNotaEtapa(documentacao);
    return notaDocumentacao != null
      && notaDocumentacao >= documentacao.getNotaMinima()
      && iraAtendeMinimo(documentacao);
  }

  public StatusIncricao getStatus() {
    return status;
  }

  public void setStatus(StatusIncricao status) {
    this.status = status;
  }

  public Double getNotaFinal() {
    return notaFinal;
  }

  public void setNotaFinal(Double notaFinal) {
    this.notaFinal = notaFinal;
  }

  public Aluno getAluno() {
    return aluno;
  }

  public ProcessoSeletivo getProcessoSeletivo() {
    return processoSeletivo;
  }

  public LocalDate getData() {
    return data;
  }

  public Map<Documentacao.OpcoesDocumentos, Map<String, Double>> getConsolidado() {
    return consolidado;
  }

  public double getIra() {
    return ira;
  }

  public boolean isIraEncontrado() {
    return iraEncontrado;
  }

  public Map<Etapa, double[]> getNotasPorEtapa() {
    return notasPorEtapa;
  }

  public void setNotaEtapa(Etapa etapa, double[] notas) {
    if (etapa == null || notas == null || notas.length == 0) {
      throw new IllegalArgumentException("A etapa e ao menos uma nota são obrigatórias.");
    }
    boolean pertenceAoProcesso = false;
    for (Etapa etapaProcesso : processoSeletivo.getEtapas()) {
      if (etapaProcesso == etapa) {
        pertenceAoProcesso = true;
        break;
      }
    }
    if (!pertenceAoProcesso) {
      throw new IllegalArgumentException("A etapa não pertence ao processo desta inscrição.");
    }
    notasPorEtapa.put(etapa, Arrays.copyOf(notas, notas.length));
  }

  public Double getNotaEtapa(Etapa etapa) {
    double[] notas = notasPorEtapa.get(etapa);
    return notas == null || notas.length == 0 ? null : notas[0];
  }
}
