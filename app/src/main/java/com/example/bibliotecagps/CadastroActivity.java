package com.example.bibliotecagps;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.firebase.firestore.FirebaseFirestore;

public class CadastroActivity extends AppCompatActivity {

    private TextView txtTitulo, txtAutor, txtAno, txtLatitude, txtLongitude;
    private Spinner spinnerSituacao, spinnerStatus;
    private EditText edtObservacao;

    private double latitude = 0.0, longitude = 0.0;
    private FirebaseFirestore db;
    private FusedLocationProviderClient fusedLocationClient;

    private String livroId = null;
    private String titulo, autor, ano, editora;

    // Opções dos spinners declaradas aqui para reutilizar
    private final String[] opcoesSituacao = {
            "Biblioteca", "Livraria", "Aula",
            "Indicação", "Leitura em Casa", "Viagem", "Outro"
    };
    private final String[] opcoesStatus = {
            "Quero ler", "Lendo", "Concluído"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cadastro);

        // Seta de voltar na ActionBar
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Cadastrar Livro");
        }

        db = FirebaseFirestore.getInstance();
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        // Vincular views
        txtTitulo = findViewById(R.id.txtTituloCadastro);
        txtAutor = findViewById(R.id.txtAutorCadastro);
        txtAno = findViewById(R.id.txtAnoCadastro);
        txtLatitude = findViewById(R.id.txtLatitude);
        txtLongitude = findViewById(R.id.txtLongitude);
        spinnerSituacao = findViewById(R.id.spinnerSituacao);
        spinnerStatus = findViewById(R.id.spinnerStatus);
        edtObservacao = findViewById(R.id.edtObservacao);

        // Configura os Spinners
        spinnerSituacao.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, opcoesSituacao));
        spinnerStatus.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, opcoesStatus));

        // Recebe dados do Intent
        Bundle extras = getIntent().getExtras();
        if (extras != null) {
            livroId = extras.getString("livroId");
            titulo  = extras.getString("titulo", "");
            autor   = extras.getString("autor", "");
            ano     = extras.getString("ano", "");
            editora = extras.getString("editora", "");

            txtTitulo.setText(titulo);
            txtAutor.setText("Autor: " + autor);
            txtAno.setText("Ano: " + ano + " | Editora: " + editora);

            // Se for edição, preenche os campos salvos
            if (livroId != null) {
                latitude  = extras.getDouble("latitude", 0.0);
                longitude = extras.getDouble("longitude", 0.0);
                txtLatitude.setText("Latitude: " + latitude);
                txtLongitude.setText("Longitude: " + longitude);
                edtObservacao.setText(extras.getString("observacao", ""));
                selecionarSpinner(spinnerSituacao,
                        extras.getString("situacao", ""));
                selecionarSpinner(spinnerStatus,
                        extras.getString("status", ""));
            }
        }

        // Obtém localização GPS apenas no cadastro novo
        if (livroId == null) {
            obterLocalizacao();
        }

        Button btnSalvar = findViewById(R.id.btnSalvarLivro);
        btnSalvar.setOnClickListener(v -> salvarLivro());
    }

    // Seta de voltar
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    // Seleciona o item correto no Spinner
    private void selecionarSpinner(Spinner spinner, String valor) {
        for (int i = 0; i < spinner.getCount(); i++) {
            if (spinner.getItemAtPosition(i).toString().equals(valor)) {
                spinner.setSelection(i);
                break;
            }
        }
    }

    private void obterLocalizacao() {
        if (ContextCompat.checkSelfPermission(this,
                Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, 200);
            return;
        }

        fusedLocationClient.getLastLocation().addOnSuccessListener(location -> {
            if (location != null) {
                latitude = location.getLatitude();
                longitude = location.getLongitude();
                txtLatitude.setText("Latitude: " + latitude);
                txtLongitude.setText("Longitude: " + longitude);
            } else {
                txtLatitude.setText("Latitude: não disponível");
                txtLongitude.setText("Longitude: não disponível");
                Toast.makeText(this,
                        "GPS indisponível. Verifique se o GPS está ativado.",
                        Toast.LENGTH_LONG).show();
            }
        });
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 200) {
            if (grantResults.length > 0
                    && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                obterLocalizacao();
            } else {
                Toast.makeText(this,
                        "Permissão negada. Livro salvo sem coordenadas.",
                        Toast.LENGTH_LONG).show();
                txtLatitude.setText("Latitude: 0.0");
                txtLongitude.setText("Longitude: 0.0");
            }
        }
    }

    private void salvarLivro() {
        String situacao = spinnerSituacao.getSelectedItem().toString();
        String status   = spinnerStatus.getSelectedItem().toString();
        String obs      = edtObservacao.getText().toString().trim();

        // Validação básica
        if (titulo == null || titulo.isEmpty()) {
            Toast.makeText(this, "Título inválido", Toast.LENGTH_SHORT).show();
            return;
        }

        Livro livro = new Livro(titulo, autor, ano, editora,
                situacao, status, obs, latitude, longitude);

        if (livroId == null) {
            // Novo cadastro
            db.collection("livros")
                    .add(livro)
                    .addOnSuccessListener(doc -> {
                        Toast.makeText(this, "Livro salvo com sucesso!",
                                Toast.LENGTH_SHORT).show();
                        finish();
                    })
                    .addOnFailureListener(e ->
                            Toast.makeText(this,
                                    "Erro ao salvar: " + e.getMessage(),
                                    Toast.LENGTH_LONG).show()
                    );
        } else {
            // Atualização
            db.collection("livros").document(livroId)
                    .set(livro)
                    .addOnSuccessListener(a -> {
                        Toast.makeText(this, "Livro atualizado!",
                                Toast.LENGTH_SHORT).show();
                        finish();
                    })
                    .addOnFailureListener(e ->
                            Toast.makeText(this,
                                    "Erro ao atualizar: " + e.getMessage(),
                                    Toast.LENGTH_LONG).show()
                    );
        }
    }
}