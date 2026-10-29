import java.time.LocalDate;

public class Documentacao extends Etapa {
  public enum OpcoesDocumentos {
    IRA, HISTORICO, CV, CI
  }

  private OpcoesDocumentos[] documentosExigidos;

  public Documentacao(double peso, LocalDate dataInicio, LocalDate dataFim, OpcoesDocumentos[] documentosExigidos){
    super("Documentação", peso, dataInicio, dataFim);
    this.documentosExigidos = documentosExigidos;
  
  }
  public double calcularNota(){
    return 0;
  }

  public OpcoesDocumentos[] getDocumentosExigidos() {
    return documentosExigidos;
  }
}