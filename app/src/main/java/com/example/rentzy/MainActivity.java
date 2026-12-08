package com.example.rentzy;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.snackbar.Snackbar;

import java.util.Calendar;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "MainActivity";

    public static final String EXTRA_NAMA = "com.example.rentzy.EXTRA_NAMA";
    public static final String EXTRA_HP = "com.example.rentzy.EXTRA_HP";
    public static final String EXTRA_MOBIL = "com.example.rentzy.EXTRA_MOBIL";
    public static final String EXTRA_HARI = "com.example.rentzy.EXTRA_HARI";
    public static final String EXTRA_TAMBAHAN = "com.example.rentzy.EXTRA_TAMBAHAN";
    public static final String EXTRA_PENGAMBILAN = "com.example.rentzy.EXTRA_PENGAMBILAN";
    public static final String EXTRA_TGL_MULAI = "com.example.rentzy.EXTRA_TGL_MULAI";
    public static final String EXTRA_TGL_SELESAI = "com.example.rentzy.EXTRA_TGL_SELESAI";
    public static final String EXTRA_TOTAL = "com.example.rentzy.EXTRA_TOTAL";
    public static final String EXTRA_KODE = "com.example.rentzy.EXTRA_KODE";

    private static final String STATE_HARI = "state_hari";
    private static final String STATE_TGL_MULAI = "state_tgl_mulai";

    private static final int HARI_MIN = 1;
    private static final int HARI_MAX = 14;

    private EditText etNama, etHp;
    private RadioGroup rgMobil;
    private TextView tvHari, tvTanggal, tvTanggalSelesai, tvTotal;
    private CheckBox cbSopir, cbBbm;
    private Spinner spPengambilan;

    private int hari = HARI_MIN;
    private Calendar tglMulai = null;

    private final ActivityResultLauncher<Intent> ringkasanLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    String kode = result.getData().getStringExtra(EXTRA_KODE);
                    Log.d(TAG, "Booking berhasil: " + kode);
                    Snackbar.make(findViewById(R.id.main),
                                    getString(R.string.pesan_berhasil, kode), Snackbar.LENGTH_LONG)
                            .setAction(R.string.lihat_rekap, v -> bukaRekap())
                            .show();
                    resetForm();
                } else {
                    Toast.makeText(this, R.string.pesan_dibatalkan, Toast.LENGTH_SHORT).show();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets bars = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });
        Log.d(TAG, "onCreate");

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        etNama = findViewById(R.id.et_nama);
        etHp = findViewById(R.id.et_hp);
        rgMobil = findViewById(R.id.rg_mobil);
        tvHari = findViewById(R.id.tv_hari);
        cbSopir = findViewById(R.id.cb_sopir);
        cbBbm = findViewById(R.id.cb_bbm);
        spPengambilan = findViewById(R.id.sp_pengambilan);
        tvTanggal = findViewById(R.id.tv_tanggal);
        tvTanggalSelesai = findViewById(R.id.tv_tanggal_selesai);
        tvTotal = findViewById(R.id.tv_total);

        ImageView ivLogo = findViewById(R.id.iv_logo);
        ivLogo.setOnClickListener(v ->
                Toast.makeText(this, R.string.sapaan, Toast.LENGTH_SHORT).show());

        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this, R.array.metode_pengambilan, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spPengambilan.setAdapter(adapter);

        // data dikembalikan setelah layar diputar
        if (savedInstanceState != null) {
            hari = savedInstanceState.getInt(STATE_HARI, HARI_MIN);
            long millis = savedInstanceState.getLong(STATE_TGL_MULAI, -1);
            if (millis > 0) {
                tglMulai = Calendar.getInstance();
                tglMulai.setTimeInMillis(millis);
            }
        }
        tvHari.setText(String.valueOf(hari));
        updateTanggal();

        rgMobil.setOnCheckedChangeListener((group, checkedId) -> updateTotal());
        cbSopir.setOnCheckedChangeListener((buttonView, isChecked) -> updateTotal());
        cbBbm.setOnCheckedChangeListener((buttonView, isChecked) -> updateTotal());
        spPengambilan.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                updateTotal();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        findViewById(R.id.btn_tanggal).setOnClickListener(v -> tampilkanDatePicker());
        findViewById(R.id.btn_ringkasan).setOnClickListener(v -> bukaRingkasan());

        updateTotal();
    }

    public void tambahHari(View view) {
        if (hari < HARI_MAX) {
            hari++;
        } else {
            Toast.makeText(this, R.string.hari_max, Toast.LENGTH_SHORT).show();
        }
        tvHari.setText(String.valueOf(hari));
        updateTanggal();
        updateTotal();
    }

    public void kurangHari(View view) {
        if (hari > HARI_MIN) {
            hari--;
        } else {
            Toast.makeText(this, R.string.hari_min, Toast.LENGTH_SHORT).show();
        }
        tvHari.setText(String.valueOf(hari));
        updateTanggal();
        updateTotal();
    }

    private int getMobil() {
        int checkedId = rgMobil.getCheckedRadioButtonId();
        if (checkedId == R.id.rb_avanza) {
            return HargaCalculator.MOBIL_AVANZA;
        } else if (checkedId == R.id.rb_innova) {
            return HargaCalculator.MOBIL_INNOVA;
        }
        return HargaCalculator.MOBIL_AGYA;
    }

    private boolean isDiantar() {
        return spPengambilan.getSelectedItemPosition() == 1;
    }

    private int hitungTotal() {
        return HargaCalculator.hitungTotal(getMobil(), hari,
                cbSopir.isChecked(), cbBbm.isChecked(), isDiantar());
    }

    private void updateTotal() {
        int total = hitungTotal();
        tvTotal.setText(getString(R.string.estimasi_total, HargaCalculator.formatRupiah(total)));
        Log.d(TAG, "updateTotal: hari=" + hari + ", total=" + total);
    }

    // tanggal selesai = tanggal mulai + lama sewa
    private void updateTanggal() {
        if (tglMulai == null) {
            tvTanggal.setText(R.string.tanggal_belum);
            tvTanggalSelesai.setText(R.string.tanggal_selesai_belum);
            return;
        }
        Calendar tglSelesai = TanggalSewa.hitungTanggalSelesai(tglMulai, hari);
        tvTanggal.setText(TanggalSewa.format(tglMulai));
        tvTanggalSelesai.setText(getString(R.string.tanggal_selesai, TanggalSewa.format(tglSelesai)));
    }

    private void tampilkanDatePicker() {
        Calendar awal = (tglMulai != null) ? tglMulai : Calendar.getInstance();
        DatePickerDialog dialog = new DatePickerDialog(this,
                (view, year, month, dayOfMonth) -> {
                    tglMulai = Calendar.getInstance();
                    tglMulai.clear();
                    tglMulai.set(year, month, dayOfMonth);
                    updateTanggal();
                },
                awal.get(Calendar.YEAR), awal.get(Calendar.MONTH), awal.get(Calendar.DAY_OF_MONTH));
        dialog.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);
        dialog.show();
    }

    private void bukaRingkasan() {
        String nama = etNama.getText().toString().trim();
        String hp = etHp.getText().toString().trim();

        if (TextUtils.isEmpty(nama)) {
            etNama.setError(getString(R.string.error_nama));
            etNama.requestFocus();
            return;
        }
        if (hp.length() < 10) {
            etHp.setError(getString(R.string.error_hp));
            etHp.requestFocus();
            return;
        }
        if (tglMulai == null) {
            Toast.makeText(this, R.string.error_tanggal, Toast.LENGTH_SHORT).show();
            return;
        }

        String tambahan;
        if (cbSopir.isChecked() && cbBbm.isChecked()) {
            tambahan = getString(R.string.sopir) + ", " + getString(R.string.bbm);
        } else if (cbSopir.isChecked()) {
            tambahan = getString(R.string.sopir);
        } else if (cbBbm.isChecked()) {
            tambahan = getString(R.string.bbm);
        } else {
            tambahan = getString(R.string.tanpa_tambahan);
        }

        RadioButton rbTerpilih = findViewById(rgMobil.getCheckedRadioButtonId());
        String namaMobil = rbTerpilih.getText().toString().split(" \\(")[0];
        Calendar tglSelesai = TanggalSewa.hitungTanggalSelesai(tglMulai, hari);

        Intent intent = new Intent(this, RingkasanActivity.class);
        intent.putExtra(EXTRA_NAMA, nama);
        intent.putExtra(EXTRA_HP, hp);
        intent.putExtra(EXTRA_MOBIL, namaMobil);
        intent.putExtra(EXTRA_HARI, hari);
        intent.putExtra(EXTRA_TAMBAHAN, tambahan);
        intent.putExtra(EXTRA_PENGAMBILAN, spPengambilan.getSelectedItem().toString());
        intent.putExtra(EXTRA_TGL_MULAI, TanggalSewa.format(tglMulai));
        intent.putExtra(EXTRA_TGL_SELESAI, TanggalSewa.format(tglSelesai));
        intent.putExtra(EXTRA_TOTAL, hitungTotal());

        Log.d(TAG, "Buka ringkasan: " + nama);
        ringkasanLauncher.launch(intent);
    }

    private void bukaRekap() {
        startActivity(new Intent(this, RekapActivity.class));
    }

    private void resetForm() {
        etNama.setText("");
        etNama.setError(null);
        etHp.setText("");
        etHp.setError(null);
        rgMobil.check(R.id.rb_agya);
        cbSopir.setChecked(false);
        cbBbm.setChecked(false);
        spPengambilan.setSelection(0);
        hari = HARI_MIN;
        tvHari.setText(String.valueOf(hari));
        tglMulai = null;
        updateTanggal();
        updateTotal();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_rekap) {
            bukaRekap();
            return true;
        } else if (id == R.id.action_reset) {
            new AlertDialog.Builder(this)
                    .setTitle(R.string.reset_judul)
                    .setMessage(R.string.reset_pesan)
                    .setPositiveButton(R.string.ya, (dialog, which) -> resetForm())
                    .setNegativeButton(R.string.batal, null)
                    .show();
            return true;
        } else if (id == R.id.action_tentang) {
            new AlertDialog.Builder(this)
                    .setTitle(R.string.tentang_judul)
                    .setMessage(R.string.tentang_pesan)
                    .setPositiveButton(R.string.ok, null)
                    .show();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(STATE_HARI, hari);
        outState.putLong(STATE_TGL_MULAI, tglMulai != null ? tglMulai.getTimeInMillis() : -1);
        Log.d(TAG, "onSaveInstanceState");
    }

    @Override
    protected void onStart() {
        super.onStart();
        Log.d(TAG, "onStart");
    }

    @Override
    protected void onResume() {
        super.onResume();
        Log.d(TAG, "onResume");
    }

    @Override
    protected void onPause() {
        super.onPause();
        Log.d(TAG, "onPause");
    }

    @Override
    protected void onStop() {
        super.onStop();
        Log.d(TAG, "onStop");
    }

    @Override
    protected void onRestart() {
        super.onRestart();
        Log.d(TAG, "onRestart");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "onDestroy");
    }
}
