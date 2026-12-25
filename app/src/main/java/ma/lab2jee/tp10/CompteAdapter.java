package ma.lab2jee.tp10;

import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;
import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Currency;
import java.util.List;
import java.util.Locale;

final class CompteAdapter extends RecyclerView.Adapter<CompteAdapter.Ligne> {

    interface Actions {
        void modifier(Compte compte);
        void supprimer(Compte compte);
    }

    private final Actions actions;
    private List<Compte> comptes = Collections.emptyList();

    CompteAdapter(Actions actions) {
        this.actions = actions;
        setHasStableIds(true);
    }

    void actualiser(List<Compte> comptes) {
        this.comptes = new ArrayList<>(comptes);
        notifyDataSetChanged();
    }

    @Override
    public long getItemId(int position) {
        return comptes.get(position).id();
    }

    @Override
    public int getItemCount() {
        return comptes.size();
    }

    @Override
    public Ligne onCreateViewHolder(ViewGroup parent, int viewType) {
        return new Ligne(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_compte, parent, false));
    }

    @Override
    public void onBindViewHolder(Ligne ligne, int position) {
        Compte compte = comptes.get(position);
        ligne.titulaire.setText(compte.titulaire());
        String type = "COURANT".equals(compte.type()) ? "Courant" : "Épargne";
        ligne.details.setText(type + " · " + compte.agence() + " · n° " + compte.id());
        NumberFormat format = NumberFormat.getNumberInstance(Locale.FRANCE);
        format.setMinimumFractionDigits(Currency.getInstance(compte.devise()).getDefaultFractionDigits());
        format.setMaximumFractionDigits(2);
        ligne.solde.setText(format.format(compte.solde()) + " " + compte.devise());
        ligne.date.setText("Créé le " + compte.dateCreation().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
        ligne.statut.setText(compte.actif() ? "Actif" : "Inactif");
        ligne.statut.setTextColor(ligne.itemView.getContext().getColor(compte.actif() ? R.color.teal : R.color.inactive));
        ligne.statut.setBackgroundTintList(compte.actif() ? null : ColorStateList.valueOf(0xFFF8EEDC));
        ligne.modifier.setContentDescription("Modifier " + compte.titulaire());
        ligne.modifier.setOnClickListener(view -> actions.modifier(compte));
        ligne.supprimer.setContentDescription("Supprimer " + compte.titulaire());
        ligne.supprimer.setOnClickListener(view -> actions.supprimer(compte));
    }

    static final class Ligne extends RecyclerView.ViewHolder {
        final TextView titulaire, details, solde, statut, date;
        final Button modifier, supprimer;

        Ligne(View view) {
            super(view);
            titulaire = view.findViewById(R.id.titulaire);
            details = view.findViewById(R.id.details);
            solde = view.findViewById(R.id.solde);
            statut = view.findViewById(R.id.statut);
            date = view.findViewById(R.id.date);
            modifier = view.findViewById(R.id.modifier);
            supprimer = view.findViewById(R.id.supprimer);
        }
    }
}
