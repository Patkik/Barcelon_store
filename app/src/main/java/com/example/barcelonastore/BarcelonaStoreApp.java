package com.example.barcelonastore;

import android.app.Application;
import com.cloudinary.android.MediaManager;
import com.google.firebase.FirebaseApp;
import dagger.hilt.android.HiltAndroidApp;
import java.util.HashMap;
import java.util.Map;

@HiltAndroidApp
public class BarcelonaStoreApp extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        
        // Initialize Firebase
        FirebaseApp.initializeApp(this);
        
        // Initialize Cloudinary
        Map<String, String> config = new HashMap<>();
        config.put("cloud_name", "deomu4s3h");
        config.put("api_key", "962183879537559");
        config.put("api_secret", "H7dQGY3htt-gy-RQoY7JP3zyGbc");
        MediaManager.init(this, config);
    }
}
