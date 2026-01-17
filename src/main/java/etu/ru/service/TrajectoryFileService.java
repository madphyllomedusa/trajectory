package etu.ru.service;

import etu.ru.model.TrajectorySourceFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;

public class TrajectoryFileService {
    public TrajectorySourceFile open(Path path) throws IOException {
        byte[] bytes = Files.readAllBytes(path);
        return buildSourceFile(path, bytes);
    }

    public TrajectorySourceFile save(Path path, String content) throws IOException {
        byte[] bytes = content.getBytes(StandardCharsets.UTF_8);
        Files.write(path, bytes);
        return buildSourceFile(path, bytes);
    }

    public Path rename(Path path, String newName) throws IOException {
        Path target = path.resolveSibling(newName);
        return Files.move(path, target);
    }

    public String asString(TrajectorySourceFile sourceFile) {
        return new String(sourceFile.getContent(), StandardCharsets.UTF_8);
    }

    private TrajectorySourceFile buildSourceFile(Path path, byte[] bytes) throws IOException {
        long size = Files.size(path);
        Instant lastModified = Files.getLastModifiedTime(path).toInstant();
        return new TrajectorySourceFile(path, size, lastModified, bytes);
    }
}
