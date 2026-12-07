package com.example.meteo.ui.search;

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
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.meteo.R;
import com.example.meteo.adapters.LocationAdapter;
import com.example.meteo.location.LocationHelper;
import com.example.meteo.models.SavedLocation;
import com.example.meteo.utils.InsetsHelper;
import com.example.meteo.utils.TopBarHelper;
import com.example.meteo.viewmodel.LocationsViewModel;

public class SavedLocationsActivity extends AppCompatActivity {

    private LocationsViewModel viewModel;
    private LocationAdapter adapter;
    private View tvEmpty;
    private View progress;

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

    private final ActivityResultLauncher<Intent> searchLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(),
                    result -> {
                        if (result.getResultCode() == RESULT_OK) {
                            finish(); // a city was chosen: back to the weather screen
                        }
                    });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        EdgeToEdge.enable(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_saved_locations);
        InsetsHelper.apply(findViewById(R.id.root), findViewById(R.id.content));
        TopBarHelper.setup(this, R.string.title_saved);

        tvEmpty = findViewById(R.id.tvEmpty);
        progress = findViewById(R.id.progress);

        viewModel = new ViewModelProvider(this).get(LocationsViewModel.class);

        adapter = new LocationAdapter(true, new LocationAdapter.Listener() {
            @Override
            public void onClick(SavedLocation location) {
                viewModel.select(location);
                finish();
            }

            @Override
            public void onDelete(SavedLocation location) {
                viewModel.remove(location);
            }
        });
        RecyclerView recyclerView = findViewById(R.id.rvSaved);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        viewModel.getSaved().observe(this, list -> {
            adapter.submit(list);
            tvEmpty.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
        });

        viewModel.getGpsResult().observe(this, resource -> {
            if (resource == null) {
                return;
            }
            switch (resource.status) {
                case LOADING:
                    progress.setVisibility(View.VISIBLE);
                    break;
                case SUCCESS:
                    progress.setVisibility(View.GONE);
                    viewModel.clearGpsResult();
                    finish();
                    break;
                case ERROR:
                    progress.setVisibility(View.GONE);
                    Toast.makeText(this, resource.message, Toast.LENGTH_LONG).show();
                    viewModel.clearGpsResult();
                    break;
            }
        });

        findViewById(R.id.btnUseLocation).setOnClickListener(v -> {
            if (LocationHelper.hasPermission(this)) {
                viewModel.useCurrentLocation();
            } else {
                permissionLauncher.launch(new String[]{
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION});
            }
        });

        findViewById(R.id.btnAddCity).setOnClickListener(
                v -> searchLauncher.launch(new Intent(this, SearchActivity.class)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        viewModel.refresh();
    }
}