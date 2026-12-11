package br.com.onesys.chamarsenha.bo;

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

public final class EfeitoSonoro {
    private static final String SOM_NEXT_IN_LINE = "/br/com/onesys/chamarsenha/resources/next_in_line.mp3";

    private EfeitoSonoro() {
    }

    public static void tocarNextInLine(Class<?> clazz) {
        URL resource = clazz.getResource(SOM_NEXT_IN_LINE);
        if (resource == null) {
            return;
        }

        new Thread(() -> tocarMp3(resource), "efeito-next-in-line").start();
    }

    private static void tocarMp3(URL resource) {
        try {
            Path arquivo = obterArquivoLocal(resource);
            if (System.getProperty("os.name", "").toLowerCase().contains("win")) {
                tocarMp3Windows(arquivo);
            }
        } catch (Exception ignored) {
        }
    }

    private static Path obterArquivoLocal(URL resource) throws Exception {
        if ("file".equals(resource.getProtocol())) {
            return Path.of(resource.toURI());
        }

        Path temp = Files.createTempFile("next_in_line_", ".mp3");
        temp.toFile().deleteOnExit();
        try (InputStream in = resource.openStream()) {
            Files.copy(in, temp, StandardCopyOption.REPLACE_EXISTING);
        }
        return temp;
    }

    private static void tocarMp3Windows(Path arquivo) throws IOException, InterruptedException {
        String uri = arquivo.toUri().toString().replace("'", "''");
        String script = String.join(" ",
                "Add-Type -AssemblyName presentationCore;",
                "$p = New-Object System.Windows.Media.MediaPlayer;",
                "$p.Open([Uri]::new('" + uri + "'));",
                "$p.Play();",
                "while ($p.NaturalDuration.HasTimeSpan -eq $false) { Start-Sleep -Milliseconds 50 };",
                "Start-Sleep -Seconds ([Math]::Ceiling($p.NaturalDuration.TimeSpan.TotalSeconds) + 1)"
        );

        ProcessBuilder processBuilder = new ProcessBuilder(
                "powershell", "-NoProfile", "-STA", "-Command", script
        );
        processBuilder.redirectError(ProcessBuilder.Redirect.DISCARD);
        processBuilder.redirectOutput(ProcessBuilder.Redirect.DISCARD);
        processBuilder.start().waitFor();
    }
}
