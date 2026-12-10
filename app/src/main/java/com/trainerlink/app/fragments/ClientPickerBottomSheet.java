package com.trainerlink.app.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.trainerlink.app.R;
import com.trainerlink.app.adapters.ClientAdapter;
import com.trainerlink.app.models.User;

import java.util.ArrayList;
import java.util.List;

public class ClientPickerBottomSheet extends BottomSheetDialogFragment {

    private List<User> clients = new ArrayList<>();
    private OnClientSelectedListener listener;

    public interface OnClientSelectedListener {
        void onClientSelected(User client);
    }

    public void setClients(List<User> clients) {
        this.clients = clients;
    }

    public void setOnClientSelectedListener(OnClientSelectedListener listener) {
        this.listener = listener;
    }

    @Override
    public int getTheme() {
        return R.style.TrainerLink_BottomSheet;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_client_picker, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        RecyclerView recyclerView = view.findViewById(R.id.rvPickerClients);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));

        ClientAdapter adapter = new ClientAdapter(client -> {
            if (listener != null) {
                listener.onClientSelected(client);
            }
            dismiss();
        });
        adapter.setClients(clients);
        recyclerView.setAdapter(adapter);
    }
}
