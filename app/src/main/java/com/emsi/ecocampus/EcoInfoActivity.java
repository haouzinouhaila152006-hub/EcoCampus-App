/*
 * Projet : EcoCampus - Gestion écologique du campus
 * Fichier : EcoInfoActivity.java
 * Description : Indicateurs environnementaux du campus via l'API REST Open-Meteo (sans clé).
 *               Appel réseau dans un thread secondaire (ExecutorService), ProgressBar,
 *               traitement du JSON et gestion des erreurs de connexion.
 * Responsable(s) :
 *  - Nom Prénom
 */
package com.emsi.ecocampus;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkCapabilities;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class EcoInfoActivity extends BaseActivity {

    // Coordonnées du campus (à adapter)
    private static final double LAT = 33.5899;
    private static final double LON = -7.6039;

    private static final String URL_METEO = String.format(Locale.US,
            "https://api.open-meteo.com/v1/forecast?latitude=%f&longitude=%f"
                    + "&current=temperature_2m,relative_humidity_2m,wind_speed_10m", LAT, LON);
    private static final String URL_AIR = String.format(Locale.US,
            "https://air-quality-api.open-meteo.com/v1/air-quality?latitude=%f&longitude=%f"
                    + "&current=european_aqi,pm10,pm2_5", LAT, LON);

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    private ProgressBar progressBar;
    private LinearLayout blocResultats;
    private TextView tvErreur, tvTemperature, tvHumidite, tvVent, tvAqi, tvParticules, tvConseil;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_eco_info);
        configurerToolbar(getString(R.string.titre_eco_info), true);

        progressBar = findViewById(R.id.progressBar);
        blocResultats = findViewById(R.id.blocResultats);
        tvErreur = findViewById(R.id.tvErreur);
        tvTemperature = findViewById(R.id.tvTemperature);
        tvHumidite = findViewById(R.id.tvHumidite);
        tvVent = findViewById(R.id.tvVent);
        tvAqi = findViewById(R.id.tvAqi);
        tvParticules = findViewById(R.id.tvParticules);
        tvConseil = findViewById(R.id.tvConseil);
        Button btnActualiser = findViewById(R.id.btnActualiser);

        btnActualiser.setOnClickListener(v -> charger());
        charger();
    }

    private void charger() {
        if (!estConnecte()) {
            afficherErreur(getString(R.string.erreur_pas_de_connexion));
            return;
        }
        progressBar.setVisibility(View.VISIBLE);
        blocResultats.setVisibility(View.GONE);
        tvErreur.setVisibility(View.GONE);

        // Thread secondaire : l'interface n'est pas bloquée
        executor.execute(() -> {
            try {
                JSONObject meteo = new JSONObject(telecharger(URL_METEO)).getJSONObject("current");
                JSONObject air = new JSONObject(telecharger(URL_AIR)).getJSONObject("current");

                double temperature = meteo.getDouble("temperature_2m");
                int humidite = meteo.getInt("relative_humidity_2m");
                double vent = meteo.getDouble("wind_speed_10m");
                int aqi = air.optInt("european_aqi", -1);
                double pm10 = air.optDouble("pm10", 0);
                double pm25 = air.optDouble("pm2_5", 0);

                // Retour sur le thread principal pour mettre à jour l'interface
                mainHandler.post(() -> afficherResultats(temperature, humidite, vent, aqi, pm10, pm25));
            } catch (Exception e) {
                mainHandler.post(() -> afficherErreur(getString(R.string.erreur_chargement, e.getMessage())));
            }
        });
    }

    private String telecharger(String adresse) throws Exception {
        HttpURLConnection connexion = (HttpURLConnection) new URL(adresse).openConnection();
        connexion.setConnectTimeout(8000);
        connexion.setReadTimeout(8000);
        try {
            int code = connexion.getResponseCode();
            if (code != HttpURLConnection.HTTP_OK) throw new Exception("HTTP " + code);
            StringBuilder sb = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(connexion.getInputStream()))) {
                String ligne;
                while ((ligne = reader.readLine()) != null) sb.append(ligne);
            }
            return sb.toString();
        } finally {
            connexion.disconnect();
        }
    }

    private void afficherResultats(double temperature, int humidite, double vent, int aqi, double pm10, double pm25) {
        if (isFinishing()) return;
        progressBar.setVisibility(View.GONE);
        blocResultats.setVisibility(View.VISIBLE);
        tvTemperature.setText(String.format(Locale.FRANCE, "%.1f °C", temperature));
        tvHumidite.setText(String.format(Locale.FRANCE, "%d %%", humidite));
        tvVent.setText(String.format(Locale.FRANCE, "%.1f km/h", vent));
        tvAqi.setText(aqi >= 0 ? String.valueOf(aqi) : "—");
        tvParticules.setText(String.format(Locale.FRANCE, "PM10 : %.1f µg/m³   PM2.5 : %.1f µg/m³", pm10, pm25));

        int conseil;
        if (aqi < 0) conseil = R.string.conseil_inconnu;
        else if (aqi <= 40) conseil = R.string.conseil_bon;
        else if (aqi <= 80) conseil = R.string.conseil_moyen;
        else conseil = R.string.conseil_mauvais;
        tvConseil.setText(conseil);
    }

    private void afficherErreur(String message) {
        if (isFinishing()) return;
        progressBar.setVisibility(View.GONE);
        blocResultats.setVisibility(View.GONE);
        tvErreur.setVisibility(View.VISIBLE);
        tvErreur.setText(message);
    }

    private boolean estConnecte() {
        ConnectivityManager cm = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        if (cm == null) return false;
        NetworkCapabilities caps = cm.getNetworkCapabilities(cm.getActiveNetwork());
        return caps != null && caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdownNow();
    }
}
