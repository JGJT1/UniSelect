import java.time.LocalDate;

public class Inscricao {
  public enum StatusIncricao {
    INSCRITO, APTO, DESCLASSIFICADO, CLASSIFICADO, CLASSIFICAVEL
  }

  private LocalDate data;
  private StatusIncricao status;
  private double notaFinal;
  private Aluno aluno;
  private ProcessoSeletivo processoSeletivo;

  public Inscricao(Aluno aluno, ProcessoSeletivo processoSeletivo){
    this.aluno = aluno;
    this.processoSeletivo = processoSeletivo;
    this.data = LocalDate.now();
    this.status = StatusIncricao.INSCRITO;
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
}
