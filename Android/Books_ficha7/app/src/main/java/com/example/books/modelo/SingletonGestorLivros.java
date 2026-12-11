package com.example.books.modelo;                       // mesmo package que a classe Livro

import android.content.Context;

import com.example.books.R;                             // para usar R.drawable (as imagens das capas)

import java.util.ArrayList;                             // ArrayList: lista que cresce conforme se adicionam elementos

public class SingletonGestorLivros {

    private static SingletonGestorLivros instance = null; // a ÚNICA instância; começa a null (ainda não foi criada)

    private ArrayList<Livro> livros;                    // 6.2 lista de livros gerida pelo Singleton
    private LivroBDHelper livrosBD = null;

    // 6.1 Métod-o de acesso: synchronized = thread-safe (só uma thread de cada vez entra aqui)
    public static synchronized SingletonGestorLivros getInstance(Context context) {
        if (instance == null) {                         // se ainda não existe nenhuma instância...
            instance = new SingletonGestorLivros(context);     // ...cria-a (só acontece uma vez)
        }
        return instance;                                // devolve sempre a mesma instância
    }

    // 6.1 Construtor PRIVATE: impede "new SingletonGestorLivros()" fora desta classe
    private SingletonGestorLivros(Context context) {
        livros = new ArrayList<>();                     // 6.2 a lista é iniciada no construtor
        livrosBD = new LivroBDHelper(context);
        //gerarLivros();                          // enche a lista com 10 livros de exemplo
    }

//    private void gerarLivros() {
//        livros.add(new Livro(R.drawable.programarandroid2, 2024, "Programar em Android AMSI - 1", "AMSI TEAM", "2ª Temporada"));
//        livros.add(new Livro(R.drawable.programarandroid1, 2024, "Programar em Android AMSI - 2", "AMSI TEAM", "2ª Temporada"));
//        livros.add(new Livro(R.drawable.logo_ulo, 2024, "Programar em Android AMSI - 3", "AMSI TEAM", "2ª Temporada"));
//        livros.add(new Livro(R.drawable.programarandroid2, 2024, "Programar em Android AMSI - 4", "AMSI TEAM", "2ª Temporada"));
//        livros.add(new Livro(R.drawable.programarandroid1, 2024, "Programar em Android AMSI - 5", "AMSI TEAM", "2ª Temporada"));
//        livros.add(new Livro(R.drawable.logo_ulo, 2024, "Programar em Android AMSI - 6", "AMSI TEAM", "2ª Temporada"));
//        livros.add(new Livro(R.drawable.programarandroid2, 2024, "Programar em Android AMSI - 7", "AMSI TEAM", "2ª Temporada"));
//        livros.add(new Livro(R.drawable.programarandroid1, 2024, "Programar em Android AMSI - 8", "AMSI TEAM", "2ª Temporada"));
//        livros.add(new Livro(R.drawable.logo_ulo, 2024, "Programar em Android AMSI - 9", "AMSI TEAM", "2ª Temporada"));
//        livros.add(new Livro(R.drawable.programarandroid2, 2024, "Programar em Android AMSI - 10", "AMSI TEAM", "2ª Temporada"));
//    }

    // 6.3 Devolve os livros da lista
    public ArrayList<Livro> getLivrosBD() {
        livros = livrosBD.getAllLivrosBD();
        return new ArrayList<>(livros);                 // devolve uma CÓPIA, para quem a usa não estragar a lista original
    }

    // Ficha 5 (8.2.1): devolve o livro com este id, ou null se não existir
    public Livro getLivro(int id) {
        for (Livro livro : livros) {                    // percorre todos os livros da lista
            if (livro.getId() == id) {                  // encontrou o livro com este id
                return livro;
            }
        }
        return null;                                    // nenhum livro tem este id
    }
    // 8. Adiciona um livro novo à lista
    public void adicionarLivro(Livro livro) {
        Livro auxLivro = livrosBD.adicionarLivroBD(livro);      // insert; devolve o livro com id ou null
        if (auxLivro != null) {
            livros.add(auxLivro);
        }
    }

    // 2.4 (Ficha 7) Grava as alterações na BD e, se correr bem, também no livro da lista
    public void editarLivroBD(Livro livro) {
        Livro auxLivro = getLivro(livro.getId());       // o livro que está na lista
        if (auxLivro != null) {
            if (livrosBD.editarLivroBD(livro)) {        // update na BD correu bem?
                auxLivro.setTitulo(livro.getTitulo());
                auxLivro.setSerie(livro.getSerie());
                auxLivro.setAutor(livro.getAutor());
                auxLivro.setAno(livro.getAno());
                auxLivro.setCapa(livro.getCapa());
            }
        }
    }

    // 2.4 (Ficha 7) Apaga da BD e, se correr bem, também da lista
    public void removerLivroBD(int idLivro) {
        Livro auxLivro = getLivro(idLivro);
        if (auxLivro != null) {
            if (livrosBD.removerLivroBD(idLivro)) {     // delete na BD correu bem?
                livros.remove(auxLivro);
            }
        }
    }
}
