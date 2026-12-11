package com.example.books;                              // package da app

import android.content.DialogInterface;                 // 10.3 clique nos botões do AlertDialog
import android.content.Intent;                          // 9.3 Intent com o resultado
import android.os.Bundle;
import android.view.Menu;                               // 6.2 menu_remover
import android.view.MenuItem;                           // 10.2 item clicado
import android.view.View;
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
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

public class DetalhesLivroActivity extends AppCompatActivity {

    public static final String ID_LIVRO = "ID_LIVRO";  // chave do id do livro (Ficha 5)


    // 9.3 Códigos das operações (usados no startActivityForResult e no resultado)


    private ActivityDetalhesLivroBinding binding;
    private Livro livro;                                // null = modo ADICIONAR; preenchido = modo EDITAR
    private String titulo, serie, autor, ano;            // valores lidos das caixas de texto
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
            livro = SingletonGestorLivros.getInstance(getApplicationContext()).getLivro(id);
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

    // 9.1 Lê as caixas de texto e diz se os dados são válidos
    private boolean isLivroValido() {
        titulo = binding.etTitulo.getText().toString();
        serie = binding.etSerie.getText().toString();
        autor = binding.etAutor.getText().toString();
        ano = binding.etAno.getText().toString();
        // pelo menos 3 letras em cada texto e o ano com exatamente 4 dígitos
        if (titulo.length() < 3 || serie.length() < 3 || autor.length() < 3 || ano.length() != 4)
            return false;                               // algum campo está mal
        return true;                                    // está tudo bem
    }

    // 9.1 Cria (livro == null) ou grava as alterações (livro != null)
    private void guardarLivro() {
        if (!isLivroValido()) {                         // ! = "não": se os dados NÃO forem válidos...
            Toast.makeText(this, "Dados Incorrectos", Toast.LENGTH_SHORT).show();
            return;                                     // ...pára aqui e não guarda nada
        }

        if (livro != null) {                            // EDITAR: muda o livro que já existe
            livro.setTitulo(titulo);
            livro.setSerie(serie);
            livro.setAutor(autor);
            livro.setAno(Integer.parseInt(ano));        // texto → número
            SingletonGestorLivros.getInstance(getApplicationContext()).editarLivroBD(livro);
        } else {                                        // CRIAR: livro novo (o id é automático, passo 7)
            livro = new Livro(0, R.drawable.logo_ulo, Integer.parseInt(ano), titulo, autor, serie);
            SingletonGestorLivros.getInstance(getApplicationContext()).adicionarLivro(livro);
        }

        setResult(RESULT_OK);                           // 9.3 avisa o fragmento que correu bem
        finish();                                       // fecha e volta à lista → chama o onActivityResult
    }

    // 6.2 + 10.1 O menu Remover só aparece no modo EDITAR
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        if (livro != null) {
            getMenuInflater().inflate(R.menu.menu_remover, menu);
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
            AlertDialog.Builder builder = new AlertDialog.Builder(this);
                builder.setTitle(R.string.dialog_remover_titulo);
                builder.setMessage(R.string.dialog_remover_msg);
                //builder.setIcon(android.R.drawable.ic_dialog_alert)       // ícone de aviso do Android
                builder.setPositiveButton("Sim", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int i) {
                        SingletonGestorLivros.getInstance(getApplicationContext()).removerLivroBD(livro.getId()); // remove
                        setResult(RESULT_OK);              // volta à lista com o resultado
                        finish();
                    }
                });
                builder.setNegativeButton("Não", null);     // null = só fecha a janela
                builder.show();
            }



    /*// 9.1 Adiciona (livro == null) ou grava as alterações (livro != null)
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
            setResult(RESULT_OK);
            finish();
        } else {                                        // EDITAR
            livro.setTitulo(titulo);
            livro.setSerie(serie);
            livro.setAutor(autor);
            livro.setAno(ano);
            SingletonGestorLivros.getInstance().editarLivro(livro);
            setResult(RESULT_OK);
            finish();
        }*/
}