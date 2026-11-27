package app;
import java.time.LocalDateTime;
/** Domínio: evidência vinculada a uma etapa, com autor e instante de registro. */
public record Evidencia(long id,String etapa,String tipo,String descricao,String caminhoArquivo,String autor,LocalDateTime data){}
