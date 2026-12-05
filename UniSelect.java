class UniSelect{

	private Aluno[] alunos;
	private Avaliador[] avaliadores;
	private ProcessoSeletivo[] processos;

	public UniSelect(Aluno[] alunos, Avaliador[] avaliadores, ProcessoSeletivo[] processos){
		this.alunos = alunos;
		this.avaliadores = avaliadores;
		this.processos = processos;
		atribuirIdsAusentes();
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
		return getProcessosVisiveis();
	}

	private ProcessoSeletivo[] getProcessosVisiveis() {
		int quantidade = 0;
		for (ProcessoSeletivo processo : processos) {
			if (processo != null) {
				quantidade++;
			}
		}

		ProcessoSeletivo[] processosVisiveis = new ProcessoSeletivo[quantidade];
		int indice = 0;
		for (ProcessoSeletivo processo : processos) {
			if (processo != null) {
				processosVisiveis[indice++] = processo;
			}
		}
		return processosVisiveis;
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
		validarNovoUsuario(aluno);
		atribuirId(aluno);
		for(int i = 0; i < alunos.length; i++){
			if(alunos[i] == null){
				alunos[i] = aluno;
				return;
			}
		}
		Aluno[] alunosAmpliados = new Aluno[alunos.length + 10];
		System.arraycopy(alunos, 0, alunosAmpliados, 0, alunos.length);
		alunosAmpliados[alunos.length] = aluno;
		this.alunos = alunosAmpliados;
	}
	public void addAvaliador(Avaliador avaliador){
		validarNovoUsuario(avaliador);
		atribuirId(avaliador);
		for(int i = 0; i < avaliadores.length; i++){
			if(avaliadores[i] == null){
				avaliadores[i] = avaliador;
				return;
			}
		}
		Avaliador[] avaliadoresAmpliados = new Avaliador[avaliadores.length + 10];
		System.arraycopy(avaliadores, 0, avaliadoresAmpliados, 0, avaliadores.length);
		avaliadoresAmpliados[avaliadores.length] = avaliador;
		this.avaliadores = avaliadoresAmpliados;
	}
	public void addProcesso(ProcessoSeletivo processo){
		if (processo == null) {
			throw new IllegalArgumentException("O processo seletivo é obrigatório.");
		}
		for(int i = 0; i < processos.length; i++){
			if(processos[i] == null){
				processos[i] = processo;
				return;
			}
		}

		ProcessoSeletivo[] processosAmpliados =
			new ProcessoSeletivo[processos.length + 10];
		System.arraycopy(processos, 0, processosAmpliados, 0, processos.length);
		processosAmpliados[processos.length] = processo;
		this.processos = processosAmpliados;
	}

	private void validarNovoUsuario(Usuario novoUsuario) {
		if (novoUsuario == null) {
			throw new IllegalArgumentException("O usuário é obrigatório.");
		}
		String email = novoUsuario.getEmail();
		if (email == null || email.trim().isEmpty()) {
			throw new IllegalArgumentException("O e-mail do usuário é obrigatório.");
		}
		for (Aluno aluno : alunos) {
			if (aluno != null && aluno.getEmail().equalsIgnoreCase(email)) {
				throw new IllegalStateException("Já existe um usuário cadastrado com este e-mail.");
			}
		}
		for (Avaliador avaliador : avaliadores) {
			if (avaliador != null && avaliador.getEmail().equalsIgnoreCase(email)) {
				throw new IllegalStateException("Já existe um usuário cadastrado com este e-mail.");
			}
		}
	}

	private void atribuirIdsAusentes() {
		for (Aluno aluno : alunos) {
			if (aluno != null && aluno.id <= 0) {
				atribuirId(aluno);
			}
		}
		for (Avaliador avaliador : avaliadores) {
			if (avaliador != null && avaliador.id <= 0) {
				atribuirId(avaliador);
			}
		}
	}

	private void atribuirId(Usuario usuario) {
		if (usuario.id > 0) {
			return;
		}
		int maiorId = 0;
		for (Aluno aluno : alunos) {
			if (aluno != null) {
				maiorId = Math.max(maiorId, aluno.id);
			}
		}
		for (Avaliador avaliador : avaliadores) {
			if (avaliador != null) {
				maiorId = Math.max(maiorId, avaliador.id);
			}
		}
		usuario.id = maiorId + 1;
	}
}
