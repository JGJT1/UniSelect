import java.time.LocalDate;

public class Documentacao extends Etapa {
  public enum OpcoesDocumentos {
    IRA, HISTORICO, CV, CI
  }

  private OpcoesDocumentos[] documentosExigidos;
  private double iraMinima;

  public Documentacao(double peso, LocalDate dataInicio, LocalDate dataFim, OpcoesDocumentos[] documentosExigidos){
    super("Documentação", peso, dataInicio, dataFim);
    this.documentosExigidos = documentosExigidos;
  
  }
  public Double calcularNota(Inscricao inscricao) {
    return inscricao.getNotaEtapa(this);
  }

  public OpcoesDocumentos[] getDocumentosExigidos() {
    return documentosExigidos;
  }

  public double getIraMinima() {
    return iraMinima;
  }

  public void setIraMinima(double iraMinima) {
    this.iraMinima = iraMinima;
  }
}