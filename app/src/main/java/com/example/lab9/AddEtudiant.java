package com.example.lab9;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import java.util.HashMap;
import java.util.Map;

public class AddEtudiant extends AppCompatActivity implements View.OnClickListener {
    private EditText nom, prenom;
    private Spinner ville;
    private RadioButton radioHomme, radioFemme;
    private Button btnAdd, btnList;
    private RequestQueue requestQueue;
    private static final String insertUrl = "http://10.0.2.2/projet/ws/createEtudiant.php";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_etudiant);

        nom = findViewById(R.id.nom);
        prenom = findViewById(R.id.prenom);
        ville = findViewById(R.id.ville);
        radioHomme = findViewById(R.id.radioHomme);
        radioFemme = findViewById(R.id.radioFemme);
        btnAdd = findViewById(R.id.btnAdd);
        btnList = findViewById(R.id.btnList);

        String[] villes = {"Rabat", "Casablanca", "Marrakech", "Fès", "Tanger", "Agadir", "Oujda"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, villes);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        ville.setAdapter(adapter);

        requestQueue = Volley.newRequestQueue(this);
        btnAdd.setOnClickListener(this);
        btnList.setOnClickListener(v -> {
            Intent intent = new Intent(AddEtudiant.this, ListEtudiant.class);
            startActivity(intent);
        });
    }

    @Override
    public void onClick(View v) {
        if (v == btnAdd) {
            envoyerEtudiant();
        }
    }

    private void envoyerEtudiant() {
        String nomValue = nom.getText().toString().trim();
        String prenomValue = prenom.getText().toString().trim();

        if (nomValue.isEmpty() || prenomValue.isEmpty()) {
            Toast.makeText(this, "Veuillez remplir nom et prénom", Toast.LENGTH_SHORT).show();
            return;
        }

        String sexe = radioHomme.isChecked() ? "homme" : "femme";
        String villeValue = ville.getSelectedItem().toString();

        StringRequest request = new StringRequest(Request.Method.POST, insertUrl,
                response -> {
                    Log.d("RESPONSE", response);
                    Toast.makeText(AddEtudiant.this, "Étudiant ajouté avec succès", Toast.LENGTH_SHORT).show();
                    finish();
                },
                error -> {
                    Log.e("VOLLEY", "Erreur: " + error.getMessage());
                    Toast.makeText(AddEtudiant.this, "Erreur: " + error.getMessage(), Toast.LENGTH_LONG).show();
                }) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("nom", nomValue);
                params.put("prenom", prenomValue);
                params.put("ville", villeValue);
                params.put("sexe", sexe);
                return params;
            }
        };

        requestQueue.add(request);
    }
}