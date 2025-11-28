package com.iset.dsi.localeat.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.iset.dsi.localeat.R;

public class SignUpActivity extends AppCompatActivity {

    private FirebaseAuth mAuth;
    private EditText inputUsername, inputEmailPhone, inputPassword, inputVerifyPassword;
    private Button btnSignup;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);

        // Initialiser Firebase Auth
        mAuth = FirebaseAuth.getInstance();

        // Lier les views
        inputUsername = findViewById(R.id.inputUsername);
        inputEmailPhone = findViewById(R.id.inputEmailPhone);
        inputPassword = findViewById(R.id.inputPassword);
        inputVerifyPassword = findViewById(R.id.inputVerifyPassword);
        btnSignup = findViewById(R.id.btnSignup);

        btnSignup.setOnClickListener(v -> {
            String username = inputUsername.getText().toString().trim();
            String emailOrPhone = inputEmailPhone.getText().toString().trim();
            String password = inputPassword.getText().toString().trim();
            String verifyPassword = inputVerifyPassword.getText().toString().trim();

            // Vérifications simples
            if (username.isEmpty() || emailOrPhone.isEmpty() || password.isEmpty() || verifyPassword.isEmpty()) {
                Toast.makeText(this, "Veuillez remplir tous les champs", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!password.equals(verifyPassword)) {
                Toast.makeText(this, "Les mots de passe ne correspondent pas", Toast.LENGTH_SHORT).show();
                return;
            }

            // TODO: Appeler ton serveur pour créer un compte et obtenir un custom token
            fetchCustomTokenFromServer(username, emailOrPhone, password, verifyPassword);
        });
    }

    /**
     * Appelle ton serveur pour créer un compte et récupérer le custom token Firebase.
     * Pour le moment, on simule avec un token fixe.
     */
    private void fetchCustomTokenFromServer(String username, String emailOrPhone, String password, String verifyPassword) {
        // Simuler un appel serveur -> renvoyer un custom token
        String customToken = "VOTRE_CUSTOM_TOKEN_DEPUIS_SERVEUR";

        // Authentifier l'utilisateur avec Firebase
        signInWithCustomToken(customToken);
    }

    /**
     * Se connecter à Firebase avec le custom token
     */
    private void signInWithCustomToken(String customToken) {
        mAuth.signInWithCustomToken(customToken)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser user = mAuth.getCurrentUser();
                        updateUI(user); // redirige vers MainActivity / FragmentHome
                    } else {
                        Toast.makeText(this, "Authentication failed.", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    /**
     * Rediriger vers MainActivity avec le fragment home ouvert
     */
    private void updateUI(FirebaseUser user) {
        if (user != null) {
            Intent intent = new Intent(SignUpActivity.this, MainActivity.class);
            intent.putExtra("openFragment", "home"); // clé pour indiquer le fragment à ouvrir
            startActivity(intent);
            finish();
        }
    }

    @Override
    protected void onStart() {
        super.onStart();
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null) {
            updateUI(currentUser);
        }
    }
}
