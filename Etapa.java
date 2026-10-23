import java.time.LocalDate;

public class Etapa {
  public enum tipoEtapa {
    DOCUMENTOS, DINAMICA, ENTREVISTA, PROVA
  }

  private String nome;
  private tipoEtapa tipo;
  private double peso;
  private double notaMinima;
  private LocalDate dataInicio;
  private LocalDate dataFim;
  
  public Etapa(String nome, tipoEtapa tipo, double peso, double notaMinima, LocalDate dataInicio, LocalDate dataFim){
    this.nome = nome;
    this.tipo = tipo;
    this.peso = peso;
    this.notaMinima = notaMinima;
    this.dataInicio = dataInicio;
    this.dataFim = dataFim;
  }

  public boolean verificarEliminacao(double nota){
    return nota < notaMinima;
  }

  public String getNome() {
    return nome;
  }
  public void setNome(String nome) {
    this.nome = nome;
  }
  public tipoEtapa getTipo() {
    return tipo;
  }
  public void setTipo(tipoEtapa tipo) {
    this.tipo = tipo;
  }
  public double getPeso() {
    return peso;
  }
  public void setPeso(double peso) {
    this.peso = peso;
  }
  public double getNotaMinima() {
    return notaMinima;
  }
  public void setNotaMinima(double notaMinima) {
    this.notaMinima = notaMinima;
  }
  public LocalDate getDataInicio(){
    return dataInicio;
  }
  public void setDataInicio(LocalDate dataInicio){
    this.dataInicio = dataInicio;
  }
  public LocalDate getDataFim(){
    return dataFim;
  }
  public void setDataFim(LocalDate dataFim){
    this.dataFim = dataFim;
  }
}
