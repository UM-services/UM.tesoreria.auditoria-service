package um.tesoreria.aud.rest.controller;

import um.tesoreria.aud.rest.configuration.security.RequierePermiso;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import um.tesoreria.aud.rest.dto.AuditBatchRequest;
import um.tesoreria.aud.rest.dto.AuditBatchResponse;
import um.tesoreria.aud.rest.dto.AuditEventRequest;
import um.tesoreria.aud.rest.dto.AuditEventResponse;
import um.tesoreria.aud.rest.dto.AuditEventSearchRequest;
import um.tesoreria.aud.rest.dto.PageResponse;
import um.tesoreria.aud.rest.service.AuditEventService;

import java.util.List;

@RestController
@RequestMapping("/api/tesoreria/auditoria/evento")
@RequiredArgsConstructor
public class AuditEventController {

    private final AuditEventService service;

    @PostMapping({"/", ""})
    public ResponseEntity<AuditEventResponse> ingest(@Valid @RequestBody AuditEventRequest request) {
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(service.ingestOne(request));
    }

    @PostMapping("/lote")
    public ResponseEntity<AuditBatchResponse> ingestBatch(@Valid @RequestBody AuditBatchRequest request) {
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(service.ingest(request));
    }

    @RequierePermiso("auditoria.consultar")
    @GetMapping("/{eventId}")
    public ResponseEntity<AuditEventResponse> get(@PathVariable String eventId) {
        return ResponseEntity.ok(service.get(eventId));
    }

    @RequierePermiso("auditoria.consultar")
    @GetMapping("/correlacion/{correlationId}")
    public ResponseEntity<List<AuditEventResponse>> byCorrelation(@PathVariable String correlationId) {
        return ResponseEntity.ok(service.byCorrelation(correlationId));
    }

    @RequierePermiso("auditoria.consultar")
    @GetMapping("/entidad/{entity}/{entityId}")
    public ResponseEntity<List<AuditEventResponse>> byEntity(@PathVariable String entity,
                                                             @PathVariable String entityId) {
        return ResponseEntity.ok(service.byEntity(entity, entityId));
    }

    @RequierePermiso("auditoria.consultar")
    @GetMapping("/actor/{actorId}")
    public ResponseEntity<List<AuditEventResponse>> byActor(@PathVariable Long actorId) {
        return ResponseEntity.ok(service.byActor(actorId));
    }

    @RequierePermiso("auditoria.consultar")
    @GetMapping("/periodo/{anho}/{mes}")
    public ResponseEntity<PageResponse<AuditEventResponse>> byPeriod(@PathVariable int anho,
                                                                     @PathVariable int mes) {
        return ResponseEntity.ok(service.byPeriod(anho, mes));
    }

    @RequierePermiso("auditoria.consultar")
    @GetMapping("/servicio/{service}/periodo/{anho}/{mes}")
    public ResponseEntity<PageResponse<AuditEventResponse>> byServicePeriod(@PathVariable("service") String serviceName,
                                                                            @PathVariable int anho,
                                                                            @PathVariable int mes) {
        return ResponseEntity.ok(service.byServicePeriod(serviceName, anho, mes));
    }

    @RequierePermiso("auditoria.consultar")
    @PostMapping("/search")
    public ResponseEntity<PageResponse<AuditEventResponse>> search(
            @Valid @RequestBody AuditEventSearchRequest request) {
        return ResponseEntity.ok(service.search(request));
    }
}
