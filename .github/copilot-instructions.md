# Instruções do Copilot — Projeto UniSelect (POO em Java)

## Escopo
O UniSelect é um sistema desktop desenvolvido em Java para a disciplina de Programação Orientada a Objetos (CK0282)[cite: 54]. O foco é a correta aplicação dos pilares da POO (Herança, Polimorfismo, Encapsulamento, Abstração) e separação entre a lógica de negócio e a interface gráfica.

## Stack e Arquitetura
- **Linguagem:** Java puro (Vanilla).
- **Interface Gráfica:** `javax.swing` e `java.awt` (layouts como `BorderLayout`, `GridBagLayout`).
- **Persistência:** O sistema DEVE salvar e carregar seu estado em disco usando manipulação de arquivos nativa do Java (ex: `ObjectOutputStream` para Serialização ou arquivos de texto puro).
- NUNCA sugira frameworks web (Spring Boot, Jakarta EE).
- NUNCA sugira bancos de dados relacionais (MySQL, PostgreSQL) ou ORMs (Hibernate)[cite: 55].
- NUNCA sugira JavaFX; a interface gráfica deve ser estritamente em Swing.

## Modelagem e Entidades (UML)
Siga estritamente a hierarquia do diagrama UML do projeto:
- **Usuários:** Superclasse abstrata `Usuario`, com as subclasses `Avaliador` e `Aluno`[cite: 56].
- **Processos Seletivos:** Classe `ProcessoSeletivo` que agrega múltiplas instâncias de `Etapa` e `Inscricao`[cite: 56].
- **Etapas (Polimorfismo):** Superclasse (ou interface) `Etapa`, com subclasses como `Documentacao` e `EtapaPresencial`[cite: 56]. Novas etapas devem estender essa base e implementar o método de cálculo de nota.
- **Outras entidades essenciais:** `Agendamento`, `Inscricao` e `Documento`[cite: 56].

## Regras de Negócio (Validações Críticas)
Ao gerar lógica de serviço, classes de domínio ou interfaces, respeite estas regras:
- **RN01:** Se a nota em uma etapa for menor que a nota mínima configurada, o status do candidato muda para "Desclassificado" e o agendamento de próximas etapas é bloqueado[cite: 55].
- **RN02 e RN03 (Conflitos):** Slots de horários de entrevista/encontro só podem ser selecionados por um único candidato (ou grupo, se aplicável). Após seleção, ficam indisponíveis[cite: 55].
- **RN04:** A nota final é uma média ponderada calculada automaticamente usando os pesos definidos pelo Avaliador nas etapas[cite: 55].
- **RN07:** A inscrição só é permitida enquanto a primeira etapa estiver acontecendo[cite: 55].

## Convenções de Implementação em Swing
- Separe completamente a lógica de negócio das classes de interface (Views).
- Prefira usar Padrão Observer ou Listeners personalizados para atualizar a View quando o estado do modelo mudar.
- Ao gerar telas (ex: "Tela de Inscrição" ou "Painel do Avaliador"), componentize os elementos (divida painéis complexos em classes menores estendendo `JPanel`).
- Trate exceções na camada de negócio e exiba mensagens amigáveis na UI usando `JOptionPane`.