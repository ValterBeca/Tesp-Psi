package com.example.books;                              // package da app

import android.content.Intent;
import android.app.Activity;     // Activity.RESULT_OK
import android.widget.Toast;     // mensagem no fim
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;  // 9.1 itens em grelha

import com.example.books.adaptadores.GrelhaRecyclerAdaptador;
import com.example.books.adaptadores.OnLivroClickListener;
import com.example.books.databinding.FragmentGrelhaLivrosBinding;
import com.example.books.modelo.Livro;
import com.example.books.modelo.SingletonGestorLivros;

import java.util.ArrayList;

public class GrelhaLivrosFragment extends Fragment implements OnLivroClickListener {
    private static final int ADICIONAR = 10;   // código do pedido: criar livro novo (FAB +)
    private static final int EDITAR = 20;  // código do pedido: editar/remover um livro (clique na lista)

    private static final int NUM_COLUNAS = 2;           // nº de colunas da grelha

    private FragmentGrelhaLivrosBinding binding;
    private GrelhaRecyclerAdaptador adaptador;   // atributo: o onActivityResult precisa dele

    public GrelhaLivrosFragment() {
        // Construtor vazio obrigatório
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentGrelhaLivrosBinding.inflate(inflater, container, false);

        ArrayList<Livro> livros = SingletonGestorLivros.getInstance(getContext()).getLivrosBD();
        adaptador = new GrelhaRecyclerAdaptador(livros, this);

        // 9.1 GridLayoutManager em vez de LinearLayoutManager: 2 capas por linha
        binding.rvGrelha.setLayoutManager(new GridLayoutManager(requireContext(), NUM_COLUNAS));
        binding.rvGrelha.setAdapter(adaptador);

        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState){
        // 12.1 Ao puxar a lista para baixo: volta a carregar os livros do Singleton
        binding.swipeRefresh.setOnRefreshListener(() -> {
            adaptador.atualizarLista(SingletonGestorLivros.getInstance(getContext()).getLivrosBD());
            binding.swipeRefresh.setRefreshing(false);  // esconde a rodinha de carregamento
        });

        binding.fabGrelha.setOnClickListener(new View.OnClickListener(){
            @Override
            public void onClick(View v){
                Intent intent = new Intent(requireContext(), DetalhesLivroActivity.class); //Sem id = adicionar
                startActivityForResult(intent, ADICIONAR);
            }
        });
    }

    @Override
    public void onLivroClick(Livro livro) {             // igual à lista: abre os detalhes
        Intent intent = new Intent(requireContext(), DetalhesLivroActivity.class);
        intent.putExtra(DetalhesLivroActivity.ID_LIVRO, livro.getId());
        startActivityForResult(intent, EDITAR);
    }

    // 9.3 Volta a este métod-o quando a DetalhesLivroActivity faz finish()
    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        if (requestCode == ADICIONAR || requestCode == EDITAR) {   // é uma resposta a um pedido nosso?
            if (resultCode == Activity.RESULT_OK) {            // correu bem?
                ArrayList<Livro> livros = SingletonGestorLivros.getInstance(getContext()).getLivrosBD(); // lista atualizada
                adaptador.atualizarLista(livros);              // atualiza a grelha
                Toast.makeText(getContext(), "Livro Modificado com Sucesso", Toast.LENGTH_SHORT).show();
            }
        }
        super.onActivityResult(requestCode, resultCode, data);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}