package com.school.eventgates.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.school.eventgates.data.FakeDataSource;
import com.school.eventgates.data.repository.AuthRepository;
import com.school.eventgates.data.sync.SyncWorker;
import com.school.eventgates.databinding.ActivityLoginBinding;
import com.school.eventgates.model.User;
import com.school.eventgates.ui.MainActivity;

public class LoginActivity extends AppCompatActivity {

    private ActivityLoginBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        FakeDataSource.getInstance().init(getApplicationContext());

        AuthRepository authRepo = FakeDataSource.getInstance().getAuthRepo();

        if (authRepo.restoreSession()) {
            SyncWorker.enqueueSync(this);
            startActivity(new Intent(this, MainActivity.class));
            finish();
            return;
        }

        binding.loginButton.setOnClickListener(v -> {
            String username = binding.usernameEditText.getText().toString().trim();
            String password = binding.passwordEditText.getText().toString().trim();

            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please enter username and password", Toast.LENGTH_SHORT).show();
                return;
            }

            binding.loginButton.setEnabled(false);
            binding.loginButton.setText("Signing in...");

            authRepo.login(username, password, new AuthRepository.AuthCallback() {
                @Override
                public void onSuccess(User user) {
                    binding.loginButton.setEnabled(true);
                    binding.loginButton.setText("Sign in");
                    SyncWorker.enqueueSync(LoginActivity.this);
                    startActivity(new Intent(LoginActivity.this, MainActivity.class));
                    finish();
                }

                @Override
                public void onError(String message) {
                    binding.loginButton.setEnabled(true);
                    binding.loginButton.setText("Sign in");
                    Toast.makeText(LoginActivity.this, message, Toast.LENGTH_SHORT).show();
                }
            });
        });

        binding.signUpLink.setOnClickListener(v -> {
            startActivity(new Intent(this, SignupActivity.class));
        });
    }
}
