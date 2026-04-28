package com.example.barcelonastore;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.splashscreen.SplashScreen;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.NavigationUI;

import com.example.barcelonastore.data.AppDatabase;
import com.example.barcelonastore.data.repository.ProductRepository;
import com.example.barcelonastore.data.repository.UserRepository;
import com.example.barcelonastore.databinding.ActivityMainBinding;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class MainActivity extends AppCompatActivity {
    private ActivityMainBinding binding;
    private NavController navController;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        SplashScreen.installSplashScreen(this);
        super.onCreate(savedInstanceState);

        // Sync data from Firebase to restore local database if empty
        new UserRepository(this).syncFromFirebase();
        new ProductRepository(getApplication()).syncAllProducts();
        
        // Enable edge-to-edge
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Handle window insets for edge-to-edge
        ViewCompat.setOnApplyWindowInsetsListener(binding.mainContainer, (v, windowInsets) -> {
            Insets insets = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(0, insets.top, 0, 0);
            binding.bottomNavigation.setPadding(0, 0, 0, insets.bottom);
            return WindowInsetsCompat.CONSUMED;
        });

        NavHostFragment navHostFragment = (NavHostFragment) getSupportFragmentManager()
                .findFragmentById(R.id.nav_host_fragment);
        if (navHostFragment != null) {
            navController = navHostFragment.getNavController();
            NavigationUI.setupWithNavController(binding.bottomNavigation, navController);

            navController.addOnDestinationChangedListener((controller, destination, arguments) -> {
                if (destination.getId() == R.id.loginFragment || destination.getId() == R.id.signupFragment) {
                    binding.bottomNavigation.setVisibility(android.view.View.GONE);
                    binding.appHeader.setVisibility(android.view.View.GONE);
                } else {
                    binding.bottomNavigation.setVisibility(android.view.View.VISIBLE);
                    binding.appHeader.setVisibility(android.view.View.VISIBLE);
                    updateMenuVisibility();
                }
            });
        }

        binding.ivHeaderSettings.setOnClickListener(v -> {
            if (navController != null) {
                navController.navigate(R.id.profileFragment);
            }
        });
        binding.ivHeaderLogout.setOnClickListener(v -> showLogoutConfirmation());
        binding.ivHeaderNotification.setOnClickListener(v -> {
            if (navController != null) {
                navController.navigate(R.id.notificationsFragment);
            }
        });

        // Observe unread notifications for badge
        AppDatabase.getDatabase(this).notificationDao().getUnreadCount()
                .observe(this, count -> {
                    if (count != null && count > 0) {
                        binding.tvNotificationBadge.setVisibility(android.view.View.VISIBLE);
                        binding.tvNotificationBadge.setText(String.valueOf(count));
                    } else {
                        binding.tvNotificationBadge.setVisibility(android.view.View.GONE);
                    }
                });
    }

    private void updateMenuVisibility() {
        android.content.SharedPreferences sharedPref = getSharedPreferences("UserPrefs", android.content.Context.MODE_PRIVATE);
        String role = sharedPref.getString("role", "Cashier");
        
        int menuRes;
        if ("Admin".equalsIgnoreCase(role)) {
            menuRes = R.menu.menu_admin;
        } else if ("Supplier".equalsIgnoreCase(role)) {
            menuRes = R.menu.menu_supplier;
        } else {
            menuRes = R.menu.menu_cashier;
        }
        
        // Only re-inflate if the menu resource has changed to avoid losing selection
        if (binding.bottomNavigation.getTag() == null || (int)binding.bottomNavigation.getTag() != menuRes) {
            binding.bottomNavigation.getMenu().clear();
            binding.bottomNavigation.inflateMenu(menuRes);
            binding.bottomNavigation.setTag(menuRes);
            // Re-setup with NavController because clear() and inflateMenu() might detach it
            NavigationUI.setupWithNavController(binding.bottomNavigation, navController);
        }
    }

    private void showLogoutConfirmation() {
        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Log Out")
                .setMessage("Are you sure you want to log out?")
                .setPositiveButton("Logout", (dialog, which) -> {
                    logout();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void logout() {
        android.content.SharedPreferences sharedPref = getSharedPreferences("UserPrefs", android.content.Context.MODE_PRIVATE);
        android.content.SharedPreferences.Editor editor = sharedPref.edit();
        editor.remove("username");
        editor.remove("role");
        editor.apply();

        // Clear menu state
        binding.bottomNavigation.setTag(null);
        binding.bottomNavigation.getMenu().clear();
        binding.bottomNavigation.inflateMenu(R.menu.bottom_navigation);
        
        // Re-setup with NavController to ensure it handles the placeholder menu if needed, 
        // though visibility will be GONE soon.
        NavigationUI.setupWithNavController(binding.bottomNavigation, navController);

        navController.navigate(R.id.loginFragment);
    }

    @Override
    public boolean onSupportNavigateUp() {
        return navController.navigateUp() || super.onSupportNavigateUp();
    }
}
