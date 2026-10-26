import java.time.LocalDate;

public class main {
  public static void main(String[] args) {
    UniSelect uniSelect;
    Aluno aluno1 = new Aluno("João", "joao@email.com", "senha123");
    Aluno aluno2 = new Aluno("Maria", "maria@email.com", "senha456");

    Avaliador avaliador1 = new Avaliador("Carlos", "carlos@email.com", "senha789");
    
    LocalDate dataInicio = java.time.LocalDate.of(2026, 8, 17);
    LocalDate dataFim = java.time.LocalDate.of(2026, 8, 28);

    Etapa documentacao = new Etapa("Documentação", Etapa.tipoEtapa.DOCUMENTOS, 1, 7.0, dataInicio, dataFim);
    Etapa[] etapas = {documentacao};

    ProcessoSeletivo processo1 = new ProcessoSeletivo("Bolsa de IC", "Descrição da bolsa de IC", 2, etapas, ProcessoSeletivo.StatusProcesso.ABERTO);

    Inscricao inscricao1 = new Inscricao(aluno1, processo1);
    Inscricao inscricao2 = new Inscricao(aluno2, processo1);
    avaliador1.setProcessoSeletivo(processo1);

    
  }
}
