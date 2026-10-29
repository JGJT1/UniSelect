import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Inscricao {
  public enum StatusIncricao {
    INSCRITO, APTO, DESCLASSIFICADO, CLASSIFICADO, CLASSIFICAVEL
  }

  private LocalDate data;
  private StatusIncricao status;
  private double notaFinal;
  private Aluno aluno;
  private ProcessoSeletivo processoSeletivo;
  private double ira;
  private Map<Documentacao.OpcoesDocumentos, Map<String, Double>> consolidado;
  private Map<Etapa, double[]> notasPorEtapa;

  public Inscricao(Aluno aluno, ProcessoSeletivo processoSeletivo) {
    this.aluno = aluno;
    this.processoSeletivo = processoSeletivo;
    this.data = LocalDate.now();
    this.status = StatusIncricao.INSCRITO;
    this.consolidado = new HashMap<>();
    for (Documentacao.OpcoesDocumentos opcao : Documentacao.OpcoesDocumentos.values()) {
      this.consolidado.put(opcao, new HashMap<>());
    }
    this.notasPorEtapa = new HashMap<Etapa, double[]>();
  }

  public void enviarDocumentos(String[] documentos) {
    int i = 0;

    Documentacao documentacao = getEtapaDocumentacao();
    for (Documentacao.OpcoesDocumentos opcao : documentacao.getDocumentosExigidos()) {
      if (opcao == Documentacao.OpcoesDocumentos.IRA) {
        continue;
      }

      String textoDocumento = documentos[i];

      Map<String, Double> infoDocumento = new HashMap<>();
      infoDocumento.put(textoDocumento, null);

      consolidado.put(opcao, infoDocumento);

      if (opcao == Documentacao.OpcoesDocumentos.HISTORICO) {
          extrairIra(textoDocumento);
      }
      i++;
    }
  }

  private void extrairIra(String textoHistorico) {
    String regex = "(?i)ira\\s*-\\s*individual\\s*:\\s*(\\d+(?:\\.\\d+)?)";
    Pattern padrao = Pattern.compile(regex);
    Matcher buscador = padrao.matcher(textoHistorico);

    if (buscador.find()) {
      this.ira = Double.parseDouble(buscador.group(1));
      validarIra();
    } else {
      System.err.println("Aviso: Valor do IRA não encontrado no Histórico!");
    }
  }

  public void setNotaDocumentacao(double[] nota) {
    int i = 0;
    Documentacao documentacao = getEtapaDocumentacao();
    for (Documentacao.OpcoesDocumentos opcao : documentacao.getDocumentosExigidos()) {
      if (opcao == Documentacao.OpcoesDocumentos.IRA) {
        continue;
      }

      Map<String, Double> infoDocumento = consolidado.get(opcao);
      String documento = infoDocumento.keySet().iterator().next();
      infoDocumento.put(documento, nota[i]);
      i++;
    }
    double media = mediaDocumentos();

    setNotaEtapa(documentacao, new double[]{media});
  }

  private double mediaDocumentos() {
    double soma = 0;
    int cont = 0;

    for (Documentacao.OpcoesDocumentos opcao : getEtapaDocumentacao().getDocumentosExigidos()) {
      if (opcao == Documentacao.OpcoesDocumentos.IRA) {
        continue;
      }

      Map<String, Double> infoDocumento = consolidado.get(opcao);
      if (infoDocumento.isEmpty()) {
        continue;
      }

      Double nota = infoDocumento.values().iterator().next();
      if (nota != null) {
        soma += nota;
        cont++;
      }
    }
    return cont > 0 ? soma / cont : 0;
  }

  private Documentacao getEtapaDocumentacao() {
    for (Etapa etapa : processoSeletivo.getEtapas()) {
      if (etapa instanceof Documentacao) {
        return (Documentacao) etapa;
      }
    }

    throw new IllegalStateException("O processo seletivo não possui etapa de Documentação.");
  }

  private void validarIra() {
    Documentacao documentacao = getEtapaDocumentacao();
    for (Documentacao.OpcoesDocumentos opcao : documentacao.getDocumentosExigidos()) {
      if (opcao == Documentacao.OpcoesDocumentos.IRA
          && ira < documentacao.getNotaMinima()) {
        this.status = StatusIncricao.DESCLASSIFICADO;
        return;
      }
    }
  }

  public StatusIncricao getStatus(){
    return status;
  }
  public void setStatus(StatusIncricao status){
    this.status = status;
  }
  public double getNotaFinal() {
    return notaFinal;
  }
  public void setNotaFinal(double notaFinal) {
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

  public Map<Etapa, double[]> getNotasPorEtapa() {
    return notasPorEtapa;
  }

  public void setNotaEtapa(Etapa etapa, double[] nota) {
    notasPorEtapa.put(etapa, nota);
  }
}