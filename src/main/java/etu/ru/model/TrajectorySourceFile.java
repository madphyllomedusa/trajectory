package etu.ru.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.nio.file.Path;
import java.time.Instant;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class TrajectorySourceFile {
    private Path path;
    private long sizeBytes;
    private Instant lastModified;

    private byte[] content;
}
