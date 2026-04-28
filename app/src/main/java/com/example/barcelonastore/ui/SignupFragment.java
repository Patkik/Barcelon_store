package com.example.barcelonastore.ui;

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
import com.example.barcelonastore.data.repository.UserRepository;
import com.example.barcelonastore.databinding.FragmentSignupBinding;

public class SignupFragment extends Fragment {
    private FragmentSignupBinding binding;
    private UserRepository userRepository;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentSignupBinding.inflate(inflater, container, false);
        userRepository = new UserRepository(requireContext());
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        String[] roles = new String[]{"Admin", "Cashier", "Supplier"};
        android.widget.ArrayAdapter<String> adapter = new android.widget.ArrayAdapter<>(
                requireContext(),
                R.layout.list_item_dropdown,
                roles
        );
        binding.actRole.setAdapter(adapter);

        binding.actRole.setOnItemClickListener((parent, view1, position, id) -> {
            String selectedRole = roles[position];
            if ("Supplier".equalsIgnoreCase(selectedRole)) {
                binding.tilCompanyName.setVisibility(View.VISIBLE);
            } else {
                binding.tilCompanyName.setVisibility(View.GONE);
                binding.etCompanyName.setText("");
            }
        });

        binding.btnSignup.setOnClickListener(v -> {
            String firstName = binding.etFirstName.getText().toString().trim();
            String lastName = binding.etLastName.getText().toString().trim();
            String username = binding.etUsername.getText().toString().trim();
            String password = binding.etPassword.getText().toString().trim();
            String confirmPassword = binding.etConfirmPassword.getText().toString().trim();
            String role = binding.actRole.getText().toString().trim();
            String companyName = binding.etCompanyName.getText().toString().trim();

            if (firstName.isEmpty() || lastName.isEmpty() || username.isEmpty() || password.isEmpty() || confirmPassword.isEmpty() || role.isEmpty()) {
                Toast.makeText(getContext(), "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            if ("Supplier".equalsIgnoreCase(role) && companyName.isEmpty()) {
                Toast.makeText(getContext(), "Please enter company name", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!password.equals(confirmPassword)) {
                Toast.makeText(getContext(), "Passwords do not match", Toast.LENGTH_SHORT).show();
                return;
            }

            String fullName = firstName + " " + lastName;
            User newUser = new User(username, password, fullName, role);
            if ("Supplier".equalsIgnoreCase(role)) {
                newUser.setCompanyName(companyName);
            }

            userRepository.insert(newUser, new UserRepository.UserCallback() {
                @Override
                public void onSuccess() {
                    if (getActivity() != null) {
                        getActivity().runOnUiThread(() -> {
                            if ("Admin".equalsIgnoreCase(role)) {
                                Toast.makeText(getContext(), "Admin request sent. Wait for verification.", Toast.LENGTH_LONG).show();
                            } else {
                                Toast.makeText(getContext(), "Registration successful", Toast.LENGTH_SHORT).show();
                            }
                            Navigation.findNavController(view).navigateUp();
                        });
                    }
                }

                @Override
                public void onError(String error) {
                    getActivity().runOnUiThread(() -> 
                        Toast.makeText(getContext(), "Registration error: " + error, Toast.LENGTH_SHORT).show()
                    );
                }
            });
        });

        binding.tvLogin.setOnClickListener(v -> 
            Navigation.findNavController(view).navigateUp()
        );
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
