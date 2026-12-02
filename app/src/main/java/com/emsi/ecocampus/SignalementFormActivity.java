/*
 * Projet : EcoCampus - Gestion écologique du campus
 * Fichier : SignalementFormActivity.java
 * Description : Formulaire de création / modification d'un signalement
 *               (Spinner, RadioGroup, CheckBox, DatePickerDialog, photo via Intent implicite).
 * Responsable(s) :
 *  - Nom Prénom
 */
package com.emsi.ecocampus;

import android.app.DatePickerDialog;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.provider.MediaStore;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;

import com.emsi.ecocampus.data.DataRepository;
import com.emsi.ecocampus.model.Signalement;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Arrays;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class SignalementFormActivity extends BaseActivity {

    private static final String ETAT_DATE = "etat_date";
    private static final String ETAT_PHOTO = "etat_photo";

    private EditText etTitre, etDescription;
    private Spinner spCategorie, spBatiment;
    private RadioGroup rgPriorite;
    private CheckBox cbNotifier;
    private TextView tvDate, tvPhotoAide;
    private ImageView ivPhoto;

    private String dateChoisie;   // jj/mm/aaaa
    private String photoPath;
    private Signalement signalementEdite; // null en mode création

    private ActivityResultLauncher<Intent> lanceurPhoto;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signalement_form);

        etTitre = findViewById(R.id.etTitre);
        etDescription = findViewById(R.id.etDescription);
        spCategorie = findViewById(R.id.spCategorie);
        spBatiment = findViewById(R.id.spBatiment);
        rgPriorite = findViewById(R.id.rgPriorite);
        cbNotifier = findViewById(R.id.cbNotifier);
        tvDate = findViewById(R.id.tvDate);
        tvPhotoAide = findViewById(R.id.tvPhotoAide);
        ivPhoto = findViewById(R.id.ivPhoto);
        Button btnDate = findViewById(R.id.btnChoisirDate);
        Button btnEnregistrer = findViewById(R.id.btnEnregistrer);

        // Spinners
        ArrayAdapter<CharSequence> catAdapter = ArrayAdapter.createFromResource(this,
                R.array.categories, android.R.layout.simple_spinner_item);
        catAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spCategorie.setAdapter(catAdapter);

        ArrayAdapter<String> batAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, DataRepository.BATIMENTS);
        batAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spBatiment.setAdapter(batAdapter);

        // Photo : Intent implicite vers l'application appareil photo (miniature)
        lanceurPhoto = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), resultat -> {
            if (resultat.getResultCode() == RESULT_OK && resultat.getData() != null
                    && resultat.getData().getExtras() != null) {
                Bitmap miniature = (Bitmap) resultat.getData().getExtras().get("data");
                if (miniature != null) {
                    photoPath = enregistrerPhoto(miniature);
                    afficherPhoto();
                }
            }
        });
        findViewById(R.id.cadrePhoto).setOnClickListener(v -> prendrePhoto());

        btnDate.setOnClickListener(v -> choisirDate());
        btnEnregistrer.setOnClickListener(v -> enregistrer());

        // Mode modification ?
        long id = getIntent().getLongExtra(Session.EXTRA_SIGNALEMENT_ID, -1);
        if (id != -1) {
            signalementEdite = DataRepository.getInstance().getSignalement(id);
        }
        if (signalementEdite != null) {
            configurerToolbar(getString(R.string.titre_modifier_signalement), true);
            btnEnregistrer.setText(R.string.enregistrer_modifications);
            if (savedInstanceState == null) remplirFormulaire(signalementEdite);
        } else {
            configurerToolbar(getString(R.string.titre_nouveau_signalement), true);
            if (savedInstanceState == null) {
                Calendar c = Calendar.getInstance();
                setDate(c.get(Calendar.DAY_OF_MONTH), c.get(Calendar.MONTH), c.get(Calendar.YEAR));
            }
        }

        // Restauration après rotation de l'écran
        if (savedInstanceState != null) {
            dateChoisie = savedInstanceState.getString(ETAT_DATE);
            photoPath = savedInstanceState.getString(ETAT_PHOTO);
            tvDate.setText(dateChoisie);
            afficherPhoto();
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(ETAT_DATE, dateChoisie);
        outState.putString(ETAT_PHOTO, photoPath);
    }

    private void remplirFormulaire(Signalement s) {
        etTitre.setText(s.getTitre());
        etDescription.setText(s.getDescription());
        selectionner(spCategorie, Arrays.asList(getResources().getStringArray(R.array.categories)), s.getCategorie());
        selectionner(spBatiment, Arrays.asList(DataRepository.BATIMENTS), s.getBatiment());
        if ("Haute".equals(s.getPriorite())) rgPriorite.check(R.id.rbHaute);
        else if ("Moyenne".equals(s.getPriorite())) rgPriorite.check(R.id.rbMoyenne);
        else rgPriorite.check(R.id.rbBasse);
        cbNotifier.setChecked(s.isSuiviNotifie());
        dateChoisie = s.getDate();
        tvDate.setText(dateChoisie);
        photoPath = s.getPhotoPath();
        afficherPhoto();
    }

    private void selectionner(Spinner spinner, List<String> valeurs, String valeur) {
        int index = valeurs.indexOf(valeur);
        if (index >= 0) spinner.setSelection(index);
    }

    private void choisirDate() {
        Calendar c = Calendar.getInstance();
        DatePickerDialog dialog = new DatePickerDialog(this,
                (view, annee, mois, jour) -> setDate(jour, mois, annee),
                c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH));
        dialog.getDatePicker().setMaxDate(System.currentTimeMillis()); // pas de date future
        dialog.show();
    }

    private void setDate(int jour, int mois, int annee) {
        dateChoisie = String.format(Locale.FRANCE, "%02d/%02d/%04d", jour, mois + 1, annee);
        tvDate.setText(dateChoisie);
    }

    private void prendrePhoto() {
        Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        try {
            lanceurPhoto.launch(intent);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, R.string.erreur_pas_de_camera, Toast.LENGTH_SHORT).show();
        }
    }

    private String enregistrerPhoto(Bitmap bitmap) {
        File fichier = new File(getFilesDir(), "photo_" + System.currentTimeMillis() + ".jpg");
        try (FileOutputStream out = new FileOutputStream(fichier)) {
            bitmap.compress(Bitmap.CompressFormat.JPEG, 90, out);
            return fichier.getAbsolutePath();
        } catch (IOException e) {
            Toast.makeText(this, R.string.erreur_photo, Toast.LENGTH_SHORT).show();
            return null;
        }
    }

    private void afficherPhoto() {
        if (photoPath != null && new File(photoPath).exists()) {
            ivPhoto.setImageBitmap(BitmapFactory.decodeFile(photoPath));
            ivPhoto.setScaleType(ImageView.ScaleType.CENTER_CROP);
            tvPhotoAide.setText(R.string.photo_changer);
        }
    }

    private void enregistrer() {
        String titre = etTitre.getText().toString().trim();
        String description = etDescription.getText().toString().trim();

        // ---- Validation des saisies
        if (titre.length() < 3) {
            etTitre.setError(getString(R.string.erreur_titre));
            etTitre.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(description)) {
            etDescription.setError(getString(R.string.erreur_champ_obligatoire));
            etDescription.requestFocus();
            return;
        }
        int idPriorite = rgPriorite.getCheckedRadioButtonId();
        if (idPriorite == -1) {
            Toast.makeText(this, R.string.erreur_priorite, Toast.LENGTH_SHORT).show();
            return;
        }
        if (dateChoisie == null) {
            Toast.makeText(this, R.string.erreur_date, Toast.LENGTH_SHORT).show();
            return;
        }

        Signalement s = (signalementEdite != null) ? signalementEdite : new Signalement();
        s.setTitre(titre);
        s.setDescription(description);
        s.setCategorie(spCategorie.getSelectedItem().toString());
        s.setBatiment(spBatiment.getSelectedItem().toString());
        s.setPriorite(((RadioButton) findViewById(idPriorite)).getText().toString());
        s.setSuiviNotifie(cbNotifier.isChecked());
        s.setDate(dateChoisie);
        s.setPhotoPath(photoPath);
        // Étape API : remplacer par la position GPS réelle de l'appareil
        double[] coord = DataRepository.getCoordonnees(s.getBatiment());
        s.setLatitude(coord[0]);
        s.setLongitude(coord[1]);

        DataRepository repo = DataRepository.getInstance();
        if (signalementEdite != null) {
            repo.modifierSignalement(s);
            Toast.makeText(this, R.string.signalement_modifie, Toast.LENGTH_SHORT).show();
        } else {
            String auteur = getIntent().getStringExtra(Session.EXTRA_NOM);
            s.setAuteur(auteur != null ? auteur : Session.nom);
            repo.ajouterSignalement(s);
            Toast.makeText(this, R.string.signalement_ajoute, Toast.LENGTH_SHORT).show();
        }
        setResult(RESULT_OK);
        finish();
    }
}
