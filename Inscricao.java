import java.time.LocalDate;

public class Inscricao {
  public enum StatusCandidato {
    INSCRITO, APTO, DESCLASSIFICADO, CLASSIFICADO, CLASSIFICAVEL
  }

  private LocalDate data;
  private StatusCandidato status;
  private double notaFinal;
  private Aluno aluno;
  private ProcessoSeletivo processoSeletivo;

  public Inscricao(Aluno aluno, ProcessoSeletivo processoSeletivo){
    this.aluno = aluno;
    this.processoSeletivo = processoSeletivo;
    this.data = LocalDate.now();
    this.status = StatusCandidato.INSCRITO;

  }

  public void setStatus(StatusCandidato status){
    this.status = status;
  }

  public boolean podeAgendar(){
    return true;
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
