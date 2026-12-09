package fr.securelab;

import java.io.StringReader;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;

import org.xml.sax.InputSource;
import org.xml.sax.SAXException;
import org.xml.sax.helpers.DefaultHandler;

// Un document XML peut demander au parseur de lire une ressource externe.
// Interdire les DTD et les accès externes empêche cette lecture non sollicitée.
public final class Xxe {
    public static Resultat executer(boolean corrige, boolean anormal) throws Exception {
        Path fichier = Files.createTempFile("xml-local-", ".txt");
        try {
            Files.writeString(fichier, "CONFIDENTIEL_FICTIF_42");
            // Seul ce fichier temporaire est désigné ; aucun XML libre n'est accepté.
            String xml = anormal ? "<!DOCTYPE message [<!ENTITY externe SYSTEM '" + fichier.toUri() + "'>]>" + "<message>&externe;</message>" : "<message>Bonjour</message>";
            try {
                String texte = corrige ? corrige(xml) : vulnerable(xml);
                return new Resultat(200, xml, texte, anormal ? "Le parseur a lu le fichier temporaire au lieu de traiter uniquement le document." : "Le document ordinaire est lu correctement.");
            } catch (SAXException e) {
                if (!corrige || !anormal) throw e;
                return new Resultat(400, xml, "Document XML refusé", "La DTD est interdite : aucune expansion externe.");
            }
        } finally {
            Files.deleteIfExists(fichier);
        }
    }

    public static String vulnerable(String xml) throws Exception {
        var factory = DocumentBuilderFactory.newInstance();
        // La DTD (déclaration de type de document) peut définir une entité externe.
        factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", false);
        factory.setFeature("http://xml.org/sax/features/external-general-entities", true);
        factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "file");
        var builder = factory.newDocumentBuilder();
        return builder.parse(new InputSource(new StringReader(xml))).getDocumentElement().getTextContent();
    }

    public static String corrige(String xml) throws Exception {
        var factory = DocumentBuilderFactory.newInstance();
        // Refuser toute DTD et interdire les accès externes, même en cas de configuration modifiée.
        factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        factory.setFeature("http://xml.org/sax/features/external-general-entities", false);
        factory.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
        factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "");
        factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
        factory.setXIncludeAware(false);
        var builder = factory.newDocumentBuilder();
        builder.setErrorHandler(new DefaultHandler());
        return builder.parse(new InputSource(new StringReader(xml))).getDocumentElement().getTextContent();
    }
}
