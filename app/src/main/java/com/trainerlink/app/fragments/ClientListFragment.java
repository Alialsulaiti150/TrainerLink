package com.trainerlink.app.fragments;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.material.snackbar.Snackbar;
import com.trainerlink.app.R;
import com.trainerlink.app.activities.MainActivity;
import com.trainerlink.app.adapters.ClientAdapter;
import com.trainerlink.app.databinding.FragmentClientListBinding;
import com.trainerlink.app.firebase.AuthManager;
import com.trainerlink.app.firebase.UserRepository;
import com.trainerlink.app.models.User;
import com.trainerlink.app.room.entities.UserEntity;
import com.trainerlink.app.utils.Constants;

import java.util.ArrayList;
import java.util.List;

public class ClientListFragment extends Fragment {

    private FragmentClientListBinding binding;
    private ClientAdapter adapter;
    private UserRepository userRepository;
    private String currentUserId;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentClientListBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        currentUserId = AuthManager.getInstance().getCurrentUserId();
        if (currentUserId == null) return;

        userRepository = new UserRepository(requireActivity().getApplication());

        binding.progressLoading.setVisibility(View.VISIBLE);

        adapter = new ClientAdapter(client -> {
            ClientDetailFragment fragment = new ClientDetailFragment();
            Bundle args = new Bundle();
            args.putString(Constants.EXTRA_CLIENT_ID, client.getUid());
            fragment.setArguments(args);
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).navigateToFragment(fragment);
            }
        });

        binding.rvClients.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvClients.setAdapter(adapter);

        userRepository.getCachedUser(currentUserId).observe(getViewLifecycleOwner(), user -> {
            if (user != null && user.getTrainerCode() != null) {
                binding.tvInviteCode.setText(user.getTrainerCode());
            }
        });

        userRepository.getCachedClientsByTrainerId(currentUserId).observe(getViewLifecycleOwner(), entities -> {
            if (entities != null) {
                List<User> users = new ArrayList<>();
                for (UserEntity entity : entities) {
                    users.add(new User(
                            entity.getUid(),
                            entity.getEmail(),
                            entity.getName(),
                            entity.getRole(),
                            entity.getTrainerCode(),
                            entity.getTrainerId()
                    ));
                }
                adapter.setClients(users);
                if (users.isEmpty()) {
                    binding.rvClients.setVisibility(View.GONE);
                    binding.layoutEmptyClients.setVisibility(View.VISIBLE);
                } else {
                    binding.rvClients.setVisibility(View.VISIBLE);
                    binding.layoutEmptyClients.setVisibility(View.GONE);
                }
            }
        });

        userRepository.syncClientsByTrainerId(currentUserId, () -> {
            if (binding != null) {
                binding.progressLoading.setVisibility(View.GONE);
            }
        });

        binding.btnCopy.setOnClickListener(v -> {
            String code = binding.tvInviteCode.getText().toString();
            if (!code.isEmpty()) {
                ClipboardManager clipboard = (ClipboardManager) requireContext().getSystemService(Context.CLIPBOARD_SERVICE);
                clipboard.setPrimaryClip(ClipData.newPlainText("invite_code", code));
                Snackbar.make(binding.getRoot(), R.string.invite_code_copied, Snackbar.LENGTH_SHORT).show();
            }
        });

        binding.swipeRefresh.setColorSchemeResources(R.color.primary);
        binding.swipeRefresh.setOnRefreshListener(() ->
                userRepository.syncClientsByTrainerId(currentUserId, () -> {
                    if (binding != null) {
                        binding.swipeRefresh.setRefreshing(false);
                    }
                })
        );
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
