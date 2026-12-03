import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Mostra cada linha de um teste no terminal e grava uma cópia em UTF-8 em resultados/,
 * para que a saída fique registrada sem depender de redirecionamento nem da codificação do terminal.
 */
public final class Saida {
    private final Path arquivo;
    private final List<String> linhas = new ArrayList<>();

    /** Apaga o resultado anterior: se o teste falhar antes de gravar, não sobra um "OK" antigo. */
    public Saida(Path arquivo) {
        this.arquivo = arquivo;
        try {
            Files.deleteIfExists(arquivo);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public void linha(String formato, Object... valores) {
        String texto = String.format(formato, valores);
        System.out.println(texto);
        linhas.add(texto);
    }

    public void gravar() {
        try {
            Files.createDirectories(arquivo.getParent());
            Files.writeString(arquivo, String.join("\n", linhas) + "\n");
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        System.out.println("Gravado em " + arquivo);
    }
}
