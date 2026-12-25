package ma.lab2jee.tp10;

import okhttp3.RequestBody;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;

interface CompteService {
    @GET("banque/comptes")
    Call<ResponseBody> lister(@Header("Accept") String format);

    @POST("banque/comptes")
    Call<ResponseBody> ajouter(@Header("Accept") String format, @Body RequestBody corps);

    @PUT("banque/comptes/{id}")
    Call<ResponseBody> modifier(@Path("id") long id, @Header("Accept") String format, @Body RequestBody corps);

    @DELETE("banque/comptes/{id}")
    Call<ResponseBody> supprimer(@Path("id") long id);
}
