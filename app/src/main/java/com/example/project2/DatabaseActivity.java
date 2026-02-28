package com.example.project2;

import android.database.Cursor;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.GridView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

public class DatabaseActivity extends AppCompatActivity {

    private DatabaseHelper db;
    private EditText etDate, etWeight;
    private Button btnAdd, btnUpdate, btnDelete;
    private GridView gridWeights;

    private WeightAdapter adapter;

    private int selectedId = -1;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_database);

        db = new DatabaseHelper(this);

        etDate = findViewById(R.id.etDate);
        etWeight = findViewById(R.id.etWeight);
        btnAdd = findViewById(R.id.btnAdd);
        btnUpdate = findViewById(R.id.btnUpdate);
        btnDelete = findViewById(R.id.btnDelete);
        gridWeights = findViewById(R.id.gridWeights);

        // Load data into grid
        adapter = new WeightAdapter(this, db.getAllWeightEntries());
        gridWeights.setAdapter(adapter);

        // Select an item
        gridWeights.setOnItemClickListener((parent, view, position, id) -> {
            selectedId = (int) id;

            // Use adapter's existing cursor instead of re-querying DB
            Cursor c = (Cursor) adapter.getItem(position);

            String date = c.getString(c.getColumnIndexOrThrow("date"));
            double weight = c.getDouble(c.getColumnIndexOrThrow("weight"));

            etDate.setText(date);
            etWeight.setText(String.valueOf(weight));

            Toast.makeText(this, "Selected ID: " + selectedId, Toast.LENGTH_SHORT).show();
        });

        // CREATE
        btnAdd.setOnClickListener(v -> {
            String date = etDate.getText().toString().trim();
            String weightStr = etWeight.getText().toString().trim();

            if (date.isEmpty() || weightStr.isEmpty()) {
                Toast.makeText(this, "Enter date and weight.", Toast.LENGTH_SHORT).show();
                return;
            }

            double weight;
            try {
                weight = Double.parseDouble(weightStr);
                if (weight <= 0) {
                    Toast.makeText(this, "Weight must be greater than 0.", Toast.LENGTH_SHORT).show();
                    return;
                }
            } catch (NumberFormatException e) {
                Toast.makeText(this, "Enter a valid number for weight.", Toast.LENGTH_SHORT).show();
                return;
            }

            if (db.addWeightEntry(date, weight)) {
                Toast.makeText(this, "Added!", Toast.LENGTH_SHORT).show();
                clearInputs();
                refreshGrid();
            } else {
                Toast.makeText(this, "Add failed. Weight must be between 50 and 600.", Toast.LENGTH_SHORT).show();
            }
        });

        // UPDATE
        btnUpdate.setOnClickListener(v -> {
            if (selectedId == -1) {
                Toast.makeText(this, "Tap an entry first to update.", Toast.LENGTH_SHORT).show();
                return;
            }

            String date = etDate.getText().toString().trim();
            String weightStr = etWeight.getText().toString().trim();

            if (date.isEmpty() || weightStr.isEmpty()) {
                Toast.makeText(this, "Enter date and weight.", Toast.LENGTH_SHORT).show();
                return;
            }

            double weight;
            try {
                weight = Double.parseDouble(weightStr);
                if (weight <= 0) {
                    Toast.makeText(this, "Weight must be greater than 0.", Toast.LENGTH_SHORT).show();
                    return;
                }
            } catch (NumberFormatException e) {
                Toast.makeText(this, "Enter a valid number for weight.", Toast.LENGTH_SHORT).show();
                return;
            }

            if (db.updateWeightEntry(selectedId, date, weight)) {
                Toast.makeText(this, "Updated!", Toast.LENGTH_SHORT).show();
                clearInputs();
                selectedId = -1;
                refreshGrid();
            } else {
                Toast.makeText(this, "Update failed.", Toast.LENGTH_SHORT).show();
            }
        });

        // DELETE
        btnDelete.setOnClickListener(v -> {
            if (selectedId == -1) {
                Toast.makeText(this, "Tap an entry first to delete.", Toast.LENGTH_SHORT).show();
                return;
            }

            if (db.deleteWeightEntry(selectedId)) {
                Toast.makeText(this, "Deleted!", Toast.LENGTH_SHORT).show();
                clearInputs();
                selectedId = -1;
                refreshGrid();
            } else {
                Toast.makeText(this, "Delete failed.", Toast.LENGTH_SHORT).show();
            }
        });

        // Optional: show average on initial load
        refreshGrid();
    }

    private void refreshGrid() {
        adapter.swapCursor(db.getAllWeightEntries());

        double avg = db.calculateAverageWeight();
        Toast.makeText(this, "Average weight: " + String.format("%.1f", avg), Toast.LENGTH_SHORT).show();
    }

    private void clearInputs() {
        etDate.setText("");
        etWeight.setText("");
    }
}