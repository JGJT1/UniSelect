import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public abstract class Etapa {
  private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

  private String nome;
  private double peso;
  private double notaMinima;
  private LocalDate dataInicio;
  private LocalDate dataFim;
  private Inscricao[] inscricoes = new Inscricao[10];
  
  public Etapa(String nome, double peso, LocalDate dataInicio, LocalDate dataFim){
    this.nome = nome;
    this.peso = peso;
    this.dataInicio = dataInicio;
    this.dataFim = dataFim;
  }

  public abstract Double calcularNota(Inscricao inscricao);

  public Inscricao[] getInscricoes(){
    return inscricoes;
  }
  public void setInscricoes(Inscricao[] inscricoes){
    this.inscricoes = inscricoes;
  }
  public String getNome() {
    return nome;
  }
  public void setNome(String nome) {
    this.nome = nome;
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
  public String getDataInicioFormatada() {
    return dataInicio.format(FORMATO_DATA);
  }
  public void setDataInicio(LocalDate dataInicio){
    this.dataInicio = dataInicio;
  }
  public LocalDate getDataFim(){
    return dataFim;
  }
  public String getDataFimFormatada() {
    return dataFim.format(FORMATO_DATA);
  }
  public void setDataFim(LocalDate dataFim){
    this.dataFim = dataFim;
  }
}
