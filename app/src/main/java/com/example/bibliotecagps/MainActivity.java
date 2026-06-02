package com.example.bibliotecagps;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private RecyclerView recyclerLivros;
    private LivroAdapter adapter;
    private List<Livro> listaLivros = new ArrayList<>();
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = FirebaseFirestore.getInstance();

        recyclerLivros = findViewById(R.id.recyclerLivros);
        recyclerLivros.setLayoutManager(new LinearLayoutManager(this));

        adapter = new LivroAdapter(listaLivros);
        recyclerLivros.setAdapter(adapter);

        // Botão para ir à tela de busca
        findViewById(R.id.btnBuscarLivro).setOnClickListener(v -> {
            startActivity(new Intent(this, BuscaActivity.class));
        });

        // Clique curto - editar livro
        adapter.setOnItemClickListener(livro -> {
            Intent intent = new Intent(this, CadastroActivity.class);
            intent.putExtra("livroId", livro.getId());
            intent.putExtra("titulo", livro.getTitulo());
            intent.putExtra("autor", livro.getAutor());
            intent.putExtra("ano", livro.getAnoPublicacao());
            intent.putExtra("editora", livro.getEditora());
            intent.putExtra("status", livro.getStatus());
            intent.putExtra("situacao", livro.getSituacao());
            intent.putExtra("observacao", livro.getObservacao());
            intent.putExtra("latitude", livro.getLatitude());
            intent.putExtra("longitude", livro.getLongitude());
            startActivity(intent);
        });

        // Clique longo - excluir livro
        adapter.setOnItemLongClickListener(livro -> {
            new AlertDialog.Builder(this)
                    .setTitle("Excluir livro")
                    .setMessage("Deseja excluir \"" + livro.getTitulo() + "\"?")
                    .setPositiveButton("Excluir", (dialog, which) -> {
                        db.collection("livros").document(livro.getId())
                                .delete()
                                .addOnSuccessListener(a -> {
                                    Toast.makeText(this, "Livro excluído!", Toast.LENGTH_SHORT).show();
                                    carregarLivros();
                                });
                    })
                    .setNegativeButton("Cancelar", null)
                    .show();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Recarrega a lista sempre que voltar para esta tela
        carregarLivros();
    }

    private void carregarLivros() {
        db.collection("livros")
                .get()
                .addOnSuccessListener(query -> {
                    listaLivros.clear();
                    for (QueryDocumentSnapshot doc : query) {
                        Livro livro = doc.toObject(Livro.class);
                        livro.setId(doc.getId());
                        listaLivros.add(livro);
                    }
                    adapter.notifyDataSetChanged();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Erro ao carregar livros", Toast.LENGTH_SHORT).show()
                );
    }
}