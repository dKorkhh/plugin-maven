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
import java.nio.file.StandardOpenOption;
import java.util.stream.Stream;

@Mojo(name = "classesComposer", defaultPhase = LifecyclePhase.GENERATE_SOURCES)
public class СlassesComposerMojo extends AbstractMojo {
    @Parameter(defaultValue = "src/main/java", property = "sourceDir", required = true)
    private File sourceDirectory;

    @Parameter(defaultValue = "target/compose-classes.txt", property = "outputFile", required = true)
    private File outputFile;

    @Override
    public void execute() throws MojoExecutionException, MojoFailureException {
        if (sourceDirectory.exists()) {
            try {
                Files.deleteIfExists(outputFile.toPath());
                Files.createDirectories(outputFile.toPath().getParent());

                try (Stream<Path> paths = Files.walk(sourceDirectory.toPath())) {
                    paths.filter(Files::isRegularFile)
                            .filter(path -> path.toString().endsWith(".java"))
                            .forEach(javaFile -> {
                                try {
                                    Files.writeString(outputFile.toPath(),
                                            Files.readString(javaFile) + System.lineSeparator() + System.lineSeparator(),
                                            StandardOpenOption.CREATE, StandardOpenOption.APPEND);
                                } catch (IOException e) {
                                    throw new RuntimeException("Error for file: " + javaFile, e);
                                }
                            });
                }
            } catch (IOException e) {
                throw new MojoExecutionException("Error of proceeding", e);
            }
        }
    }
}
