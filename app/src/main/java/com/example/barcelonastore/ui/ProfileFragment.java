package com.example.barcelonastore.ui;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import com.bumptech.glide.Glide;
import com.cloudinary.android.MediaManager;
import com.cloudinary.android.callback.ErrorInfo;
import com.cloudinary.android.callback.UploadCallback;
import com.example.barcelonastore.R;
import com.example.barcelonastore.data.entity.User;
import com.example.barcelonastore.data.repository.UserRepository;
import com.example.barcelonastore.databinding.DialogChangePasswordBinding;
import com.example.barcelonastore.databinding.DialogEditProfileBinding;
import com.example.barcelonastore.databinding.FragmentProfileBinding;

import java.util.Map;

public class ProfileFragment extends Fragment {
    private FragmentProfileBinding binding;
    private UserRepository userRepository;
    private User currentUser;
    private String currentImageUrl;
    private ActivityResultLauncher<Intent> imagePickerLauncher;
    private DialogEditProfileBinding editBinding;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        userRepository = new UserRepository(requireContext());
        
        imagePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                        Uri imageUri = result.getData().getData();
                        if (imageUri != null && editBinding != null) {
                            uploadImageToCloudinary(imageUri);
                        }
                    }
                }
        );
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentProfileBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        loadUserData();

        binding.btnEditProfile.setOnClickListener(v -> {
            showEditProfileDialog();
        });

        binding.btnChangePassword.setOnClickListener(v -> {
            showChangePasswordDialog();
        });

        binding.btnLogout.setOnClickListener(v -> {
            logout();
        });
    }

    private void loadUserData() {
        SharedPreferences sharedPref = requireActivity().getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
        String username = sharedPref.getString("username", "");

        new Thread(() -> {
            currentUser = userRepository.getUserByUsername(username);
            if (currentUser != null && getActivity() != null) {
                getActivity().runOnUiThread(() -> {
                    binding.tvProfileName.setText(currentUser.getFullName());
                    binding.tvProfileRole.setText(currentUser.getRole());
                    currentImageUrl = currentUser.getProfileImageUrl();
                    
                    if (currentImageUrl != null && !currentImageUrl.isEmpty()) {
                        Glide.with(this)
                                .load(currentImageUrl)
                                .placeholder(R.drawable.ic_dashboard)
                                .circleCrop()
                                .into(binding.ivProfilePicture);
                    }
                });
            }
        }).start();
    }

    private void showEditProfileDialog() {
        if (currentUser == null) return;

        editBinding = DialogEditProfileBinding.inflate(getLayoutInflater());
        AlertDialog dialog = new AlertDialog.Builder(requireContext())
                .setView(editBinding.getRoot())
                .create();

        editBinding.etEditFullName.setText(currentUser.getFullName());
        editBinding.etEditCompany.setText(currentUser.getCompanyName());
        
        if (currentImageUrl != null && !currentImageUrl.isEmpty()) {
            Glide.with(this)
                    .load(currentImageUrl)
                    .circleCrop()
                    .into(editBinding.ivEditProfilePicture);
        }

        editBinding.fabSelectImage.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK);
            intent.setType("image/*");
            imagePickerLauncher.launch(intent);
        });

        editBinding.btnCancel.setOnClickListener(v -> dialog.dismiss());
        
        editBinding.btnSave.setOnClickListener(v -> {
            String fullName = editBinding.etEditFullName.getText().toString().trim();
            String company = editBinding.etEditCompany.getText().toString().trim();

            if (fullName.isEmpty()) {
                editBinding.etEditFullName.setError("Required");
                return;
            }

            currentUser.setFullName(fullName);
            currentUser.setCompanyName(company);
            currentUser.setProfileImageUrl(currentImageUrl);

            userRepository.updateUser(currentUser, new UserRepository.UserCallback() {
                @Override
                public void onSuccess() {
                    if (getActivity() != null) {
                        getActivity().runOnUiThread(() -> {
                            Toast.makeText(requireContext(), "Profile updated", Toast.LENGTH_SHORT).show();
                            loadUserData();
                            dialog.dismiss();
                        });
                    }
                }

                @Override
                public void onError(String error) {
                    if (getActivity() != null) {
                        getActivity().runOnUiThread(() -> 
                            Toast.makeText(requireContext(), error, Toast.LENGTH_SHORT).show());
                    }
                }
            });
        });

        dialog.show();
    }

    private void uploadImageToCloudinary(Uri imageUri) {
        if (editBinding == null) return;
        
        editBinding.pbUpload.setVisibility(View.VISIBLE);
        editBinding.btnSave.setEnabled(false);

        MediaManager.get().upload(imageUri)
                .callback(new UploadCallback() {
                    @Override
                    public void onStart(String requestId) {}

                    @Override
                    public void onProgress(String requestId, long bytes, long totalBytes) {}

                    @Override
                    public void onSuccess(String requestId, Map resultData) {
                        if (getActivity() != null) {
                            getActivity().runOnUiThread(() -> {
                                editBinding.pbUpload.setVisibility(View.GONE);
                                editBinding.btnSave.setEnabled(true);
                                currentImageUrl = (String) resultData.get("secure_url");
                                Glide.with(ProfileFragment.this)
                                        .load(currentImageUrl)
                                        .circleCrop()
                                        .into(editBinding.ivEditProfilePicture);
                            });
                        }
                    }

                    @Override
                    public void onError(String requestId, ErrorInfo error) {
                        if (getActivity() != null) {
                            getActivity().runOnUiThread(() -> {
                                editBinding.pbUpload.setVisibility(View.GONE);
                                editBinding.btnSave.setEnabled(true);
                                Toast.makeText(requireContext(), "Upload failed: " + error.getDescription(), Toast.LENGTH_SHORT).show();
                            });
                        }
                    }

                    @Override
                    public void onReschedule(String requestId, ErrorInfo error) {}
                }).dispatch();
    }

    private void showChangePasswordDialog() {
        DialogChangePasswordBinding passBinding = DialogChangePasswordBinding.inflate(getLayoutInflater());
        AlertDialog dialog = new AlertDialog.Builder(requireContext())
                .setView(passBinding.getRoot())
                .create();

        passBinding.btnCancelPassword.setOnClickListener(v -> dialog.dismiss());
        
        passBinding.btnSavePassword.setOnClickListener(v -> {
            String currentPass = passBinding.etCurrentPassword.getText().toString();
            String newPass = passBinding.etNewPassword.getText().toString();
            String confirmPass = passBinding.etConfirmPassword.getText().toString();

            if (currentPass.isEmpty() || newPass.isEmpty()) {
                Toast.makeText(requireContext(), "Fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!newPass.equals(confirmPass)) {
                passBinding.etConfirmPassword.setError("Passwords don't match");
                return;
            }

            if (!currentPass.equals(currentUser.getPassword())) {
                passBinding.etCurrentPassword.setError("Incorrect current password");
                return;
            }

            userRepository.updatePassword(currentUser.getUsername(), newPass, new UserRepository.UserCallback() {
                @Override
                public void onSuccess() {
                    if (getActivity() != null) {
                        getActivity().runOnUiThread(() -> {
                            Toast.makeText(requireContext(), "Password updated", Toast.LENGTH_SHORT).show();
                            dialog.dismiss();
                        });
                    }
                }

                @Override
                public void onError(String error) {
                    if (getActivity() != null) {
                        getActivity().runOnUiThread(() -> 
                            Toast.makeText(requireContext(), error, Toast.LENGTH_SHORT).show());
                    }
                }
            });
        });

        dialog.show();
    }

    private void logout() {
        SharedPreferences sharedPref = requireActivity().getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPref.edit();
        editor.remove("username");
        editor.remove("role");
        editor.apply();

        Navigation.findNavController(requireView()).navigate(R.id.action_global_loginFragment);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
        editBinding = null;
    }
}
