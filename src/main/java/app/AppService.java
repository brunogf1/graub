package app;

import app.dao.ChamadoDAO;
import app.dao.EvidenciaDAO;
import app.dao.UsuarioDAO;
import java.io.IOException;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;

/** Aplicação: coordena os DAOs e aplica as regras de chamados e evidências. */
public final class AppService {
    public static final List<String> ETAPAS = List.of(
            "Identificação", "Análise", "Correção", "Teste", "Validação do usuário");
    public static final List<String> TIPOS = List.of(
            "Descrição", "Print", "Resultado de teste", "Aprovação");
    private static final List<RegraObrigatoria> OBRIGATORIAS = List.of(
            new RegraObrigatoria("Identificação", "Descrição"),
            new RegraObrigatoria("Teste", "Resultado de teste"),
            new RegraObrigatoria("Validação do usuário", "Aprovação"));

    private static final ChamadoDAO CHAMADO_DAO = new ChamadoDAO();
    private static final EvidenciaDAO EVIDENCIA_DAO = new EvidenciaDAO();
    private static final UsuarioDAO USUARIO_DAO = new UsuarioDAO();

    private AppService() { }

    public static void criarUsuarioInicial() {
        try {
            if (!USUARIO_DAO.existePorEmail("usu")) {
                USUARIO_DAO.inserir("Maria Souza", "usu", hash("123"));
            }
        } catch (SQLException e) {
            throw erro(e);
        }
    }

    public static Usuario autenticar(String email, String senha) {
        try {
            return USUARIO_DAO.autenticar(email, hash(senha));
        } catch (SQLException e) {
            throw erro(e);
        }
    }

    public static List<Chamado> listar(String busca) {
        try {
            List<Chamado> resultado = new ArrayList<>();
            for (Chamado chamado : CHAMADO_DAO.listar(busca)) {
                resultado.add(comCompletude(chamado));
            }
            return resultado;
        } catch (SQLException e) {
            throw erro(e);
        }
    }

    public static Chamado porNumero(String numero) {
        try {
            Chamado chamado = CHAMADO_DAO.buscarPorNumero(numero);
            return chamado == null ? null : comCompletude(chamado);
        } catch (SQLException e) {
            throw erro(e);
        }
    }

    public static void salvarChamado(String numero, String titulo, String descricao,
                                     String responsavel, long usuarioId, Long chamadoId) {
        if (numero == null || !numero.matches("\\d+")) {
            throw new IllegalArgumentException("O número deve conter apenas dígitos.");
        }
        if (titulo == null || titulo.isBlank() || descricao == null || descricao.isBlank()
                || responsavel == null || responsavel.isBlank()) {
            throw new IllegalArgumentException("Preencha título, descrição e responsável.");
        }
        Chamado chamado = new Chamado(chamadoId == null ? 0 : chamadoId, numero, titulo,
                descricao, responsavel, "Aberto", 0, "");
        try {
            CHAMADO_DAO.salvar(chamado, usuarioId);
        } catch (SQLException e) {
            throw erro(e);
        }
    }

    public static void excluir(long chamadoId) {
        try {
            CHAMADO_DAO.excluir(chamadoId);
        } catch (SQLException e) {
            throw erro(e);
        }
    }

    public static List<Evidencia> evidencias(long chamadoId) {
        try {
            return EVIDENCIA_DAO.listarPorChamado(chamadoId);
        } catch (SQLException e) {
            throw erro(e);
        }
    }

    public static void adicionarEvidencia(long chamadoId, String etapa, String tipo, String descricao,
                                          Path arquivo, long usuarioId) {
        if (!ETAPAS.contains(etapa)) throw new IllegalArgumentException("Escolha uma etapa válida.");
        if (!TIPOS.contains(tipo)) throw new IllegalArgumentException("Escolha um tipo de evidência válido.");
        if (descricao == null || descricao.isBlank()) throw new IllegalArgumentException("Descreva a evidência.");

        try {
            Chamado chamado = CHAMADO_DAO.buscarPorId(chamadoId);
            if (chamado == null) throw new IllegalArgumentException("Chamado não encontrado.");
            if ("Concluído".equals(chamado.status())) {
                throw new IllegalArgumentException("Não é possível adicionar evidências a um chamado concluído.");
            }
            if (EVIDENCIA_DAO.existe(chamadoId, etapa, tipo)) {
                throw new IllegalArgumentException("Já existe evidência desse tipo nesta etapa.");
            }

            EVIDENCIA_DAO.inserir(chamadoId, etapa, tipo, descricao, arquivo, usuarioId);
            atualizarStatus(chamadoId);
        } catch (IOException | SQLException e) {
            throw erro(e);
        }
    }

    public static void concluir(long chamadoId) {
        Chamado chamado = listar("").stream()
                .filter(item -> item.id() == chamadoId)
                .findFirst()
                .orElse(null);
        if (chamado == null) throw new IllegalArgumentException("Chamado não encontrado.");
        if (chamado.completude() < 100) {
            throw new IllegalArgumentException("Faltam evidências obrigatórias: " + chamado.pendencias());
        }
        try {
            CHAMADO_DAO.atualizarStatus(chamadoId, "Concluído");
        } catch (SQLException e) {
            throw erro(e);
        }
    }

    public static String tipoObrigatorio(String etapa) {
        return switch (etapa) {
            case "Identificação" -> "Descrição";
            case "Teste" -> "Resultado de teste";
            case "Validação do usuário" -> "Aprovação";
            default -> null;
        };
    }

    public static List<String> responsaveis() {
        return List.of("Maria Souza", "Carlos Lima", "João Pereira");
    }

    private static Chamado comCompletude(Chamado chamado) throws SQLException {
        List<String> pendencias = new ArrayList<>();
        int cumpridas = 0;
        for (RegraObrigatoria regra : OBRIGATORIAS) {
            if (EVIDENCIA_DAO.existe(chamado.id(), regra.etapa(), regra.tipo())) {
                cumpridas++;
            } else {
                pendencias.add(regra.etapa() + ": " + regra.tipo());
            }
        }
        int completude = cumpridas * 100 / OBRIGATORIAS.size();
        return new Chamado(chamado.id(), chamado.numero(), chamado.titulo(), chamado.descricao(),
                chamado.responsavel(), chamado.status(), completude, String.join("; ", pendencias));
    }

    private static void atualizarStatus(long chamadoId) throws SQLException {
        int etapaMaisAvancada = 0;
        for (Evidencia evidencia : EVIDENCIA_DAO.listarPorChamado(chamadoId)) {
            int indice = ETAPAS.indexOf(evidencia.etapa());
            if (indice > etapaMaisAvancada) etapaMaisAvancada = indice;
        }
        String[] status = {"Aberto", "Em análise", "Em correção", "Em teste", "Em validação"};
        CHAMADO_DAO.atualizarStatus(chamadoId, status[etapaMaisAvancada]);
    }

    private static String hash(String valor) {
        try {
            byte[] bytes = MessageDigest.getInstance("SHA-256")
                    .digest(valor.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(bytes);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 não está disponível nesta JVM.", e);
        }
    }

    private static IllegalStateException erro(Exception e) {
        return new IllegalStateException("Erro ao acessar os dados locais: " + e.getMessage(), e);
    }

    private record RegraObrigatoria(String etapa, String tipo) { }
}

