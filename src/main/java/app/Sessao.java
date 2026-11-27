package app;
/** Aplicação: mantém o usuário autenticado enquanto as janelas Swing estão abertas. */
public final class Sessao { private static Usuario usuario; private Sessao(){} public static Usuario usuario(){return usuario;} public static void iniciar(Usuario u){usuario=u;} public static void encerrar(){usuario=null;} }
