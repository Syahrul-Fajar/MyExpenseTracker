package com.C2C023113.myexpensetracker;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private ExpenseAdapter adapter;
    private List<Expense> expenseList;
    private TextView tvTotalExpense;
    private FloatingActionButton fabAdd;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Inisialisasi View
        tvTotalExpense = findViewById(R.id.tvTotalExpense);
        recyclerView = findViewById(R.id.recyclerView);
        fabAdd = findViewById(R.id.fabAdd);

        // Load Data dari SharedPreferences
        expenseList = PrefConfig.readListFromPref(this);

        // Setup RecyclerView
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ExpenseAdapter(expenseList);
        recyclerView.setAdapter(adapter);

        updateTotal(); // Hitung total awal

        // Tombol Tambah
        fabAdd.setOnClickListener(v -> showDialog(null, -1));

        // Listener untuk Edit dan Hapus
        adapter.setOnItemClickListener(new ExpenseAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(int position) {
                // Edit Data
                showDialog(expenseList.get(position), position);
            }

            @Override
            public void onDeleteClick(int position) {
                // Hapus Data
                deleteTransaction(position);
            }
        });
    }

    // Fungsi Menampilkan Dialog Input (Tambah/Edit)
    private void showDialog(Expense expenseToEdit, int position) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_add_expense, null);
        builder.setView(view);

        final EditText etName = view.findViewById(R.id.etName);
        final EditText etNominal = view.findViewById(R.id.etNominal);
        final EditText etCategory = view.findViewById(R.id.etCategory);
        final EditText etDate = view.findViewById(R.id.etDate);

        // Jika Edit, isi form dengan data lama
        if (expenseToEdit != null) {
            etName.setText(expenseToEdit.getName());
            etNominal.setText(String.valueOf(expenseToEdit.getNominal()));
            etCategory.setText(expenseToEdit.getCategory());
            etDate.setText(expenseToEdit.getDate());
        }

        builder.setPositiveButton(expenseToEdit == null ? "Tambah" : "Update", (dialog, which) -> {
            String name = etName.getText().toString();
            String nominalStr = etNominal.getText().toString();
            String category = etCategory.getText().toString();
            String date = etDate.getText().toString();

            if (name.isEmpty() || nominalStr.isEmpty()) {
                Toast.makeText(MainActivity.this, "Data tidak boleh kosong", Toast.LENGTH_SHORT).show();
                return;
            }

            double nominal = Double.parseDouble(nominalStr);

            if (expenseToEdit == null) {
                // Tambah Baru
                expenseList.add(new Expense(name, nominal, category, date));
            } else {
                // Update Existing
                expenseList.set(position, new Expense(name, nominal, category, date));
                adapter.notifyItemChanged(position);
            }

            // Simpan dan Update UI
            saveData();
        });

        builder.setNegativeButton("Batal", null);
        builder.create().show();
    }

    private void deleteTransaction(int position) {
        new AlertDialog.Builder(this)
                .setTitle("Hapus Transaksi")
                .setMessage("Yakin ingin menghapus data ini?")
                .setPositiveButton("Ya", (dialog, which) -> {
                    expenseList.remove(position);
                    adapter.notifyItemRemoved(position);
                    saveData();
                })
                .setNegativeButton("Tidak", null)
                .show();
    }

    private void saveData() {
        PrefConfig.writeListInPref(getApplicationContext(), expenseList);
        adapter.notifyDataSetChanged(); // Refresh list penuh jika perlu
        updateTotal();
    }

    // Hitung Total Pengeluaran (Soal 1.c)
    private void updateTotal() {
        double total = 0;
        for (Expense expense : expenseList) {
            total += expense.getNominal();
        }
        tvTotalExpense.setText("Total Pengeluaran: Rp " + total);
    }
}