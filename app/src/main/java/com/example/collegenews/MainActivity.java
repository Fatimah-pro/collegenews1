package com.example.collegenews;

import android.content.Intent;
import android.os.Bundle;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.Spinner;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.Collections;
import java.util.List;

/**
 * MainActivity: The main screen that displays the list of news and resources.
 * It handles resource display, sorting, and user menu interactions.
 */
public class MainActivity extends AppCompatActivity implements ResourceAdapter.OnResourceRatedListener {

    // UI Components
    private RecyclerView rvResources;
    private ResourceAdapter adapter;
    private List<Resource> resourceList;
    private Spinner spinnerSort;
    private ImageView ivMenu;

    // Database helper for data operations
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize UI components
        rvResources = findViewById(R.id.rv_resources);
        spinnerSort = findViewById(R.id.spinner_sort);
        ivMenu = findViewById(R.id.iv_menu);
        dbHelper = new DatabaseHelper(this);

        // Setup the list and sorting controls
        setupRecyclerView();
        setupSpinner();
        setupMenu();
    }

    /**
     * Set up the popup menu for the profile icon (e.g., Logout)
     */
    private void setupMenu() {
        ivMenu.setOnClickListener(v -> {
            PopupMenu popup = new PopupMenu(MainActivity.this, ivMenu);
            popup.getMenu().add("Logout");
            popup.setOnMenuItemClickListener(item -> {
                if (item.getTitle().equals("Logout")) {
                    // Handle logout by returning to LoginActivity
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

    /**
     * Set up the dropdown (Spinner) for sorting resources
     */
    private void setupSpinner() {
        String[] sortOptions = {"Latest", "Highest", "Lowest"};
        ArrayAdapter<String> sortAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, sortOptions);
        sortAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerSort.setAdapter(sortAdapter);

        // Listener to trigger sorting when a new option is selected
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

    /**
     * Logic to sort the list of resources based on the selected criterion
     */
    private void sortResources(String criterion) {
        if (resourceList == null || adapter == null) return;

        switch (criterion) {
            case "Latest":
                // Sort by date added (newest first)
                Collections.sort(resourceList, (r1, r2) -> r2.getAddedDate().compareTo(r1.getAddedDate()));
                break;
            case "Highest":
                // Sort by average rating (highest stars first)
                Collections.sort(resourceList, (r1, r2) -> {
                    if (r1.getAverageRating() > r2.getAverageRating()) return -1;
                    if (r1.getAverageRating() < r2.getAverageRating()) return 1;
                    return r2.getAddedDate().compareTo(r1.getAddedDate()); // Tie-breaker: newest first
                });
                break;
            case "Lowest":
                // Sort by average rating (lowest stars first)
                Collections.sort(resourceList, (r1, r2) -> {
                    if (r1.getAverageRating() < r2.getAverageRating()) return -1;
                    if (r1.getAverageRating() > r2.getAverageRating()) return 1;
                    return r2.getAddedDate().compareTo(r1.getAddedDate()); // Tie-breaker: newest first
                });
                break;
        }
        // Notify the adapter that the data order has changed to refresh the UI
        adapter.notifyDataSetChanged();
    }

    /**
     * Callback triggered when a resource is rated in the adapter
     */
    @Override
    public void onResourceRated() {
        // Re-apply the current sorting to reflect the new rating position immediately
        String selectedSort = spinnerSort.getSelectedItem().toString();
        sortResources(selectedSort);
    }

    /**
     * Initialize the RecyclerView and load resources from the database
     */
    private void setupRecyclerView() {
        resourceList = dbHelper.getAllResources();

        adapter = new ResourceAdapter(resourceList, dbHelper, this);
        rvResources.setLayoutManager(new LinearLayoutManager(this));
        rvResources.setAdapter(adapter);
    }
}
