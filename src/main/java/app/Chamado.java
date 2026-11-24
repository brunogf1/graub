package app;

/** Domínio: resumo persistido do chamado e estado do checklist obrigatório. */
public record Chamado(long id, String numero, String titulo, String descricao,
                      String responsavel, String status, int completude, String pendencias) { }
