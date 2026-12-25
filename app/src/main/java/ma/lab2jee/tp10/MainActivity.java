package ma.lab2jee.tp10;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.graphics.Insets;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.WindowInsets;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Switch;
import android.widget.TextView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import okhttp3.ResponseBody;
import retrofit2.Call;

public class MainActivity extends Activity {

    private final CompteRepository repository = new CompteRepository();
    private Format format = Format.JSON;
    private Call<ResponseBody> lecture;
    private Call<ResponseBody> ecriture;
    private boolean modificationEnCours;
    private boolean connexionValide;

    private CompteAdapter adapter;
    private Button formatJson, formatXml, actualiser, ajouter;
    private TextView resume, message;
    private View chargement;

    @Override
    protected void onCreate(Bundle etat) {
        super.onCreate(etat);
        setContentView(R.layout.activity_main);
        View racine = findViewById(R.id.root);
        if (Build.VERSION.SDK_INT >= 35) {
            racine.setOnApplyWindowInsetsListener((view, insets) -> {
                Insets zone = insets.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
                view.setPadding(zone.left, zone.top, zone.right, zone.bottom);
                return WindowInsets.CONSUMED;
            });
        }
        if (etat != null) format = Format.valueOf(etat.getString("format", "JSON"));

        resume = findViewById(R.id.resume);
        message = findViewById(R.id.message);
        chargement = findViewById(R.id.chargement);
        formatJson = findViewById(R.id.format_json);
        formatXml = findViewById(R.id.format_xml);
        actualiser = findViewById(R.id.actualiser);
        ajouter = findViewById(R.id.ajouter);
        RecyclerView liste = findViewById(R.id.liste);

        adapter = new CompteAdapter(new CompteAdapter.Actions() {
            @Override public void modifier(Compte compte) { afficherEdition(compte); }
            @Override public void supprimer(Compte compte) { confirmerSuppression(compte); }
        });
        liste.setLayoutManager(new LinearLayoutManager(this));
        liste.setAdapter(adapter);

        formatJson.setOnClickListener(view -> changerFormat(Format.JSON));
        formatXml.setOnClickListener(view -> changerFormat(Format.XML));
        actualiser.setOnClickListener(view -> charger(null));
        ajouter.setOnClickListener(view -> afficherEdition(null));

        afficherFormat();
        charger(null);
    }

    @Override
    protected void onSaveInstanceState(Bundle etat) {
        etat.putString("format", format.name());
        super.onSaveInstanceState(etat);
    }

    @Override
    protected void onDestroy() {
        if (lecture != null) lecture.cancel();
        if (ecriture != null) ecriture.cancel();
        super.onDestroy();
    }

    private void changerFormat(Format nouveau) {
        if (format == nouveau) return;
        format = nouveau;
        adapter.actualiser(Collections.emptyList());
        connexionValide = false;
        afficherFormat();
        charger(null);
    }

    private void afficherFormat() {
        reglerBoutonFormat(formatJson, format == Format.JSON);
        reglerBoutonFormat(formatXml, format == Format.XML);
    }

    private void reglerBoutonFormat(Button bouton, boolean selectionne) {
        bouton.setSelected(selectionne);
        bouton.setBackgroundResource(selectionne ? R.drawable.primary : R.drawable.secondary);
        bouton.setTextColor(getColor(selectionne ? R.color.white : R.color.teal));
        bouton.setContentDescription(bouton.getText() + (selectionne ? ", format actif" : ""));
    }

    private void charger(String confirmation) {
        if (lecture != null) lecture.cancel();
        chargement.setVisibility(View.VISIBLE);
        resume.setText("Chargement · " + format.name());
        afficherMessage(null, false);
        actualiserBoutons();

        lecture = repository.lister(format, new CompteRepository.Resultat<>() {
            @Override public void succes(List<Compte> comptes) {
                lecture = null;
                connexionValide = true;
                adapter.actualiser(comptes);
                long actifs = comptes.stream().filter(Compte::actif).count();
                resume.setText(comptes.size() + (comptes.size() == 1 ? " compte" : " comptes")
                        + " · " + actifs + (actifs == 1 ? " actif" : " actifs") + " · " + format.name());
                afficherMessage(comptes.isEmpty() && confirmation == null ? "Aucun compte à afficher." : confirmation, false);
                finChargement();
            }

            @Override public void erreur(String detail) {
                lecture = null;
                connexionValide = false;
                adapter.actualiser(Collections.emptyList());
                resume.setText("API indisponible · " + format.name());
                afficherMessage(detail, true);
                finChargement();
            }
        });
    }

    private void finChargement() {
        chargement.setVisibility(View.GONE);
        actualiserBoutons();
    }

    private void actualiserBoutons() {
        formatJson.setEnabled(!modificationEnCours);
        formatXml.setEnabled(!modificationEnCours);
        actualiser.setEnabled(!modificationEnCours && chargement.getVisibility() != View.VISIBLE);
        ajouter.setEnabled(!modificationEnCours && connexionValide);
        ajouter.setAlpha(ajouter.isEnabled() ? 1f : .55f);
    }

    private void afficherMessage(String texte, boolean erreur) {
        message.setVisibility(texte == null ? View.GONE : View.VISIBLE);
        message.setText(texte);
        message.setTextColor(getColor(erreur ? R.color.danger : R.color.teal));
    }

    private void afficherEdition(Compte compte) {
        if (modificationEnCours || !connexionValide) return;

        View contenu = getLayoutInflater().inflate(R.layout.dialog_compte, null);
        EditText titulaire = contenu.findViewById(R.id.champ_titulaire);
        EditText agence = contenu.findViewById(R.id.champ_agence);
        EditText solde = contenu.findViewById(R.id.champ_solde);
        Spinner devise = contenu.findViewById(R.id.champ_devise);
        Spinner type = contenu.findViewById(R.id.champ_type);
        Button date = contenu.findViewById(R.id.champ_date);
        Switch actif = contenu.findViewById(R.id.champ_actif);

        date.setText((compte == null ? LocalDate.now() : compte.dateCreation()).toString());
        date.setOnClickListener(view -> choisirDate(date));
        actif.setChecked(compte == null || compte.actif());

        if (compte != null) {
            titulaire.setText(compte.titulaire());
            agence.setText(compte.agence());
            solde.setText(compte.solde().toPlainString());
            devise.setSelection(Arrays.asList("MAD", "EUR", "USD").indexOf(compte.devise()));
            type.setSelection("EPARGNE".equals(compte.type()) ? 1 : 0);
        }

        AlertDialog dialogue = new AlertDialog.Builder(this)
                .setTitle(compte == null ? "Nouveau compte" : "Modifier le compte")
                .setView(contenu)
                .setNegativeButton("Annuler", null)
                .setPositiveButton(compte == null ? "Créer" : "Enregistrer", null)
                .create();
        dialogue.show();
        dialogue.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(view -> {
            String nom = titulaire.getText().toString().trim();
            String nomAgence = agence.getText().toString().trim();
            if (nom.isEmpty()) { titulaire.setError("Le titulaire est obligatoire."); return; }
            if (nomAgence.isEmpty()) { agence.setError("L’agence est obligatoire."); return; }

            BigDecimal montant;
            try {
                montant = new BigDecimal(solde.getText().toString().replace(',', '.'));
                if (montant.signum() < 0 || montant.scale() > 2 ||
                        montant.compareTo(new BigDecimal("999999999999.99")) > 0) throw new NumberFormatException();
            } catch (NumberFormatException erreur) {
                solde.setError("Saisis un solde positif ou nul avec deux décimales au maximum.");
                return;
            }

            Compte saisie = new Compte(compte == null ? null : compte.id(), montant,
                    LocalDate.parse(date.getText()), type.getSelectedItemPosition() == 1 ? "EPARGNE" : "COURANT",
                    nom, nomAgence, devise.getSelectedItem().toString(), actif.isChecked());
            dialogue.dismiss();
            debutModification();
            ecriture = repository.enregistrer(saisie, format, resultatModification(compte == null
                    ? "Compte créé." : "Compte mis à jour."));
        });
    }

    private void choisirDate(Button champ) {
        LocalDate valeur = LocalDate.parse(champ.getText());
        DatePickerDialog calendrier = new DatePickerDialog(this, (picker, annee, mois, jour) ->
                champ.setText(LocalDate.of(annee, mois + 1, jour).toString()),
                valeur.getYear(), valeur.getMonthValue() - 1, valeur.getDayOfMonth());
        calendrier.getDatePicker().setMaxDate(System.currentTimeMillis());
        calendrier.show();
    }

    private void confirmerSuppression(Compte compte) {
        if (modificationEnCours || !connexionValide) return;
        new AlertDialog.Builder(this).setTitle("Supprimer le compte")
                .setMessage("Supprimer le compte de " + compte.titulaire() + " ?")
                .setNegativeButton("Annuler", null)
                .setPositiveButton("Supprimer", (dialogue, bouton) -> {
                    debutModification();
                    ecriture = repository.supprimer(compte.id(), resultatModification("Compte supprimé."));
                }).show();
    }

    private void debutModification() {
        if (lecture != null) lecture.cancel();
        modificationEnCours = true;
        chargement.setVisibility(View.VISIBLE);
        afficherMessage(null, false);
        actualiserBoutons();
    }

    private CompteRepository.Resultat<Void> resultatModification(String confirmation) {
        return new CompteRepository.Resultat<>() {
            @Override public void succes(Void ignore) {
                ecriture = null;
                modificationEnCours = false;
                charger(confirmation);
            }

            @Override public void erreur(String detail) {
                ecriture = null;
                modificationEnCours = false;
                afficherMessage(detail, true);
                finChargement();
            }
        };
    }
}
