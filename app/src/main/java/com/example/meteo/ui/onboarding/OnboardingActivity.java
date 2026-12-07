package com.example.meteo.ui.onboarding;

import android.Manifest;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.meteo.R;
import com.example.meteo.location.LocationHelper;
import com.example.meteo.ui.home.HomeActivity;
import com.example.meteo.ui.search.SearchActivity;
import com.example.meteo.utils.InsetsHelper;
import com.example.meteo.utils.PreferencesManager;
import com.example.meteo.viewmodel.LocationsViewModel;

public class OnboardingActivity extends AppCompatActivity {

    private LocationsViewModel viewModel;
    private View progress;
    private View btnUseLocation;
    private View btnSearchCity;

    // Asks Android for the location permission
    private final ActivityResultLauncher<String[]> permissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(),
                    result -> {
                        if (LocationHelper.hasPermission(this)) {
                            viewModel.useCurrentLocation();
                        } else {
                            Toast.makeText(this, R.string.error_permission,
                                    Toast.LENGTH_LONG).show();
                        }
                    });

    // Opens the city search and waits for the result
    private final ActivityResultLauncher<Intent> searchLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(),
                    result -> {
                        if (result.getResultCode() == RESULT_OK) {
                            goHome();
                        }
                    });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        EdgeToEdge.enable(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_onboarding);
        InsetsHelper.apply(findViewById(R.id.root), findViewById(R.id.content));

        progress = findViewById(R.id.progress);
        btnUseLocation = findViewById(R.id.btnUseLocation);
        btnSearchCity = findViewById(R.id.btnSearchCity);

        viewModel = new ViewModelProvider(this).get(LocationsViewModel.class);
        viewModel.getGpsResult().observe(this, resource -> {
            if (resource == null) {
                return;
            }
            switch (resource.status) {
                case LOADING:
                    setLoading(true);
                    break;
                case SUCCESS:
                    setLoading(false);
                    viewModel.clearGpsResult();
                    goHome();
                    break;
                case ERROR:
                    setLoading(false);
                    Toast.makeText(this, resource.message, Toast.LENGTH_LONG).show();
                    viewModel.clearGpsResult();
                    break;
            }
        });

        btnUseLocation.setOnClickListener(v -> {
            if (LocationHelper.hasPermission(this)) {
                viewModel.useCurrentLocation();
            } else {
                permissionLauncher.launch(new String[]{
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION});
            }
        });

        btnSearchCity.setOnClickListener(
                v -> searchLauncher.launch(new Intent(this, SearchActivity.class)));
    }

    private void setLoading(boolean loading) {
        progress.setVisibility(loading ? View.VISIBLE : View.GONE);
        btnUseLocation.setEnabled(!loading);
        btnSearchCity.setEnabled(!loading);
    }

    private void goHome() {
        new PreferencesManager(this).setOnboardingDone(true);
        startActivity(new Intent(this, HomeActivity.class));
        finish();
    }
}