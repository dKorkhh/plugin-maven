package org.example;

import org.apache.maven.plugin.AbstractMojo;
import org.apache.maven.plugin.MojoExecutionException;
import org.apache.maven.plugin.MojoFailureException;
import org.apache.maven.plugins.annotations.LifecyclePhase;
import org.apache.maven.plugins.annotations.Mojo;
import org.apache.maven.plugins.annotations.Parameter;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

@Mojo(name = "remove-imports", defaultPhase = LifecyclePhase.GENERATE_SOURCES)
public class ImportsRemoverMojo  extends AbstractMojo {
    @Parameter(defaultValue = "src/main/java", property = "sourceDir", required = true)
    private File sourceDirectory;

    @Override
    public void execute() throws MojoExecutionException, MojoFailureException {
        if (sourceDirectory.exists()) {
            try {
                try (Stream<Path> paths = Files.walk(sourceDirectory.toPath())) {
                    paths.filter(Files::isRegularFile)
                            .filter(path -> path.toString().endsWith(".java"))
                            .forEach(path -> {
                                try {
                                    processFile(path);
                                } catch (IOException e) {
                                    throw new RuntimeException("Error for file: " + path, e);
                                }
                            });
                }
            } catch (IOException e) {
                throw new MojoExecutionException("Error of proceeding", e);
            }
        }
    }

    private void processFile(Path file) throws IOException {
        List<String> lines = Files.readAllLines(file);
        String fullText = String.join("\n", lines);
        List<String> newLines = new ArrayList<>();

        boolean isModified = false;

        for (String line : lines) {
            String trimmed = line.trim();

            if (trimmed.startsWith("import ") && !trimmed.contains("*") && !trimmed.contains("static ")) {

                String cleanImport = trimmed.replace(";", "").replace("import ", "").trim();
                String[] parts = cleanImport.split("\\.");
                String className = parts[parts.length - 1];

                Pattern pattern = Pattern.compile("\\b" + className + "\\b");
                Matcher matcher = pattern.matcher(fullText);
                int count = 0;

                while (matcher.find()) {
                    count++;
                }

                if (count == 1) {
                    isModified = true;
                    continue;
                }
            }
            newLines.add(line);
        }

        if (isModified) {
            Files.write(file, newLines);
        }
    }
}
