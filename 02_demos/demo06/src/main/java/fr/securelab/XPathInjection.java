package fr.securelab;

import java.io.StringReader;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.xpath.XPathFactory;
import javax.xml.xpath.XPathConstants;

import org.w3c.dom.NodeList;
import org.w3c.dom.Document;
import org.xml.sax.InputSource;

// XPath sélectionne des nœuds XML. Concaténer une entrée à l'expression peut modifier le filtre.
// Une variable XPath transmet la valeur comme donnée, sans modifier la syntaxe de la requête.
public final class XPathInjection {
    private static final String XML = "<items><item><name>alpha</name></item><item><name>beta</name></item></items>";

    public static Resultat executer(boolean corrige, boolean anormal) throws Exception {
        String nom = anormal ? "absent' or '1'='1" : "alpha";
        // Le document est une constante locale ; seule la valeur de recherche varie.
        Document doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(new InputSource(new StringReader(XML)));
        NodeList nodes = corrige ? corrige(doc, nom) : vulnerable(doc, nom);
        var noms = new java.util.ArrayList<String>();
        for (int i = 0; i < nodes.getLength(); i++) noms.add(nodes.item(i).getTextContent());
        return new Resultat(200, "nom = " + nom + "\n" + XML, noms.toString(), anormal ? (nodes.getLength() == 0 ? "La valeur entière est recherchée : aucun résultat." : "Le filtre a été modifié : plusieurs éléments non demandés sont retournés.") : "Le seul élément demandé est retourné.");
    }

    public static NodeList vulnerable(Document doc, String nom) throws Exception {
        var xpath = XPathFactory.newInstance().newXPath();
        // Les caractères de la valeur peuvent devenir des opérateurs XPath.
        String expression = "/items/item[name='" + nom + "']/name";
        return (NodeList) xpath.evaluate(expression, doc, XPathConstants.NODESET);
    }

    public static NodeList corrige(Document doc, String nom) throws Exception {
        var xpath = XPathFactory.newInstance().newXPath();
        // $nom est une variable, résolue en chaîne de caractères indépendamment de la syntaxe.
        xpath.setXPathVariableResolver(variable -> variable.getLocalPart().equals("nom") ? nom : null);
        return (NodeList) xpath.evaluate("/items/item[name=$nom]/name", doc, XPathConstants.NODESET);
    }
}
