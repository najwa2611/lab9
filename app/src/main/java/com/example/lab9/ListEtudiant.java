package com.example.lab9;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.example.lab9.beans.Etudiant;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ListEtudiant extends AppCompatActivity {
    private RecyclerView recyclerView;
    private EtudiantAdapter adapter;
    private List<Etudiant> etudiantList;
    private RequestQueue requestQueue;
    private Button btnAdd;
    private static final String loadUrl = "http://10.0.2.2/projet/ws/loadEtudiant.php";
    private static final String deleteUrl = "http://10.0.2.2/projet/ws/deleteEtudiant.php";
    private static final String updateUrl = "http://10.0.2.2/projet/ws/updateEtudiant.php";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_list_etudiant);

        recyclerView = findViewById(R.id.recyclerView);
        btnAdd = findViewById(R.id.btnAdd);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        etudiantList = new ArrayList<>();
        adapter = new EtudiantAdapter(etudiantList, this::showDetailDialog, this::confirmDelete);
        recyclerView.setAdapter(adapter);
        requestQueue = Volley.newRequestQueue(this);

        btnAdd.setOnClickListener(v -> {
            Intent intent = new Intent(ListEtudiant.this, AddEtudiant.class);
            startActivity(intent);
        });

        loadEtudiants();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadEtudiants();
    }

    private void loadEtudiants() {
        StringRequest request = new StringRequest(Request.Method.GET, loadUrl,
                response -> {
                    Type type = new TypeToken<List<Etudiant>>(){}.getType();
                    etudiantList.clear();
                    etudiantList.addAll(new Gson().fromJson(response, type));
                    adapter.notifyDataSetChanged();
                },
                error -> Toast.makeText(this, "Erreur chargement", Toast.LENGTH_SHORT).show());
        requestQueue.add(request);
    }

    private void showDetailDialog(Etudiant e) {
        EtudiantDetailDialog dialog = EtudiantDetailDialog.newInstance(e);
        dialog.setOnUpdateListener(this::updateEtudiant);
        dialog.show(getSupportFragmentManager(), "DetailDialog");
    }

    private void updateEtudiant(Etudiant e) {
        StringRequest request = new StringRequest(Request.Method.POST, updateUrl,
                response -> { loadEtudiants(); Toast.makeText(this, "Modifié avec succès", Toast.LENGTH_SHORT).show(); },
                error -> Toast.makeText(this, "Erreur modification", Toast.LENGTH_SHORT).show()) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("id", String.valueOf(e.getId()));
                params.put("nom", e.getNom());
                params.put("prenom", e.getPrenom());
                params.put("ville", e.getVille());
                params.put("sexe", e.getSexe());
                return params;
            }
        };
        requestQueue.add(request);
    }

    private void confirmDelete(Etudiant e) {
        new AlertDialog.Builder(this)
                .setTitle("Confirmation")
                .setMessage("Supprimer " + e.getNom() + " " + e.getPrenom() + " ?")
                .setPositiveButton("Oui", (dialog, which) -> deleteEtudiant(e))
                .setNegativeButton("Non", null)
                .show();
    }

    private void deleteEtudiant(Etudiant e) {
        StringRequest request = new StringRequest(Request.Method.POST, deleteUrl,
                response -> loadEtudiants(),
                error -> Toast.makeText(this, "Erreur suppression", Toast.LENGTH_SHORT).show()) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("id", String.valueOf(e.getId()));
                return params;
            }
        };
        requestQueue.add(request);
    }
}