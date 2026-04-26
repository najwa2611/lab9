package com.example.lab9;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;
import com.example.lab9.beans.Etudiant;
import java.util.List;

public class EtudiantAdapter extends RecyclerView.Adapter<EtudiantAdapter.ViewHolder> {
    private List<Etudiant> etudiants;
    private OnItemClickListener detailListener;
    private OnItemClickListener deleteListener;

    public interface OnItemClickListener {
        void onItemClick(Etudiant e);
    }

    public EtudiantAdapter(List<Etudiant> etudiants, OnItemClickListener detailListener, OnItemClickListener deleteListener) {
        this.etudiants = etudiants;
        this.detailListener = detailListener;
        this.deleteListener = deleteListener;
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_etudiant, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        Etudiant e = etudiants.get(position);
        holder.txtNomPrenom.setText(e.getNom() + " " + e.getPrenom());
        holder.txtVille.setText(e.getVille());

        holder.cardView.setOnClickListener(v -> detailListener.onItemClick(e));
        holder.btnDelete.setOnClickListener(v -> deleteListener.onItemClick(e));
    }

    @Override
    public int getItemCount() { return etudiants.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        CardView cardView;
        TextView txtNomPrenom, txtVille;
        ImageView btnDelete;

        ViewHolder(View itemView) {
            super(itemView);
            cardView = itemView.findViewById(R.id.cardView);
            txtNomPrenom = itemView.findViewById(R.id.txtNomPrenom);
            txtVille = itemView.findViewById(R.id.txtVille);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}