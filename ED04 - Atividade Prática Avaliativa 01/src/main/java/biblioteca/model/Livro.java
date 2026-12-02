package biblioteca.model;

public record Livro(int id, String titulo, String autor, String editora,
                    int anoPublicacao, String isbn, int quantidade) {}
