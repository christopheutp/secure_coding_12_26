package fr.logistique.expedition;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;

import java.util.*;

import static fr.logistique.expedition.Modeles.*;

@RestController
@RequestMapping("/api")
public class ExpeditionController {
    private final ExpeditionService service;
    private final Registre registre;
    private final Partenaires partenaires;

    public ExpeditionController(ExpeditionService service, Registre registre, Partenaires partenaires) {
        this.service = service;
        this.registre = registre;
        this.partenaires = partenaires;
    }

    @PostMapping("/expeditions")
    @ResponseStatus(HttpStatus.CREATED)
    public Bilan confirmer(@RequestBody Demande demande) {
        return service.confirmer(demande);
    }

    @GetMapping("/expeditions")
    public List<Expedition> liste() {
        return registre.liste();
    }

    @GetMapping("/partenaires")
    public Map<String, Object> partenaires() {
        return Map.of("nord", partenaires.destination("nord").toString(), "sud", partenaires.destination("sud").toString(), "interne", partenaires.base() + "/interne", "compteurs", partenaires.compteurs());
    }
}
