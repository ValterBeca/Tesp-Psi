package com.example.books;                              // package da app

import android.content.DialogInterface;                 // 10.3 clique nos botões do AlertDialog
import android.content.Intent;                          // 9.3 Intent com o resultado
import android.os.Bundle;
import android.view.Menu;                               // 6.2 menu_remover
import android.view.MenuItem;                           // 10.2 item clicado
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;              // 10.3 janela de confirmação
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.books.databinding.ActivityDetalhesLivroBinding;
import com.example.books.modelo.Livro;
import com.example.books.modelo.SingletonGestorLivros;

public class DetalhesLivroActivity extends AppCompatActivity {

    public static final String ID_LIVRO = "ID_LIVRO";  // chave do id do livro (Ficha 5)
    public static final String OPERACAO = "OPERACAO";  // 9.2 chave do resultado: o que foi feito

    // 9.3 Códigos das operações (usados no startActivityForResult e no resultado)
    public static final int ADICIONAR = 1;
    public static final int EDITAR = 2;
    public static final int REMOVER = 3;

    private ActivityDetalhesLivroBinding binding;
    private Livro livro;                                // null = modo ADICIONAR; preenchido = modo EDITAR

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityDetalhesLivroBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        int id = getIntent().getIntExtra(ID_LIVRO, -1); // -1 = não veio id
        if (id != -1) {                                 // MODO EDITAR
            livro = SingletonGestorLivros.getInstance().getLivro(id);
            if (livro == null) {                        // id inválido
                Toast.makeText(this, R.string.msg_livro_nao_encontrado, Toast.LENGTH_SHORT).show();
                finish();
                return;
            }
            carregarLivro(livro);
            binding.fabGuardar.setImageResource(R.drawable.ic_action_guardar);   // 9.1 ícone guardar
        } else {                                        // MODO ADICIONAR
            setTitle(R.string.titulo_adicionar);        // "Adicionar Livro"
            binding.ivCapa.setImageResource(R.drawable.logo_ulo); // capa por defeito para livros novos
            binding.fabGuardar.setImageResource(R.drawable.ic_action_adicionar); // 9.1 ícone +
        }

        binding.fabGuardar.setOnClickListener(v -> guardarLivro()); // 9.1 clique no botão
    }

    private void carregarLivro(Livro livro) {           // igual à Ficha 5
        setTitle(getString(R.string.titulo_detalhes, livro.getTitulo()));
        binding.ivCapa.setImageResource(livro.getCapa());
        binding.etTitulo.setText(livro.getTitulo());
        binding.etSerie.setText(livro.getSerie());
        binding.etAutor.setText(livro.getAutor());
        binding.etAno.setText(String.valueOf(livro.getAno()));
    }

    // 9.1 Adiciona (livro == null) ou grava as alterações (livro != null)
    private void guardarLivro() {
        String titulo = binding.etTitulo.getText().toString().trim(); // trim: tira espaços no início e no fim
        String serie = binding.etSerie.getText().toString().trim();
        String autor = binding.etAutor.getText().toString().trim();
        String anoTexto = binding.etAno.getText().toString().trim();

        // 9.1 Todos os campos têm de estar preenchidos
        if (titulo.isEmpty() || serie.isEmpty() || autor.isEmpty() || anoTexto.isEmpty()) {
            Toast.makeText(this, R.string.msg_preencher_campos, Toast.LENGTH_SHORT).show();
            return;                                     // pára aqui, não guarda nada
        }
        int ano = Integer.parseInt(anoTexto);           // texto → int (o inputType number só deixa escrever dígitos)

        if (livro == null) {                            // ADICIONAR
            Livro novo = new Livro(R.drawable.logo_ulo, ano, titulo, autor, serie); // id automático (passo 7)
            SingletonGestorLivros.getInstance().adicionarLivro(novo);
            terminar(ADICIONAR);
        } else {                                        // EDITAR
            livro.setTitulo(titulo);
            livro.setSerie(serie);
            livro.setAutor(autor);
            livro.setAno(ano);
            SingletonGestorLivros.getInstance().editarLivro(livro);
            terminar(EDITAR);
        }
    }

    // 9.3 Devolve o resultado ao fragmento e fecha este ecrã
    private void terminar(int operacao) {
        Intent resultado = new Intent();
        resultado.putExtra(OPERACAO, operacao);         // diz ao fragmento o que foi feito
        setResult(RESULT_OK, resultado);                // RESULT_OK = correu bem
        finish();                                       // fecha e volta à lista → chama o onActivityResult
    }

    // 6.2 + 10.1 O menu Remover só aparece no modo EDITAR
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        if (livro != null) {
            getMenuInflater().inflate(R.menu.menu_remover, menu);
            return true;
        }
        return super.onCreateOptionsMenu(menu);
    }

    // 10.2 Qual item do menu foi clicado
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.itemRemover) {
            dialogRemover();                            // 10.3 pede confirmação primeiro
            return true;
        }
        return super.onOptionsItemSelected(item);       // ex.: a seta ← continua a funcionar
    }

    // 10.3 AlertDialog: "Tem a certeza?"
    private void dialogRemover() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_remover_titulo)
                .setMessage(R.string.dialog_remover_msg)
                .setIcon(android.R.drawable.ic_dialog_alert)       // ícone de aviso do Android
                .setPositiveButton(android.R.string.yes, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        SingletonGestorLivros.getInstance().removerLivro(livro.getId()); // remove
                        terminar(REMOVER);              // volta à lista com o resultado
                    }
                })
                .setNegativeButton(android.R.string.no, null)     // null = só fecha a janela
                .show();
    }
}