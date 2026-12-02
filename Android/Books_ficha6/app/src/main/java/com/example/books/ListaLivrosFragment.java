package com.example.books;                              // package da app

import android.app.Activity;
import android.content.Intent;                          // 8.2 abrir a DetalhesLivroActivity
import android.os.Bundle;                               // estado do fragmento
import android.view.LayoutInflater;                     // "insufla" o XML
import android.view.View;                               // View devolvida pelo onCreateView
import android.view.ViewGroup;                          // contentor do fragmento
import android.widget.Toast;                            // 6.4 Toast com o título

import androidx.fragment.app.Fragment;                  // classe base dos fragmentos
import androidx.recyclerview.widget.LinearLayoutManager; // 6.2 linhas umas por baixo das outras

import com.example.books.adaptadores.ListaRecyclerAdaptador; // adaptador da lista
import com.example.books.adaptadores.OnLivroClickListener;   // interface do clique
import com.example.books.databinding.FragmentListaLivrosBinding; // gerada a partir de fragment_lista_livros.xml
import com.example.books.modelo.Livro;                  // classe Livro
import com.example.books.modelo.SingletonGestorLivros;  // Singleton

import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.widget.SearchView;       // tem de ser android.widget, igual ao menu_pesquisa.xml
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.ArrayList;                             // lista de livros

// 6.3 "implements OnLivroClickListener": o fragmento é o listener dos cliques
public class ListaLivrosFragment extends Fragment implements OnLivroClickListener {
    private static final int CRIAR = 10;   // código do pedido: criar livro novo (FAB +)
    private static final int EDITAR = 20;  // código do pedido: editar/remover um livro (clique na lista)

    private FragmentListaLivrosBinding binding;         // acesso às Views sem findViewById

    private ListaRecyclerAdaptador adaptador;   // atributo: o filtrarLivros precisa dele
    private SearchView searchView;              // 5.3 caixa de pesquisa

    public ListaLivrosFragment() {
        // Construtor vazio obrigatório
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentListaLivrosBinding.inflate(inflater, container, false); // cria o binding
        setHasOptionsMenu(true);                // 5.1 este fragmento tem menu (lupa) na Toolbar

        ArrayList<Livro> livros = SingletonGestorLivros.getInstance().getLivros(); // os 10 livros
        adaptador = new ListaRecyclerAdaptador(livros, this); // 6.1 "this" = este fragmento é o listener

        // 6.2 Sem LayoutManager a lista NÃO aparece
        binding.rvLivros.setLayoutManager(new LinearLayoutManager(requireContext())); // lista vertical
        binding.rvLivros.setAdapter(adaptador);         // liga o adaptador à RecyclerView

        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState){
        super.onViewCreated(view, savedInstanceState);

        binding.fabLista.setOnClickListener(new View.OnClickListener(){
            @Override
            public void onClick(View v){
                Intent intent = new Intent(requireContext(), DetalhesLivroActivity.class); //Sem id = adicionar
                startActivityForResult(intent, DetalhesLivroActivity.ADICIONAR); //9.3 (antes: startActivity
            }
        });
    }

    // 5.2 Mostra o menu_pesquisa.xml na Toolbar
    @Override
    public void onCreateOptionsMenu(@NonNull Menu menu, @NonNull MenuInflater inflater) {
        inflater.inflate(R.menu.menu_pesquisa, menu);   // cria a lupa
        MenuItem itemPesquisa = menu.findItem(R.id.itemPesquisa);
        searchView = (SearchView) itemPesquisa.getActionView(); // 5.3 a caixa de pesquisa do item

    // 5.4 Pesquisa em runtime: reage a cada letra escrita
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
        @Override
        public boolean onQueryTextSubmit(String query) {
            return false;                           // Enter: não faz nada de especial
        }

        @Override
        public boolean onQueryTextChange(String newText) {
            filtrarLivros(newText);                 // 5.5 filtra a cada letra
            return true;
        }
    });
        super.onCreateOptionsMenu(menu, inflater);
}

        // 5.5 Mostra só os livros cujo título contém o texto (sem diferenciar maiúsculas)
        private void filtrarLivros(String texto) {
            ArrayList<Livro> filtrados = new ArrayList<>();
            for (Livro livro : SingletonGestorLivros.getInstance().getLivros()) {
                if (livro.getTitulo().toLowerCase().contains(texto.toLowerCase())) {
                    filtrados.add(livro);                   // o título tem o texto: entra na lista
                }
            }
            adaptador.atualizarLista(filtrados);            // a RecyclerView passa a mostrar só estes
        }

    // Clique num livro → abre os detalhes desse livro (modo editar)
    @Override
    public void onLivroClick(Livro livro) {
        Intent intent = new Intent(requireContext(), DetalhesLivroActivity.class);
        intent.putExtra(DetalhesLivroActivity.ID_LIVRO, livro.getId()); // com id = editar
        startActivity(intent);//startActivityForResult(intent, DetalhesLivroActivity.EDITAR); // 9.3 (antes: startActivity)
    }

    // 6.3 Chamado pelo adaptador quando se clica num livro

    //@Override
    //public void onLivroClick(Livro livro) {
        // 6.4 Primeiro a ficha pede só um Toast com o título:
        //Toast.makeText(requireContext(), livro.getTitulo(), Toast.LENGTH_SHORT).show();

        // 8.2 Depois (passo 8) abre os detalhes. Escreve estas 3 linhas só quando fizeres o passo 8:
        //Intent intent = new Intent(requireContext(), DetalhesLivroActivity.class); // Intent explícito
        //intent.putExtra(DetalhesLivroActivity.ID_LIVRO, livro.getId()); // 8.2.2 passa só o ID
        //startActivity(intent);


    // 9.3 Chamado quando a DetalhesLivroActivity fecha com setResult(...)
    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == Activity.RESULT_OK && data != null) {   // só se a operação correu bem
            adaptador.atualizarLista(SingletonGestorLivros.getInstance().getLivros()); // 9.2 atualiza a lista

            int operacao = data.getIntExtra(DetalhesLivroActivity.OPERACAO, 0); // o que foi feito
            if (operacao == DetalhesLivroActivity.ADICIONAR) {
                Toast.makeText(requireContext(), R.string.msg_livro_adicionado, Toast.LENGTH_SHORT).show();
            } else if (operacao == DetalhesLivroActivity.EDITAR) {
                Toast.makeText(requireContext(), R.string.msg_livro_editado, Toast.LENGTH_SHORT).show();
            } else if (operacao == DetalhesLivroActivity.REMOVER) {
                Toast.makeText(requireContext(), R.string.msg_livro_removido, Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;                                 // liberta a memória (regra da Google para binding em fragmentos)
    }
}