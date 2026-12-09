package fr.securelab;

import java.util.Map;

import org.springframework.boot.actuate.endpoint.annotation.Endpoint;
import org.springframework.boot.actuate.endpoint.annotation.ReadOperation;
import org.springframework.stereotype.Component;

/**
 * Les informations de supervision doivent être limitées aux personnes habilitées.
 */
@Component
@Endpoint(id = "secureinfo")
public class SecureInfo {
    @ReadOperation
    public Map<String, Object> info() {
        // Informations équivalentes à celles de l'endpoint info public.
        return Map.of("application", Map.of("description", "Information fictive de configuration", "internal-zone", "zone-privee-fictive"));
    }
}
