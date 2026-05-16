package dan.ms.tp.msusuarios.rest;

import dan.ms.tp.msusuarios.modelo.Echo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Controlador de diagnóstico/echo — solo activo en el perfil "dev".
 *
 * @Profile("dev") garantiza que este bean NO se registre en producción,
 * evitando la exposición de información de red interna (IP, puerto, hostname).
 */
@Profile("dev")
@RestController
@RequestMapping("api/echo")
@Tag(name = "Echo (dev)", description = "Diagnóstico de peticiones HTTP — solo en desarrollo")
public class EchoController {

    private static final Logger log = LoggerFactory.getLogger(EchoController.class);

    private Echo buildEcho(HttpServletRequest request) {
        log.debug("Echo request: method={} uri={}", request.getMethod(), request.getRequestURI());
        Echo echo = new Echo();
        echo.setMetodo(request.getMethod());
        // Concatenamos info de red — solo exponer en dev
        echo.setServer(request.getServerName()
                + " | " + request.getLocalAddr()
                + ":" + request.getLocalPort());
        return echo;
    }

    private Echo buildEcho(Echo echoReq, HttpServletRequest request) {
        Echo echo = buildEcho(request);
        echo.setPayload(echoReq.getPayload());
        return echo;
    }

    @GetMapping
    @Operation(summary = "Echo GET")
    public ResponseEntity<Echo> get(HttpServletRequest request) {
        return ResponseEntity.ok(buildEcho(request));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Echo GET con ID")
    public ResponseEntity<Echo> getById(@PathVariable String id, HttpServletRequest request) {
        Echo echo = buildEcho(request);
        echo.setPayload(id);
        return ResponseEntity.ok(echo);
    }

    @PostMapping
    @Operation(summary = "Echo POST")
    public ResponseEntity<Echo> post(@RequestBody Echo echoReq, HttpServletRequest request) {
        return ResponseEntity.ok(buildEcho(echoReq, request));
    }

    @PutMapping
    @Operation(summary = "Echo PUT")
    public ResponseEntity<Echo> put(@RequestBody Echo