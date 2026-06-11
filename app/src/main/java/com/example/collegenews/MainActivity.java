package com.example.collegenews;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.Spinner;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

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

        setupSpinner();
        setupRecyclerView();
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
        String[] sortOptions = {"Latest", "Highest Rated", "Lowest"};
        ArrayAdapter<String> sortAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, sortOptions);
        sortAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerSort.setAdapter(sortAdapter);
    }

    private void setupRecyclerView() {
        resourceList = dbHelper.getAllResources();

        adapter = new ResourceAdapter(resourceList, dbHelper);
        rvResources.setLayoutManager(new LinearLayoutManager(this));
        rvResources.setAdapter(adapter);
    }
}
