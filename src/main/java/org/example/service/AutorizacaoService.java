package org.example.service;

import org.example.model.EventoAcesso;
import org.example.model.Usuario;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Servico de autorizacao com cadastro de usuarios mantido em memoria.
 */
public class AutorizacaoService {
    private final Map<String, Usuario> usuarios = new LinkedHashMap<>();
    private final PermanenciaService permanenciaService;

    /**
     * Cria o servico usando a permanencia para impedir entradas duplicadas
     * e saidas sem entrada registrada.
     *
     * @param permanenciaService servico de permanencia em memoria
     */
    public AutorizacaoService(PermanenciaService permanenciaService) {
        this.permanenciaService = permanenciaService;
        cadastrarUsuariosPadrao();
    }

    private void cadastrarUsuariosPadrao() {
        usuarios.put("USR001", new Usuario("USR001", "Erick Lima", true));
        usuarios.put("USR002", new Usuario("USR002", "Rodolfo Lima", true));
        usuarios.put("USR003", new Usuario("USR003", "Maria Silva", true));
        usuarios.put("USR999", new Usuario("USR999", "Usuario Desconhecido", false));
    }

    /**
     * Avalia se um evento de entrada ou saida pode ser autorizado.
     *
     * @param evento evento recebido via MQTT
     * @return resultado contendo status, mensagem e nome do usuario
     */
    public ResultadoAutorizacao avaliar(EventoAcesso evento) {
        Optional<Usuario> usuarioEncontrado = buscarUsuario(evento.getUsuarioId());

        if (usuarioEncontrado.isEmpty()) {
            return ResultadoAutorizacao.negado("Usuario inexistente no cadastro.", "Usuario Desconhecido");
        }

        Usuario usuario = usuarioEncontrado.get();
        evento.setNomeUsuario(usuario.getNome());

        if (!usuario.isAutorizado()) {
            return ResultadoAutorizacao.negado("Usuario nao autorizado.", usuario.getNome());
        }

        if ("ENTRADA".equalsIgnoreCase(evento.getTipoEvento()) && permanenciaService.estaDentro(usuario.getId())) {
            return ResultadoAutorizacao.negado("Entrada duplicada: usuario ja esta dentro do ambiente.", usuario.getNome());
        }

        if ("SAIDA".equalsIgnoreCase(evento.getTipoEvento()) && !permanenciaService.estaDentro(usuario.getId())) {
            return ResultadoAutorizacao.negado("Saida nao permitida: usuario nao possui entrada registrada.", usuario.getNome());
        }

        return ResultadoAutorizacao.autorizado("Usuario " + usuario.getNome() + " autorizado.", usuario.getNome());
    }

    /**
     * Busca um usuario pelo identificador.
     *
     * @param usuarioId identificador informado pelo sensor
     * @return usuario encontrado ou vazio
     */
    public Optional<Usuario> buscarUsuario(String usuarioId) {
        return Optional.ofNullable(usuarios.get(usuarioId));
    }

    /**
     * Resolve o nome usado no evento antes da publicacao MQTT.
     *
     * @param usuarioId identificador informado no menu
     * @return nome cadastrado ou Usuario Desconhecido
     */
    public String nomeParaEvento(String usuarioId) {
        return buscarUsuario(usuarioId).map(Usuario::getNome).orElse("Usuario Desconhecido");
    }

    /**
     * Lista todos os usuarios cadastrados na simulacao.
     *
     * @return colecao com todos os usuarios cadastrados
     */
    public Collection<Usuario> listarUsuarios() {
        return usuarios.values();
    }

    /**
     * Lista os identificadores que possuem acesso autorizado.
     *
     * @return conjunto com os identificadores autorizados
     */
    public Set<String> idsAutorizados() {
        return usuarios.values()
                .stream()
                .filter(Usuario::isAutorizado)
                .map(Usuario::getId)
                .collect(Collectors.toSet());
    }

    /**
     * Resultado da avaliacao de autorizacao.
     */
    public static class ResultadoAutorizacao {
        private final boolean autorizado;
        private final String mensagem;
        private final String nomeUsuario;

        private ResultadoAutorizacao(boolean autorizado, String mensagem, String nomeUsuario) {
            this.autorizado = autorizado;
            this.mensagem = mensagem;
            this.nomeUsuario = nomeUsuario;
        }

        /**
         * Cria um resultado autorizado.
         *
         * @param mensagem mensagem explicativa
         * @param nomeUsuario nome do usuario autorizado
         * @return resultado autorizado
         */
        public static ResultadoAutorizacao autorizado(String mensagem, String nomeUsuario) {
            return new ResultadoAutorizacao(true, mensagem, nomeUsuario);
        }

        /**
         * Cria um resultado negado.
         *
         * @param mensagem mensagem explicativa
         * @param nomeUsuario nome do usuario avaliado
         * @return resultado negado
         */
        public static ResultadoAutorizacao negado(String mensagem, String nomeUsuario) {
            return new ResultadoAutorizacao(false, mensagem, nomeUsuario);
        }

        /**
         * Verifica se a avaliacao permitiu o acesso.
         *
         * @return {@code true} quando o acesso foi autorizado
         */
        public boolean isAutorizado() {
            return autorizado;
        }

        /**
         * Retorna a mensagem explicativa da avaliacao.
         *
         * @return mensagem de autorizacao
         */
        public String getMensagem() {
            return mensagem;
        }

        /**
         * Retorna o nome associado ao usuario avaliado.
         *
         * @return nome do usuario avaliado
         */
        public String getNomeUsuario() {
            return nomeUsuario;
        }
    }
}
