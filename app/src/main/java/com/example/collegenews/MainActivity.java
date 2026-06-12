package com.example.collegenews;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.Spinner;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class MainActivity extends AppCompatActivity implements ResourceAdapter.OnResourceRatedListener {

    private RecyclerView rvResources;
    private ResourceAdapter adapter;
    private List<Resource> resourceList;
    private Spinner spinnerSort;
    private ImageView ivMenu;

    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        rvResources = findViewById(R.id.rv_resources);
        spinnerSort = findViewById(R.id.spinner_sort);
        ivMenu = findViewById(R.id.iv_menu);
        dbHelper = new DatabaseHelper(this);

        setupRecyclerView();
        setupSpinner();
        setupMenu();
    }

    private void setupMenu() {
        ivMenu.setOnClickListener(v -> {
            PopupMenu popup = new PopupMenu(MainActivity.this, ivMenu);
            popup.getMenu().add("Logout");
            popup.setOnMenuItemClickListener(item -> {
                if (item.getTitle().equals("Logout")) {
                    Intent intent = new Intent(MainActivity.this, LoginActivity.class);
                    startActivity(intent);
                    finish();
                    return true;
                }
                return false;
            });
            popup.show();
        });
    }

    private void setupSpinner() {
        String[] sortOptions = {"Latest", "Highest", "Lowest"};
        ArrayAdapter<String> sortAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, sortOptions);
        sortAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerSort.setAdapter(sortAdapter);

        spinnerSort.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, android.view.View view, int position, long id) {
                sortResources(sortOptions[position]);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
    }

    private void sortResources(String criterion) {
        if (resourceList == null || adapter == null) return;

        switch (criterion) {
            case "Latest":
                Collections.sort(resourceList, (r1, r2) -> r2.getAddedDate().compareTo(r1.getAddedDate()));
                break;
            case "Highest":
                Collections.sort(resourceList, (r1, r2) -> {
                    // Highest rating (e.g. 5.0) at the top
                    if (r1.getAverageRating() > r2.getAverageRating()) return -1;
                    if (r1.getAverageRating() < r2.getAverageRating()) return 1;
                    // Tie-breaker: newest first
                    return r2.getAddedDate().compareTo(r1.getAddedDate());
                });
                break;
            case "Lowest":
                Collections.sort(resourceList, (r1, r2) -> {
                    // Lowest rating (e.g. 1.0) at the top
                    if (r1.getAverageRating() < r2.getAverageRating()) return -1;
                    if (r1.getAverageRating() > r2.getAverageRating()) return 1;
                    // Tie-breaker: newest first
                    return r2.getAddedDate().compareTo(r1.getAddedDate());
                });
                break;
        }
        adapter.notifyDataSetChanged();
    }

    @Override
    public void onResourceRated() {
        String selectedSort = spinnerSort.getSelectedItem().toString();
        sortResources(selectedSort);
    }

    private void setupRecyclerView() {
        resourceList = dbHelper.getAllResources();

        adapter = new ResourceAdapter(resourceList, dbHelper, this);
        rvResources.setLayoutManager(new LinearLayoutManager(this));
        rvResources.setAdapter(adapter);
    }
}
