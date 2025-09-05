package com.example.hobbycat;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.hobbycat.adapters.HobbyAdapter;
import com.example.hobbycat.db.DatabaseHelper;
import com.example.hobbycat.models.Hobby;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity implements HobbyAdapter.OnHobbyClickListener {
    private DatabaseHelper dbHelper;
    private HobbyAdapter adapter;
    private List<Hobby> hobbies = new ArrayList<>();
    private final String[] nivelesDificultad = {"Fácil", "Medio", "Difícil"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        dbHelper = new DatabaseHelper(this);
        setupRecyclerView();
        setupFAB();
        cargarHobbies();
    }

    private void setupRecyclerView() {
        RecyclerView recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new HobbyAdapter(hobbies, this);
        recyclerView.setAdapter(adapter);
    }

    private void setupFAB() {
        FloatingActionButton fab = findViewById(R.id.fabAdd);
        fab.setOnClickListener(v -> mostrarDialogoAgregarHobby());
    }

    private void cargarHobbies() {
        hobbies.clear();
        hobbies.addAll(dbHelper.getAllHobbies());
        adapter.notifyDataSetChanged();
    }

    private void mostrarDialogoAgregarHobby() {
        mostrarDialogoHobby(null);
    }

    private void mostrarDialogoHobby(Hobby hobby) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        LayoutInflater inflater = getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.activity_hobby_form, null);

        EditText etNombre = dialogView.findViewById(R.id.etNombre);
        Spinner spinnerDificultad = dialogView.findViewById(R.id.spinnerDificultad);

        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, nivelesDificultad);
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerDificultad.setAdapter(spinnerAdapter);

        if (hobby != null) {
            etNombre.setText(hobby.getNombre());
            for (int i = 0; i < nivelesDificultad.length; i++) {
                if (nivelesDificultad[i].equals(hobby.getDificultad())) {
                    spinnerDificultad.setSelection(i);
                    break;
                }
            }
        }

        builder.setView(dialogView)
                .setTitle(hobby == null ? "Agregar Hobby" : "Editar Hobby")
                .setPositiveButton("Guardar", (dialog, which) -> {
                    String nombre = etNombre.getText().toString().trim();
                    String dificultad = spinnerDificultad.getSelectedItem().toString();

                    if (nombre.isEmpty()) {
                        Toast.makeText(MainActivity.this, "El nombre no puede estar vacío", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (hobby == null) {
                        // Agregar nuevo hobby
                        Hobby nuevoHobby = new Hobby(nombre, dificultad);
                        dbHelper.insertHobby(nuevoHobby);
                    } else {
                        // Actualizar hobby existente
                        hobby.setNombre(nombre);
                        hobby.setDificultad(dificultad);
                        dbHelper.updateHobby(hobby);
                    }
                    cargarHobbies();
                })
                .setNegativeButton("Cancelar", null);

        AlertDialog dialog = builder.create();
        dialog.show();
    }

    @Override
    public void onEditClick(Hobby hobby) {
        mostrarDialogoHobby(hobby);
    }

    @Override
    public void onDeleteClick(Hobby hobby) {
        new AlertDialog.Builder(this)
                .setTitle("Eliminar Hobby")
                .setMessage("¿Estás seguro de que quieres eliminar este hobby?")
                .setPositiveButton("Sí", (dialog, which) -> {
                    dbHelper.deleteHobby(hobby.getId());
                    cargarHobbies();
                })
                .setNegativeButton("No", null)
                .show();
    }
}