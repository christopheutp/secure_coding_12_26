package fr.commercial.service;
import java.util.Locale;
import org.springframework.stereotype.Service;
@Service
public class Reports {
    private static final boolean WINDOWS = System.getProperty("os.name").toLowerCase(Locale.ROOT).startsWith("windows");
    // Les seules entrées exécutables sont des scénarios prédéfinis et inoffensifs.
    public String report(String selection) throws Exception {
        String name = switch(selection) {
            case "stock" -> "stock";
            case "ventes" -> "ventes";
            case "unexpected" -> WINDOWS ? "stock & echo ACTION_IMPREVUE" : "stock; echo ACTION_IMPREVUE";
            default -> throw new IllegalArgumentException("Rapport inconnu");
        };
        // Injection de commande
        //return execute("echo Rapport " + name);
        return switch (name) {
            case "stock" -> execute("echo Rapport stock");
            case "ventes" -> execute("echo Rapport ventes");
            default -> throw new IllegalArgumentException("Rapport inconnu");
        };
    }
    private String execute(String command) throws Exception {
        Process p = (WINDOWS ? new ProcessBuilder("cmd.exe","/d","/c",command) : new ProcessBuilder("/bin/sh","-c",command)).redirectErrorStream(true).start();
        try (var stream=p.getInputStream()) {
            String result=new String(stream.readAllBytes(),java.nio.charset.StandardCharsets.UTF_8).strip();
            if(p.waitFor()!=0) throw new IllegalStateException("Rapport indisponible");
            return result;
        }
    }
}
