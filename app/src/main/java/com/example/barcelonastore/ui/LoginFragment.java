package com.example.barcelonastore.ui;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import com.example.barcelonastore.R;
import com.example.barcelonastore.data.AppDatabase;
import com.example.barcelonastore.data.entity.User;
import com.example.barcelonastore.databinding.FragmentLoginBinding;
import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.GoogleAuthProvider;

import android.content.Intent;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

public class LoginFragment extends Fragment {
    private FragmentLoginBinding binding;
    private FirebaseAuth mAuth;
    private GoogleSignInClient mGoogleSignInClient;
    private ActivityResultLauncher<Intent> googleSignInLauncher;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentLoginBinding.inflate(inflater, container, false);
        mAuth = FirebaseAuth.getInstance();
        setupGoogleSignIn();
        return binding.getRoot();
    }

    private void setupGoogleSignIn() {
        GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken(getString(R.string.default_web_client_id))
                .requestEmail()
                .build();

        mGoogleSignInClient = GoogleSignIn.getClient(requireActivity(), gso);

        googleSignInLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == getActivity().RESULT_OK) {
                        Intent data = result.getData();
                        Task<GoogleSignInAccount> task = GoogleSignIn.getSignedInAccountFromIntent(data);
                        try {
                            GoogleSignInAccount account = task.getResult(ApiException.class);
                            firebaseAuthWithGoogle(account.getIdToken());
                        } catch (ApiException e) {
                            Toast.makeText(getContext(), "Google sign in failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    }
                }
        );
    }

    private void firebaseAuthWithGoogle(String idToken) {
        AuthCredential credential = GoogleAuthProvider.getCredential(idToken, null);
        mAuth.signInWithCredential(credential)
                .addOnCompleteListener(getActivity(), task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser user = mAuth.getCurrentUser();
                        String fullName = user != null ? user.getDisplayName() : "";
                        handleSuccessfulLogin(user.getEmail(), fullName, "Admin"); // Default role or fetch from DB
                    } else {
                        Toast.makeText(getContext(), "Authentication Failed.", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void handleSuccessfulLogin(String username, String fullName, String role) {
        if (isAdded() && getActivity() != null) {
            SharedPreferences sharedPref = getActivity().getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
            SharedPreferences.Editor editor = sharedPref.edit();
            editor.putString("username", username);
            editor.putString("full_name", fullName);
            editor.putString("role", role);
            editor.apply();

            navigateToDashboard(role);
        }
    }

    private void navigateToDashboard(String role) {
        View view = getView();
        if (view != null) {
            if ("Supplier".equalsIgnoreCase(role)) {
                Navigation.findNavController(view).navigate(R.id.action_loginFragment_to_supplierDashboardFragment);
            } else {
                Navigation.findNavController(view).navigate(R.id.action_loginFragment_to_dashboardFragment);
            }
        }
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Session Persistence Check
        SharedPreferences sharedPref = getActivity().getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
        if (sharedPref.contains("username")) {
            String role = sharedPref.getString("role", "");
            navigateToDashboard(role);
            return;
        }

        binding.btnGoogleLogin.setOnClickListener(v -> {
            mGoogleSignInClient.signOut().addOnCompleteListener(task -> {
                Intent signInIntent = mGoogleSignInClient.getSignInIntent();
                googleSignInLauncher.launch(signInIntent);
            });
        });

        binding.tvForgotPassword.setOnClickListener(v -> showForgotPasswordDialog());

        binding.btnLogin.setOnClickListener(v -> {
            String username = binding.etUsername.getText().toString();
            String password = binding.etPassword.getText().toString();

            int selectedTab = binding.loginTabLayout.getSelectedTabPosition();
            String requiredRole;
            switch (selectedTab) {
                case 0: requiredRole = "Admin"; break;
                case 1: requiredRole = "Cashier"; break; // Staff maps to Cashier
                case 2: requiredRole = "Supplier"; break;
                default: requiredRole = "Admin";
            }

            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(getContext(), "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            AppDatabase.databaseWriteExecutor.execute(() -> {
                try {
                    User user = AppDatabase.getDatabase(getContext()).userDao().login(username, password);
                    if (user != null) {
                        // Check if the role matches the selected tab
                        if (!user.getRole().equalsIgnoreCase(requiredRole)) {
                            getActivity().runOnUiThread(() -> 
                                Toast.makeText(getContext(), "Invalid account for " + requiredRole + " login.", Toast.LENGTH_SHORT).show()
                            );
                            return;
                        }

                        if (!user.isVerified()) {
                            getActivity().runOnUiThread(() -> 
                                Toast.makeText(getContext(), "Your Admin account is pending verification.", Toast.LENGTH_LONG).show()
                            );
                            return;
                        }

                        getActivity().runOnUiThread(() -> {
                            if (!isAdded() || getView() == null) return;
                            SharedPreferences.Editor editor = sharedPref.edit();
                            editor.putString("username", user.getUsername());
                            editor.putString("full_name", user.getFullName());
                            editor.putString("role", user.getRole());
                            editor.apply();

                            Toast.makeText(getContext(), "Login Successful", Toast.LENGTH_SHORT).show();
                            navigateToDashboard(user.getRole());
                        });
                    } else {
                        getActivity().runOnUiThread(() -> 
                            Toast.makeText(getContext(), "Invalid username or password", Toast.LENGTH_SHORT).show()
                        );
                    }
                } catch (Exception e) {
                    android.util.Log.e("LoginError", "Error during login", e);
                    getActivity().runOnUiThread(() -> 
                        Toast.makeText(getContext(), "Database error: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                    );
                }
            });
        });

        binding.tvSignup.setOnClickListener(v -> 
            Navigation.findNavController(view).navigate(R.id.action_loginFragment_to_signupFragment)
        );
    }

    private void showForgotPasswordDialog() {
        android.widget.EditText etUsername = new android.widget.EditText(getContext());
        etUsername.setHint("Enter Username");
        
        android.widget.EditText etNewPassword = new android.widget.EditText(getContext());
        etNewPassword.setHint("Enter New Password");
        etNewPassword.setInputType(android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD);

        android.widget.LinearLayout layout = new android.widget.LinearLayout(getContext());
        layout.setOrientation(android.widget.LinearLayout.VERTICAL);
        layout.setPadding(50, 20, 50, 20);
        layout.addView(etUsername);
        layout.addView(etNewPassword);

        new androidx.appcompat.app.AlertDialog.Builder(requireContext())
                .setTitle("Reset Password")
                .setView(layout)
                .setPositiveButton("Reset", (dialog, which) -> {
                    String username = etUsername.getText().toString();
                    String newPassword = etNewPassword.getText().toString();
                    
                    if (username.isEmpty() || newPassword.isEmpty()) {
                        Toast.makeText(getContext(), "Fields cannot be empty", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    AppDatabase.databaseWriteExecutor.execute(() -> {
                        User user = AppDatabase.getDatabase(getContext()).userDao().getUserByUsername(username);
                        if (user != null) {
                            AppDatabase.getDatabase(getContext()).userDao().updatePassword(username, newPassword);
                            getActivity().runOnUiThread(() -> 
                                Toast.makeText(getContext(), "Password reset successful", Toast.LENGTH_SHORT).show()
                            );
                        } else {
                            getActivity().runOnUiThread(() -> 
                                Toast.makeText(getContext(), "User not found", Toast.LENGTH_SHORT).show()
                            );
                        }
                    });
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
