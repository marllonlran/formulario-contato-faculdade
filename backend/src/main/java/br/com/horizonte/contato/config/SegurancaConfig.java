package br.com.horizonte.contato.config;

import java.io.IOException;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.authentication.logout.HttpStatusReturningLogoutSuccessHandler;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;
import org.springframework.security.web.util.matcher.RequestMatcher;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Configuration
public class SegurancaConfig {

    private static final String PAGINA_LOGIN = "/admin/login";
    private static final int TAMANHO_MINIMO_DA_SENHA = 12;

    // Só carrega arquivos do próprio site e as fontes do Google; impede scripts injetados
    private static final String POLITICA_DE_CONTEUDO = "default-src 'self'; "
            + "style-src 'self' https://fonts.googleapis.com; font-src https://fonts.gstatic.com; "
            + "object-src 'none'; base-uri 'none'; form-action 'self'; frame-ancestors 'none'";

    @Bean
    SecurityFilterChain seguranca(HttpSecurity http, LimiteDeLogin limite) throws Exception {
        http
                .authorizeHttpRequests(regras -> regras
                        .requestMatchers(HttpMethod.POST, "/api/contatos").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/ping").permitAll()
                        .requestMatchers(HttpMethod.GET, PAGINA_LOGIN, "/admin/login.html", "/admin/login.js",
                                "/admin/comum.js", "/admin/admin.css").permitAll()
                        .requestMatchers("/error").permitAll()
                        .requestMatchers("/admin", "/admin/**", "/api/admin/**").hasRole("ADMIN")
                        .anyRequest().denyAll())
                .formLogin(login -> login
                        .loginPage(PAGINA_LOGIN)
                        .usernameParameter("usuario")
                        .passwordParameter("senha")
                        .successHandler((requisicao, resposta, autenticacao) -> {
                            limite.limpar(requisicao);
                            resposta.setStatus(HttpStatus.NO_CONTENT.value());
                        })
                        .failureHandler((requisicao, resposta, excecao) -> {
                            limite.registrarFalha(requisicao);
                            resposta.setStatus(HttpStatus.UNAUTHORIZED.value());
                        }))
                .logout(sair -> sair
                        .logoutUrl("/admin/sair")
                        .logoutSuccessHandler(new HttpStatusReturningLogoutSuccessHandler(HttpStatus.NO_CONTENT)))
                .exceptionHandling(erros -> erros
                        .authenticationEntryPoint((requisicao, resposta, excecao) -> {
                            String caminho = requisicao.getRequestURI();
                            if (caminho.equals("/admin") || caminho.startsWith("/admin/")) {
                                resposta.sendRedirect(PAGINA_LOGIN);
                            } else {
                                resposta.setStatus(HttpStatus.UNAUTHORIZED.value());
                            }
                        }))
                // O formulário público não usa sessão, então não precisa do token CSRF
                .csrf(csrf -> csrf.spa().ignoringRequestMatchers("/api/contatos"))
                .cors(Customizer.withDefaults())
                .headers(cabecalhos -> cabecalhos
                        .contentSecurityPolicy(politica -> politica.policyDirectives(POLITICA_DE_CONTEUDO)))
                .addFilterBefore(new FiltroDeBloqueio(limite), UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    PasswordEncoder codificadorDeSenha() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    UserDetailsService administrador(@Value("${app.admin.usuario}") String usuario,
            @Value("${app.admin.senha}") String senha, PasswordEncoder codificador) {
        if (senha.length() < TAMANHO_MINIMO_DA_SENHA) {
            throw new IllegalStateException(
                    "ADMIN_SENHA deve ter pelo menos " + TAMANHO_MINIMO_DA_SENHA + " caracteres.");
        }
        return new InMemoryUserDetailsManager(
                User.withUsername(usuario).password(codificador.encode(senha)).roles("ADMIN").build());
    }

    private static class FiltroDeBloqueio extends OncePerRequestFilter {

        private static final RequestMatcher ENVIO_DE_LOGIN = PathPatternRequestMatcher.withDefaults()
                .matcher(HttpMethod.POST, PAGINA_LOGIN);

        private final LimiteDeLogin limite;

        FiltroDeBloqueio(LimiteDeLogin limite) {
            this.limite = limite;
        }

        @Override
        protected boolean shouldNotFilter(HttpServletRequest requisicao) {
            // Mesmo comparador do Spring Security, para endereços codificados não escaparem do limite
            return !ENVIO_DE_LOGIN.matches(requisicao);
        }

        @Override
        protected void doFilterInternal(HttpServletRequest requisicao, HttpServletResponse resposta,
                FilterChain cadeia) throws ServletException, IOException {
            if (limite.bloqueado(requisicao)) {
                resposta.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
                return;
            }
            cadeia.doFilter(requisicao, resposta);
        }
    }
}
