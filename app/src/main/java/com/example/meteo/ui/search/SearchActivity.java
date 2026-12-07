package com.example.meteo.ui.search;

import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.meteo.R;
import com.example.meteo.adapters.LocationAdapter;
import com.example.meteo.models.Resource;
import com.example.meteo.models.SavedLocation;
import com.example.meteo.utils.InsetsHelper;
import com.example.meteo.utils.TopBarHelper;
import com.example.meteo.viewmodel.SearchViewModel;

import java.util.List;

public class SearchActivity extends AppCompatActivity {

    private static final long SEARCH_DELAY_MS = 400;

    private SearchViewModel viewModel;
    private LocationAdapter adapter;
    private EditText etSearch;
    private RecyclerView rvResults;
    private TextView tvMessage;
    private View progress;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private Runnable pendingSearch;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        EdgeToEdge.enable(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search);
        InsetsHelper.apply(findViewById(R.id.root), findViewById(R.id.content));
        TopBarHelper.setup(this, R.string.title_search);

        etSearch = findViewById(R.id.etSearch);
        rvResults = findViewById(R.id.rvResults);
        tvMessage = findViewById(R.id.tvMessage);
        progress = findViewById(R.id.progress);

        viewModel = new ViewModelProvider(this).get(SearchViewModel.class);

        adapter = new LocationAdapter(false, new LocationAdapter.Listener() {
            @Override
            public void onClick(SavedLocation location) {
                viewModel.select(location);   // saves it and makes it the current city
                setResult(RESULT_OK);
                finish();
            }

            @Override
            public void onDelete(SavedLocation location) {
                // not used on this screen
            }
        });
        rvResults.setLayoutManager(new LinearLayoutManager(this));
        rvResults.setAdapter(adapter);

        viewModel.getResults().observe(this, this::render);

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                scheduleSearch(s.toString());
            }
        });

        etSearch.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                handler.removeCallbacksAndMessages(null);
                viewModel.search(etSearch.getText().toString());
                hideKeyboard();
                return true;
            }
            return false;
        });

        if (savedInstanceState == null) {
            showMessage(getString(R.string.search_prompt));
        }
    }

    // Waits 400 ms after the last key press before searching (saves requests)
    private void scheduleSearch(String query) {
        if (pendingSearch != null) {
            handler.removeCallbacks(pendingSearch);
        }
        pendingSearch = () -> viewModel.search(query);
        handler.postDelayed(pendingSearch, SEARCH_DELAY_MS);
    }

    private void render(Resource<List<SavedLocation>> resource) {
        if (resource == null) {
            return;
        }
        switch (resource.status) {
            case LOADING:
                progress.setVisibility(View.VISIBLE);
                tvMessage.setVisibility(View.GONE);
                break;
            case SUCCESS:
                progress.setVisibility(View.GONE);
                if (resource.data == null) {
                    adapter.submit(java.util.Collections.emptyList());
                    showMessage(getString(R.string.search_prompt));
                } else if (resource.data.isEmpty()) {
                    adapter.submit(resource.data);
                    showMessage(getString(R.string.search_empty));
                } else {
                    adapter.submit(resource.data);
                    tvMessage.setVisibility(View.GONE);
                }
                break;
            case ERROR:
                progress.setVisibility(View.GONE);
                adapter.submit(java.util.Collections.emptyList());
                showMessage(resource.message);
                break;
        }
    }

    private void showMessage(String message) {
        tvMessage.setText(message);
        tvMessage.setVisibility(View.VISIBLE);
    }

    private void hideKeyboard() {
        InputMethodManager manager =
                (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
        if (manager != null) {
            manager.hideSoftInputFromWindow(etSearch.getWindowToken(), 0);
        }
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        super.onDestroy();
    }
}