package com.school.eventgates.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.school.eventgates.R;
import com.school.eventgates.data.FakeDataSource;
import com.school.eventgates.data.repository.AuthRepository;
import com.school.eventgates.data.sync.SyncWorker;
import com.school.eventgates.databinding.ActivitySignupBinding;
import com.school.eventgates.model.User;
import com.school.eventgates.ui.MainActivity;

public class SignupActivity extends AppCompatActivity {

    private ActivitySignupBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySignupBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.chipParticipant.setChecked(true);

        FakeDataSource.getInstance().init(getApplicationContext());

        binding.signUpButton.setOnClickListener(v -> {
            String name = binding.nameEditText.getText().toString().trim();
            String email = binding.emailEditText.getText().toString().trim();
            String username = binding.usernameEditText.getText().toString().trim();
            String password = binding.passwordEditText.getText().toString().trim();

            if (name.isEmpty() || email.isEmpty() || username.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            if (password.length() < 4) {
                Toast.makeText(this, "Password must be at least 4 characters", Toast.LENGTH_SHORT).show();
                return;
            }

            String role = "PARTICIPANT";
            if (binding.chipOrganizer.isChecked()) {
                role = "ORGANIZER";
            } else if (binding.chipBouncer.isChecked()) {
                role = "BOUNCER";
            }

            binding.signUpButton.setEnabled(false);
            binding.signUpButton.setText("Creating account...");

            AuthRepository authRepo = FakeDataSource.getInstance().getAuthRepo();
            authRepo.signup(username, password, email, name, role, new AuthRepository.AuthCallback() {
                @Override
                public void onSuccess(User user) {
                    binding.signUpButton.setEnabled(true);
                    binding.signUpButton.setText("Sign up");
                    Toast.makeText(SignupActivity.this, "Account created!", Toast.LENGTH_SHORT).show();
                    SyncWorker.enqueueSync(SignupActivity.this);
                    Intent intent = new Intent(SignupActivity.this, MainActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                }

                @Override
                public void onError(String message) {
                    binding.signUpButton.setEnabled(true);
                    binding.signUpButton.setText("Sign up");
                    Toast.makeText(SignupActivity.this, message, Toast.LENGTH_SHORT).show();
                }
            });
        });

        binding.signInLink.setOnClickListener(v -> {
            finish();
        });
    }
}
