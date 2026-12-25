package ma.lab2jee.tp10;

import java.io.IOException;
import java.util.List;
import okhttp3.MediaType;
import okhttp3.RequestBody;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;

final class CompteRepository {

    interface Resultat<T> {
        void succes(T valeur);
        void erreur(String message);
    }

    private interface Decodeur<T> {
        T lire(ResponseBody corps) throws Exception;
    }

    private final CompteService api = new Retrofit.Builder()
            .baseUrl(BuildConfig.COMPTE_API_URL)
            .build()
            .create(CompteService.class);

    Call<ResponseBody> lister(Format format, Resultat<List<Compte>> resultat) {
        Call<ResponseBody> appel = api.lister(format.mediaType);
        executer(appel, corps -> {
            if (corps == null) throw new IOException("Réponse vide");
            return format == Format.XML ? CompteCodec.lireXml(corps.charStream()) : CompteCodec.lireJson(corps.string());
        }, resultat);
        return appel;
    }

    Call<ResponseBody> enregistrer(Compte compte, Format format, Resultat<Void> resultat) {
        String document;
        try {
            document = format == Format.XML ? CompteCodec.ecrireXml(compte) : CompteCodec.ecrireJson(compte);
        } catch (Exception erreur) {
            resultat.erreur("Impossible de préparer le compte pour l’envoi.");
            return null;
        }

        RequestBody corps = RequestBody.create(MediaType.parse(format.mediaType + "; charset=UTF-8"), document);
        Call<ResponseBody> appel = compte.id() == null
                ? api.ajouter(format.mediaType, corps)
                : api.modifier(compte.id(), format.mediaType, corps);
        executer(appel, reponse -> null, resultat);
        return appel;
    }

    Call<ResponseBody> supprimer(long id, Resultat<Void> resultat) {
        Call<ResponseBody> appel = api.supprimer(id);
        executer(appel, reponse -> null, resultat);
        return appel;
    }

    private <T> void executer(Call<ResponseBody> appel, Decodeur<T> decodeur, Resultat<T> resultat) {
        appel.enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                try (ResponseBody corps = response.body(); ResponseBody erreur = response.errorBody()) {
                    if (call.isCanceled()) return;
                    if (!response.isSuccessful()) {
                        resultat.erreur("Le serveur a répondu HTTP " + response.code() + ".");
                        return;
                    }
                    resultat.succes(decodeur.lire(corps));
                } catch (Exception exception) {
                    resultat.erreur("La réponse ne correspond pas au format attendu.");
                }
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable erreur) {
                if (!call.isCanceled()) resultat.erreur("API inaccessible. Vérifie que le TP 8 est démarré.");
            }
        });
    }
}
