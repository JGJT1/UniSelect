class UniSelect{

	private Aluno[] alunos = new Aluno[10];
	private Avaliador[] avaliadores = new Avaliador[10];
	private ProcessoSeletivo[] processos = new ProcessoSeletivo[10];

	public UniSelect(Aluno[] alunos, Avaliador[] avaliadores, ProcessoSeletivo[] processos){
		this.alunos = alunos;
		this.avaliadores = avaliadores;
		this.processos = processos;
	}

	// void salvarEstado(){

	// }

	// void carregarEstado(){

	// }

	public Aluno[] getAlunos() {
		return alunos;
	}

	public Avaliador[] getAvaliadores() {
		return avaliadores;
	}

	public ProcessoSeletivo[] getProcessos() {
		return processos;
	}
}
