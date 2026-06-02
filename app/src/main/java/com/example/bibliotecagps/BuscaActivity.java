package com.example.bibliotecagps;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class BuscaActivity extends AppCompatActivity {

    private EditText edtPesquisa;
    private RecyclerView recyclerResultados;
    private List<Livro> resultados = new ArrayList<>();
    private ResultadoAdapter resultadoAdapter;
    private OkHttpClient client = new OkHttpClient();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_busca);

        // ← Botão voltar adicionado aqui
        Button btnVoltar = findViewById(R.id.btnVoltar);
        btnVoltar.setOnClickListener(v -> finish());

        edtPesquisa = findViewById(R.id.edtPesquisa);
        recyclerResultados = findViewById(R.id.recyclerResultados);
        recyclerResultados.setLayoutManager(new LinearLayoutManager(this));

        resultadoAdapter = new ResultadoAdapter(resultados, livro -> {
            Intent intent = new Intent(this, CadastroActivity.class);
            intent.putExtra("titulo", livro.getTitulo());
            intent.putExtra("autor", livro.getAutor());
            intent.putExtra("ano", livro.getAnoPublicacao());
            intent.putExtra("editora", livro.getEditora());
            startActivity(intent);
        });
        recyclerResultados.setAdapter(resultadoAdapter);

        Button btnPesquisar = findViewById(R.id.btnPesquisar);
        btnPesquisar.setOnClickListener(v -> buscarLivros());
    }

    private void buscarLivros() {
        String query = edtPesquisa.getText().toString().trim();
        if (query.isEmpty()) {
            Toast.makeText(this, "Digite algo para pesquisar",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        String url = "https://openlibrary.org/search.json?q="
                + query.replace(" ", "+") + "&limit=20";

        Request request = new Request.Builder().url(url).build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(@NonNull Call call, @NonNull IOException e) {
                runOnUiThread(() ->
                        Toast.makeText(BuscaActivity.this,
                                "Erro de conexão", Toast.LENGTH_SHORT).show()
                );
            }

            @Override
            public void onResponse(@NonNull Call call, @NonNull Response response)
                    throws IOException {
                if (!response.isSuccessful()) return;

                String json = response.body().string();
                List<Livro> novosResultados = new ArrayList<>();

                try {
                    JSONObject jsonObject = new JSONObject(json);
                    JSONArray docs = jsonObject.getJSONArray("docs");

                    for (int i = 0; i < docs.length(); i++) {
                        JSONObject doc = docs.getJSONObject(i);

                        String titulo = doc.optString("title", "Sem título");

                        String autor = "Desconhecido";
                        if (doc.has("author_name")) {
                            JSONArray autores = doc.getJSONArray("author_name");
                            autor = autores.optString(0, "Desconhecido");
                        }

                        String ano = doc.optString("first_publish_year", "N/A");

                        String editora = "N/A";
                        if (doc.has("publisher")) {
                            JSONArray editoras = doc.getJSONArray("publisher");
                            editora = editoras.optString(0, "N/A");
                        }

                        Livro livro = new Livro();
                        livro.setTitulo(titulo);
                        livro.setAutor(autor);
                        livro.setAnoPublicacao(ano);
                        livro.setEditora(editora);
                        novosResultados.add(livro);
                    }

                } catch (Exception e) {
                    e.printStackTrace();
                }

                final List<Livro> listaFinal = novosResultados;
                runOnUiThread(() -> {
                    resultados.clear();
                    resultados.addAll(listaFinal);
                    resultadoAdapter.notifyDataSetChanged();

                    if (resultados.isEmpty()) {
                        Toast.makeText(BuscaActivity.this,
                                "Nenhum resultado encontrado",
                                Toast.LENGTH_SHORT).show();
                    }
                });
            }
        });
    }

    static class ResultadoAdapter extends RecyclerView.Adapter<ResultadoAdapter.VH> {

        interface OnSelectListener {
            void onSelect(Livro livro);
        }

        private final List<Livro> lista;
        private final OnSelectListener listener;

        ResultadoAdapter(List<Livro> lista, OnSelectListener listener) {
            this.lista = lista;
            this.listener = listener;
        }

        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_resultado, parent, false);
            return new VH(view);
        }

        @Override
        public void onBindViewHolder(@NonNull VH holder, int position) {
            Livro livro = lista.get(position);
            holder.txtTitulo.setText(livro.getTitulo());
            holder.txtAutor.setText("Autor: " + livro.getAutor());
            holder.txtAno.setText("Ano: " + livro.getAnoPublicacao()
                    + " | Editora: " + livro.getEditora());
            holder.itemView.setOnClickListener(v -> listener.onSelect(livro));
        }

        @Override
        public int getItemCount() {
            return lista.size();
        }

        static class VH extends RecyclerView.ViewHolder {
            TextView txtTitulo, txtAutor, txtAno;

            VH(@NonNull View v) {
                super(v);
                txtTitulo = v.findViewById(R.id.txtTituloResultado);
                txtAutor = v.findViewById(R.id.txtAutorResultado);
                txtAno = v.findViewById(R.id.txtAnoResultado);
            }
        }
    }
}