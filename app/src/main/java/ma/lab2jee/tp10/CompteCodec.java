package ma.lab2jee.tp10;

import android.util.Xml;
import java.io.IOException;
import java.io.Reader;
import java.io.StringWriter;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserException;
import org.xmlpull.v1.XmlSerializer;

final class CompteCodec {

    private CompteCodec() {
    }

    static List<Compte> lireJson(String document) throws JSONException {
        JSONArray tableau = new JSONArray(document);
        List<Compte> comptes = new ArrayList<>(tableau.length());
        for (int i = 0; i < tableau.length(); i++) {
            JSONObject objet = tableau.getJSONObject(i);
            comptes.add(new Compte(objet.getLong("id"), new BigDecimal(objet.getString("solde")),
                    LocalDate.parse(objet.getString("dateCreation")), objet.getString("type"),
                    objet.getString("titulaire"), objet.getString("agence"),
                    objet.getString("devise"), objet.getBoolean("actif")));
        }
        return comptes;
    }

    static String ecrireJson(Compte compte) throws JSONException {
        return new JSONObject()
                .put("solde", compte.solde())
                .put("dateCreation", compte.dateCreation().toString())
                .put("type", compte.type())
                .put("titulaire", compte.titulaire())
                .put("agence", compte.agence())
                .put("devise", compte.devise())
                .put("actif", compte.actif())
                .toString();
    }

    static List<Compte> lireXml(Reader document) throws IOException, XmlPullParserException {
        XmlPullParser xml = Xml.newPullParser();
        xml.setFeature(XmlPullParser.FEATURE_PROCESS_DOCDECL, false);
        xml.setInput(document);
        xml.nextTag();
        xml.require(XmlPullParser.START_TAG, null, "comptes");

        List<Compte> comptes = new ArrayList<>();
        while (xml.nextTag() == XmlPullParser.START_TAG) {
            xml.require(XmlPullParser.START_TAG, null, "compte");
            Map<String, String> valeurs = new HashMap<>();
            while (xml.nextTag() == XmlPullParser.START_TAG) {
                String nom = xml.getName();
                valeurs.put(nom, xml.nextText());
            }
            xml.require(XmlPullParser.END_TAG, null, "compte");
            comptes.add(new Compte(Long.parseLong(lire(valeurs, "id")),
                    new BigDecimal(lire(valeurs, "solde")), LocalDate.parse(lire(valeurs, "dateCreation")),
                    lire(valeurs, "type"), lire(valeurs, "titulaire"), lire(valeurs, "agence"),
                    lire(valeurs, "devise"), Boolean.parseBoolean(lire(valeurs, "actif"))));
        }
        xml.require(XmlPullParser.END_TAG, null, "comptes");
        return comptes;
    }

    private static String lire(Map<String, String> champs, String nom) {
        return Objects.requireNonNull(champs.get(nom), "Champ manquant : " + nom);
    }

    static String ecrireXml(Compte compte) throws IOException {
        StringWriter document = new StringWriter();
        XmlSerializer xml = Xml.newSerializer();
        xml.setOutput(document);
        xml.startDocument("UTF-8", true);
        xml.startTag(null, "compte");
        champ(xml, "solde", compte.solde().toPlainString());
        champ(xml, "dateCreation", compte.dateCreation().toString());
        champ(xml, "type", compte.type());
        champ(xml, "titulaire", compte.titulaire());
        champ(xml, "agence", compte.agence());
        champ(xml, "devise", compte.devise());
        champ(xml, "actif", Boolean.toString(compte.actif()));
        xml.endTag(null, "compte");
        xml.endDocument();
        return document.toString();
    }

    private static void champ(XmlSerializer xml, String nom, String texte) throws IOException {
        xml.startTag(null, nom);
        xml.text(texte);
        xml.endTag(null, nom);
    }
}
