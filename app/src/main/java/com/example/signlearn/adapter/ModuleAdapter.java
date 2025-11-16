package com.example.signlearn.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.example.signlearn.R;
import com.example.signlearn.model.Module;

import java.util.List;

public class ModuleAdapter extends RecyclerView.Adapter<ModuleAdapter.ModuleViewHolder> {

    private List<Module> modules;
    private OnModuleClickListener listener;
    private List<String> completedModules; // Pour savoir quels modules sont débloqués

    public interface OnModuleClickListener {
        void onModuleClick(Module module);
    }

    public ModuleAdapter(List<Module> modules, OnModuleClickListener listener) {
        this.modules = modules;
        this.listener = listener;
    }

    // Méthode pour mettre à jour les modules complétés
    public void setCompletedModules(List<String> completedModules) {
        this.completedModules = completedModules;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ModuleViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_module, parent, false);
        return new ModuleViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ModuleViewHolder holder, int position) {
        Module module = modules.get(position);

        holder.moduleTitle.setText(module.getTitle());
        holder.moduleDescription.setText(module.getDescription());

        // Vérifier si le module est débloqué
        boolean isUnlocked = isModuleUnlocked(module);

        // Afficher/cacher le cadenas
        if (isUnlocked) {
            holder.lockIcon.setVisibility(View.GONE);
            holder.moduleCard.setAlpha(1.0f);
        } else {
            holder.lockIcon.setVisibility(View.VISIBLE);
            holder.moduleCard.setAlpha(0.6f); // Module grisé
        }

        // Clic sur le module
        holder.moduleCard.setOnClickListener(v -> {
            if (listener != null) {
                listener.onModuleClick(module);
            }
        });
    }

    @Override
    public int getItemCount() {
        return modules != null ? modules.size() : 0;
    }

    private boolean isModuleUnlocked(Module module) {
        int order = module.getOrder();

        // Le premier module est toujours débloqué
        if (order == 1) {
            return true;
        }

        // Si on n'a pas de liste de modules complétés, tout est débloqué
        if (completedModules == null) {
            return true;
        }

        // Si le module est déjà complété, il est débloqué
        if (completedModules.contains(module.getId())) {
            return true;
        }

        // Vérifier si le module précédent est complété
        int previousOrder = order - 1;
        for (Module m : modules) {
            if (m.getOrder() == previousOrder) {
                return completedModules.contains(m.getId());
            }
        }

        return false;
    }

    static class ModuleViewHolder extends RecyclerView.ViewHolder {
        CardView moduleCard;
        TextView moduleTitle;
        TextView moduleDescription;
        ImageView moduleIcon;
        ImageView lockIcon;
        View colorDot;

        ModuleViewHolder(@NonNull View itemView) {
            super(itemView);
            moduleCard = (CardView) itemView;
            moduleTitle = itemView.findViewById(R.id.moduleTitle);
            moduleDescription = itemView.findViewById(R.id.moduleDescription);
            moduleIcon = itemView.findViewById(R.id.moduleIcon);
            lockIcon = itemView.findViewById(R.id.lockIcon);
            colorDot = itemView.findViewById(R.id.colorDot);
        }
    }
}