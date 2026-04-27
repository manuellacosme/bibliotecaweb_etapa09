package service;

import com.mycompany.bibliotecaweb.model.Livro;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import com.mycompany.bibliotecaweb.service.LivroService;

public class LivroServiceTest {

    @Test
    public void deveDarErroQuandoTituloForVazio() {

        Livro livro = new Livro();
        livro.setTitulo("");
        livro.setQuantidade(10);

        LivroService service = new LivroService();

        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            service.validarLivro(livro);
        });

        assertEquals("Título obrigatório", exception.getMessage());
    }

    @Test
    public void deveDarErroQuandoQuantidadeForNegativa() {

        Livro livro = new Livro();
        livro.setTitulo("Java");
        livro.setQuantidade(-1);

        LivroService service = new LivroService();

        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            service.validarLivro(livro);
        });

        assertEquals("Quantidade inválida", exception.getMessage());
    }

    @Test
    public void devePassarQuandoLivroValido() {

        Livro livro = new Livro();
        livro.setTitulo("Java");
        livro.setQuantidade(5);

        LivroService service = new LivroService();

        assertDoesNotThrow(() -> {
            service.validarLivro(livro);
        });
    }
}