package com.example.books.modelo;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;

public class LivroBDHelper extends SQLiteOpenHelper {

    // 1.2 Constantes da base de dados
    private static final String DB_NAME = "dbLivros";   // nome do ficheiro da base de dados
    private static final int DB_VERSION = 1;            // versão: muda para 2, 3... quando alterares a tabela
    private static final String TABLE_NAME = "livros";  // nome da tabela

    // Nomes das colunas da tabela (constantes para não haver erros de escrita)
    private static final String ID = "id";
    private static final String TITULO = "titulo";
    private static final String SERIE = "serie";
    private static final String AUTOR = "autor";
    private static final String ANO = "ano";
    private static final String CAPA = "capa";

    // 1.3 Objeto que faz as operações na base de dados (insert, query, update, delete)
    private final SQLiteDatabase db;

    // 1.4 Construtor: recebe só o Context
    public LivroBDHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);      // diz ao SQLiteOpenHelper o nome e a versão da BD
        // null = CursorFactory (não usamos, fica o de defeito)
        this.db = getWritableDatabase();                // abre a BD para LER e ESCREVER
        // na 1.ª vez que corre, a BD ainda não existe: o Android cria o ficheiro e chama o onCreate()
    }

    // 1.5 Cria a tabela (corre só UMA vez, quando a BD ainda não existe)
    @Override
    public void onCreate(SQLiteDatabase sqLiteDatabase) {
        String sqlCriarTabela = "CREATE TABLE " + TABLE_NAME + "(" +
                ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +   // id gerado pela BD: 1, 2, 3...
                TITULO + " TEXT NOT NULL, " +                    // TEXT = String; NOT NULL = obrigatório
                SERIE + " TEXT NOT NULL, " +
                AUTOR + " TEXT NOT NULL, " +
                ANO + " INTEGER NOT NULL, " +                    // INTEGER = int
                CAPA + " INTEGER" +                              // capa = id da imagem (R.drawable...)
                ");";
        sqLiteDatabase.execSQL(sqlCriarTabela);         // executa o SQL
    }

    // 1.6 Corre quando o DB_VERSION aumenta: apaga a tabela e cria-a de novo
    @Override
    public void onUpgrade(SQLiteDatabase sqLiteDatabase, int i, int i1) {
        sqLiteDatabase.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME); // apaga a tabela antiga
        this.onCreate(sqLiteDatabase);                  // e cria-a outra vez
    }

    // 1.7.3 CREATE: insere um livro na tabela e devolve-o já com o id gerado pela BD
    public Livro adicionarLivroBD(Livro livro) {
        ContentValues values = new ContentValues();     // "caixa" de pares coluna → valor
        values.put(TITULO, livro.getTitulo());
        values.put(SERIE, livro.getSerie());
        values.put(AUTOR, livro.getAutor());
        values.put(ANO, livro.getAno());
        values.put(CAPA, livro.getCapa());
        // o ID não se põe: é a BD que o gera (AUTOINCREMENT)

        long id = this.db.insert(TABLE_NAME, null, values); // devolve o id novo, ou -1 se der erro
        if (id > -1) {                                  // correu bem
            livro.setId((int) id);                      // 1.7.1 guarda o id no livro (long → int)
            return livro;
        }
        return null;                                    // correu mal
    }

    // 1.7.3 UPDATE: grava as alterações do livro com este id
    public boolean editarLivroBD(Livro livro) {
        ContentValues values = new ContentValues();
        values.put(TITULO, livro.getTitulo());
        values.put(SERIE, livro.getSerie());
        values.put(AUTOR, livro.getAutor());
        values.put(ANO, livro.getAno());
        values.put(CAPA, livro.getCapa());

        // WHERE id = ?   (o ? é trocado pelo valor que está no array de Strings)
        int linhas = this.db.update(TABLE_NAME, values, ID + " = ?", new String[]{String.valueOf(livro.getId())});
        return linhas > 0;                              // true se alterou pelo menos uma linha
    }

    // 1.7.3 DELETE: apaga o livro com este id
    public boolean removerLivroBD(int id) {
        int linhas = this.db.delete(TABLE_NAME, ID + " = ?", new String[]{String.valueOf(id)});
        return linhas == 1;                             // true se apagou exatamente um livro
    }

    // 1.7.3 READ: lê todos os livros da tabela e devolve-os numa lista
    public ArrayList<Livro> getAllLivrosBD() {
        ArrayList<Livro> livros = new ArrayList<>();

        // SELECT id, titulo, serie, autor, ano, capa FROM livros
        Cursor cursor = this.db.query(TABLE_NAME,
                new String[]{ID, TITULO, SERIE, AUTOR, ANO, CAPA}, // colunas: posição 0, 1, 2, 3, 4, 5
                null, null, null, null, null);          // sem WHERE, GROUP BY, HAVING nem ORDER BY

        if (cursor.moveToFirst()) {                     // vai para a 1.ª linha (false se a tabela estiver vazia)
            do {
                // Ordem do construtor: (id, capa, ano, titulo, autor, serie)
                Livro auxLivro = new Livro(
                        cursor.getInt(0),               // 0 = id
                        cursor.getInt(5),               // 5 = capa
                        cursor.getInt(4),               // 4 = ano
                        cursor.getString(1),            // 1 = titulo
                        cursor.getString(3),            // 3 = autor
                        cursor.getString(2));           // 2 = serie
                livros.add(auxLivro);
            } while (cursor.moveToNext());              // passa à linha seguinte enquanto houver
        }
        cursor.close();                                 // fecha o cursor (liberta memória)
        return livros;
    }

}
