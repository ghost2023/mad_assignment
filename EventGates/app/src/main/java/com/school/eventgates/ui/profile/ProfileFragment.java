package com.school.eventgates.ui.profile;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.school.eventgates.R;
import com.school.eventgates.data.FakeDataSource;
import com.school.eventgates.databinding.FragmentProfileBinding;
import com.school.eventgates.model.User;
import com.school.eventgates.ui.auth.LoginActivity;

public class ProfileFragment extends Fragment {

    private FragmentProfileBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentProfileBinding.inflate(inflater, container, false);
        binding.editProfileButton.setOnClickListener(v -> showEditDialog());
        binding.logoutButton.setOnClickListener(v -> logout());
        refresh();
        return binding.getRoot();
    }

    private void refresh() {
        User user = FakeDataSource.getInstance().getCurrentUser();
        if (user == null) return;
        binding.profileInitials.setText(initialsFor(user.getDisplayName()));
        binding.profileName.setText(user.getDisplayName());
        binding.profileRole.setText(roleLabel(user.getRole()));
        binding.profileEmail.setText(user.getEmail());
        binding.profileAccess.setText(accessText(user.getRole()));
    }

    private void showEditDialog() {
        User user = FakeDataSource.getInstance().getCurrentUser();
        if (user == null) return;
        LinearLayout form = new LinearLayout(requireContext());
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(dp(4), dp(4), dp(4), 0);
        TextInputEditText nameInput = addInput(form, "Display name", user.getDisplayName(), InputType.TYPE_CLASS_TEXT);
        TextInputEditText emailInput = addInput(form, "Email", user.getEmail(), InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Edit profile")
                .setView(form)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Save", (dialog, which) -> {
                    String newName = valueOf(nameInput, user.getDisplayName());
                    String newEmail = valueOf(emailInput, user.getEmail());
                    user.setDisplayName(newName);
                    user.setEmail(newEmail);
                    FakeDataSource.getInstance().getAuthRepo().updateUser(user);
                    refresh();
                })
                .show();
    }

    private TextInputEditText addInput(LinearLayout form, String label, String value, int inputType) {
        TextInputLayout layout = new TextInputLayout(requireContext());
        layout.setHint(label);
        TextInputEditText editText = new TextInputEditText(requireContext());
        editText.setInputType(inputType);
        editText.setText(value);
        layout.addView(editText);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        params.setMargins(0, 0, 0, dp(12));
        form.addView(layout, params);
        return editText;
    }

    private String valueOf(TextInputEditText input, String fallback) {
        if (input.getText() == null) return fallback;
        String value = input.getText().toString().trim();
        return value.isEmpty() ? fallback : value;
    }

    private String initialsFor(String displayName) {
        if (displayName == null || displayName.trim().isEmpty()) return "?";
        String[] parts = displayName.trim().split("\\s+");
        String first = parts[0].substring(0, 1);
        String second = parts.length > 1 ? parts[1].substring(0, 1) : "";
        return (first + second).toUpperCase();
    }

    private String roleLabel(User.Role role) {
        if (role == User.Role.ORGANIZER) return "Event organizer";
        if (role == User.Role.BOUNCER) return "Event bouncer";
        return "Participant";
    }

    private String accessText(User.Role role) {
        if (role == User.Role.ORGANIZER) return "Access: event CRUD, attendee rosters, registration totals";
        if (role == User.Role.BOUNCER) return "Access: guest lookup and door check-in";
        return "Access: event discovery, registration, saved passes";
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density);
    }

    private void logout() {
        FakeDataSource.getInstance().logout();
        Intent intent = new Intent(requireContext(), LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
