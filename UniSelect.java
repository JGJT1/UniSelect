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

	public void setAlunos(Aluno[] alunos) {
		this.alunos = alunos;
	}
	public void setAvaliadores(Avaliador[] avaliadores) {
		this.avaliadores = avaliadores;
	}
	public void setProcessos(ProcessoSeletivo[] processos) {
		this.processos = processos;
	}
	public void addAluno(Aluno aluno){
		for(int i = 0; i < alunos.length; i++){
			if(alunos[i] == null){
				alunos[i] = aluno;
				break;
			}
		}
	}
	public void addAvaliador(Avaliador avaliador){
		for(int i = 0; i < avaliadores.length; i++){
			if(avaliadores[i] == null){
				avaliadores[i] = avaliador;
				break;
			}
		}
	}
	public void addProcesso(ProcessoSeletivo processo){
		for(int i = 0; i < processos.length; i++){
			if(processos[i] == null){
				processos[i] = processo;
				break;
			}
		}
	}
}
