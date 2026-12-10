package com.trainerlink.app.adapters;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.trainerlink.app.databinding.ItemClientBinding;
import com.trainerlink.app.models.User;

import java.util.ArrayList;
import java.util.List;

public class ClientAdapter extends RecyclerView.Adapter<ClientAdapter.ClientViewHolder> {

    private List<User> clients = new ArrayList<>();
    private final OnClientClickListener listener;

    public interface OnClientClickListener {
        void onClientClick(User client);
    }

    public ClientAdapter(OnClientClickListener listener) {
        this.listener = listener;
    }

    public void setClients(List<User> clients) {
        this.clients = clients;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ClientViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemClientBinding binding = ItemClientBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ClientViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ClientViewHolder holder, int position) {
        holder.bind(clients.get(position));
    }

    @Override
    public int getItemCount() {
        return clients.size();
    }

    class ClientViewHolder extends RecyclerView.ViewHolder {

        private final ItemClientBinding binding;

        ClientViewHolder(ItemClientBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(User client) {
            binding.tvClientName.setText(client.getName());
            binding.tvClientEmail.setText(client.getEmail());

            String name = client.getName();
            if (name != null && !name.isEmpty()) {
                binding.tvAvatarLetter.setText(String.valueOf(name.charAt(0)).toUpperCase());
            }

            binding.getRoot().setOnClickListener(v -> {
                if (listener != null) {
                    listener.onClientClick(client);
                }
            });
        }
    }
}
