package um.tesoreria.aud.rest.configuration;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * Autentica la ingesta de eventos con una API key distinta por emisor.
 *
 * <p>El emisor declara su identidad en {@code X-Audit-Service} y su clave en
 * {@code X-API-Key}; la clave debe coincidir con la configurada para ese emisor.
 * La lectura no pasa por este filtro (usa JWT + permiso en el controller).</p>
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class AuditApiKeyFilter extends OncePerRequestFilter {

    private static final String HEADER = "X-API-Key";
    private static final String SERVICE_HEADER = "X-Audit-Service";

    private static final Set<String> PROTECTED_PATHS = Set.of(
            "/api/tesoreria/auditoria/evento",
            "/api/tesoreria/auditoria/evento/",
            "/api/tesoreria/auditoria/evento/lote");

    private final Map<String, String> keysByService = new HashMap<>();

    public AuditApiKeyFilter(
            @Value("${app.api-keys.tesoreria-core:}") String coreKey,
            @Value("${app.api-keys.tesoreria-mercadopago:}") String mpKey,
            @Value("${app.api-keys.tesoreria-guarani:}") String guaraniKey) {
        keysByService.put("tesoreria-core", coreKey);
        keysByService.put("tesoreria-mercadopago", mpKey);
        keysByService.put("tesoreria-guarani", guaraniKey);
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        if (!"POST".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        return !PROTECTED_PATHS.contains(pathWithoutContext(request));
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String emitter = request.getHeader(SERVICE_HEADER);
        if (emitter == null || emitter.isBlank() || !keysByService.containsKey(emitter)) {
            writeError(response, HttpServletResponse.SC_UNAUTHORIZED,
                    "Falta o es inválida la cabecera " + SERVICE_HEADER);
            return;
        }
        String expected = keysByService.get(emitter);
        if (expected == null || expected.isBlank()) {
            writeError(response, HttpServletResponse.SC_SERVICE_UNAVAILABLE,
                    "API key no configurada para el emisor " + emitter);
            return;
        }
        String provided = request.getHeader(HEADER);
        if (provided == null || !MessageDigest.isEqual(
                expected.getBytes(StandardCharsets.UTF_8),
                provided.getBytes(StandardCharsets.UTF_8))) {
            writeError(response, HttpServletResponse.SC_UNAUTHORIZED,
                    "Falta o es inválida la cabecera " + HEADER);
            return;
        }
        filterChain.doFilter(request, response);
    }

    private String pathWithoutContext(HttpServletRequest request) {
        String uri = request.getRequestURI();
        String context = request.getContextPath();
        return context == null || context.isEmpty() ? uri : uri.substring(context.length());
    }

    private void writeError(HttpServletResponse response, int status, String message) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json");
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.getWriter().write("{\"error\":\"Unauthorized\",\"message\":\"" + message + "\"}");
    }
}
