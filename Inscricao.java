import java.time.LocalDate;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Inscricao {
  public enum StatusIncricao {
    INSCRITO, APTO, DESCLASSIFICADO, CLASSIFICADO, CLASSIFICAVEL
  }

  private static final EnumSet<Documentacao.OpcoesDocumentos> OPCOES_SEM_IRA = EnumSet.complementOf(EnumSet.of(Documentacao.OpcoesDocumentos.IRA));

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
    this.consolidado = new HashMap<>(); // Não esqueça de inicializar o Map
    this.notasPorEtapa = new HashMap<>();
  }

  public void enviarDocumentos(String[] documentos) {
    int i = 0;

    for (Documentacao.OpcoesDocumentos opcao : OPCOES_SEM_IRA) {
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
    } else {
      System.err.println("Aviso: Valor do IRA não encontrado no Histórico!");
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

  public void setNotaEtapa(Etapa etapa, double[] nota) {
    notasPorEtapa.put(etapa, nota);
  }
}