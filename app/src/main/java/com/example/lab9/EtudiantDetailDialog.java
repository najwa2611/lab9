package com.example.lab9;

import android.app.AlertDialog;
import android.app.Dialog;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.fragment.app.DialogFragment;
import com.example.lab9.beans.Etudiant;
import java.util.ArrayList;
import java.util.List;

public class EtudiantDetailDialog extends DialogFragment {
    private Etudiant etudiant;
    private OnUpdateListener listener;
    private EditText edtNom, edtPrenom;
    private Spinner spinnerVille;
    private RadioButton radioHomme, radioFemme;

    public interface OnUpdateListener {
        void onUpdate(Etudiant etudiant);
    }

    public static EtudiantDetailDialog newInstance(Etudiant e) {
        EtudiantDetailDialog dialog = new EtudiantDetailDialog();
        Bundle args = new Bundle();
        args.putSerializable("etudiant", e);
        dialog.setArguments(args);
        return dialog;
    }

    public void setOnUpdateListener(OnUpdateListener listener) {
        this.listener = listener;
    }

    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        if (getArguments() != null) {
            etudiant = (Etudiant) getArguments().getSerializable("etudiant");
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
        View view = getLayoutInflater().inflate(R.layout.dialog_etudiant_detail, null);

        edtNom = view.findViewById(R.id.edtNom);
        edtPrenom = view.findViewById(R.id.edtPrenom);
        spinnerVille = view.findViewById(R.id.spinnerVille);
        radioHomme = view.findViewById(R.id.radioHomme);
        radioFemme = view.findViewById(R.id.radioFemme);

        List<String> villesList = new ArrayList<>();
        villesList.add("Rabat");
        villesList.add("Casablanca");
        villesList.add("Marrakech");
        villesList.add("Fès");
        villesList.add("Tanger");

        ArrayAdapter<String> adapter = new ArrayAdapter<>(getContext(),
                android.R.layout.simple_spinner_item, villesList);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerVille.setAdapter(adapter);

        edtNom.setText(etudiant.getNom());
        edtPrenom.setText(etudiant.getPrenom());

        int position = villesList.indexOf(etudiant.getVille());
        if (position >= 0) {
            spinnerVille.setSelection(position);
        }

        if (etudiant.getSexe().equals("homme")) {
            radioHomme.setChecked(true);
        } else {
            radioFemme.setChecked(true);
        }

        builder.setView(view)
                .setTitle("Modifier l'étudiant")
                .setPositiveButton("Enregistrer", null)
                .setNegativeButton("Annuler", (dialog, which) -> dismiss());

        AlertDialog dialog = builder.create();
        dialog.setOnShowListener(dialogInterface -> {
            Button positiveButton = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
            positiveButton.setOnClickListener(v -> {
                if (edtNom.getText().toString().isEmpty() || edtPrenom.getText().toString().isEmpty()) {
                    Toast.makeText(getContext(), "Nom et prénom requis", Toast.LENGTH_SHORT).show();
                    return;
                }

                etudiant.setNom(edtNom.getText().toString());
                etudiant.setPrenom(edtPrenom.getText().toString());
                etudiant.setVille(spinnerVille.getSelectedItem().toString());
                etudiant.setSexe(radioHomme.isChecked() ? "homme" : "femme");

                if (listener != null) {
                    listener.onUpdate(etudiant);
                }
                dismiss();
            });
        });
        return dialog;
    }
}