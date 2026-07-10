package org.example.service;

import org.example.model.EventoAcesso;
import org.example.model.Usuario;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

public class AutorizacaoService {
    private final Map<String, Usuario> usuarios = new LinkedHashMap<>();
    private final PermanenciaService permanenciaService;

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

    public Optional<Usuario> buscarUsuario(String usuarioId) {
        return Optional.ofNullable(usuarios.get(usuarioId));
    }

    public String nomeParaEvento(String usuarioId) {
        return buscarUsuario(usuarioId).map(Usuario::getNome).orElse("Usuario Desconhecido");
    }

    public Collection<Usuario> listarUsuarios() {
        return usuarios.values();
    }

    public Set<String> idsAutorizados() {
        return usuarios.values()
                .stream()
                .filter(Usuario::isAutorizado)
                .map(Usuario::getId)
                .collect(Collectors.toSet());
    }

    public static class ResultadoAutorizacao {
        private final boolean autorizado;
        private final String mensagem;
        private final String nomeUsuario;

        private ResultadoAutorizacao(boolean autorizado, String mensagem, String nomeUsuario) {
            this.autorizado = autorizado;
            this.mensagem = mensagem;
            this.nomeUsuario = nomeUsuario;
        }

        public static ResultadoAutorizacao autorizado(String mensagem, String nomeUsuario) {
            return new ResultadoAutorizacao(true, mensagem, nomeUsuario);
        }

        public static ResultadoAutorizacao negado(String mensagem, String nomeUsuario) {
            return new ResultadoAutorizacao(false, mensagem, nomeUsuario);
        }

        public boolean isAutorizado() {
            return autorizado;
        }

        public String getMensagem() {
            return mensagem;
        }

        public String getNomeUsuario() {
            return nomeUsuario;
        }
    }
}
