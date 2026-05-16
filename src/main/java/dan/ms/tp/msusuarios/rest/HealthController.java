package dan.ms.tp.msusuarios.rest;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Endpoint de health check personalizado.
 * Para health checks de infraestructura, preferir /actuator/health.
 * Este endpoint provee información adicional de diagnóstico.
 *
 * Correcciones aplicadas:
 * - Bug: @Value usada como String literal — ahora inyecta correctamente el valor
 * - Bug: e.printStackTrace() reemplazado por logging estructurado con SLF4J
 */
@RestController
@RequestMapping("api/health")
@Tag(name = "Health", description = "Diagnóstico del servicio")
public class HealthController {

  