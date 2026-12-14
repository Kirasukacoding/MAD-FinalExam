package com.example.finalexam;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
public class RegisterActivity extends AppCompatActivity {
    EditText etShopName, etOwnerName, etEmail, etPassword, etConfirmPassword;
    DatabaseHelper db;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);
        db = new DatabaseHelper(this);
        etShopName = findViewById(R.id.etShopName);
        etOwnerName = findViewById(R.id.etOwnerName);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);
        Button btnRegister = findViewById(R.id.btnRegister);
        TextView tvLoginLink = findViewById(R.id.tvLoginLink);
        btnRegister.setOnClickListener(view -> {
            String shopName = etShopName.getText().toString().trim();
            String ownerName = etOwnerName.getText().toString().trim();
            String email = etEmail.getText().toString().trim();
            String password = etPassword.getText().toString().trim();
            String confirm = etConfirmPassword.getText().toString().trim();
            if (shopName.isEmpty()) {
                etShopName.setError("Shop name cannot be empty");
                return;
            }
            if (ownerName.isEmpty()) {
                etOwnerName.setError("Owner name cannot be empty");
                return;
            }
            if (email.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                etEmail.setError("Email is not valid");
                return;
            }
            if (password.length() < 6) {
                etPassword.setError("Password minimum 6 characters");
                return;
            }
            if (!password.equals(confirm)) {
                etConfirmPassword.setError("Password does not match");
                return;
            }
            boolean success = db.registerUser(shopName, ownerName, email, password);
            if (!success) {
                Toast.makeText(RegisterActivity.this, "Email already registered", Toast.LENGTH_SHORT).show();
                return;
            }
            SharedPreferences pref = getSharedPreferences("shop_prefs", MODE_PRIVATE);
            pref.edit()
                    .putString("email", email)
                    .putString("shop_name", shopName)
                    .putString("owner_name", ownerName)
                    .apply();
            Toast.makeText(RegisterActivity.this, "Register successful", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(RegisterActivity.this, MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
        tvLoginLink.setOnClickListener(view -> {
            finish();
        });
    }
}
