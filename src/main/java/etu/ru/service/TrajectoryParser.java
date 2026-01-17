package etu.ru.service;

import etu.ru.model.Trajectory;
import etu.ru.model.TrajectoryPoint;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class TrajectoryParser {
    public static Trajectory parse(String content, Path path) {
        String sourceName = path == null ? "Новая траектория" : path.getFileName().toString();
        System.out.println("Парсинг траектории: " + sourceName);
        List<TrajectoryPoint> points = new ArrayList<>();
        String[] lines = content.split("\\R");
        for (int index = 0; index < lines.length; index++) {
            String line = lines[index].trim();
            if (line.isEmpty()) {
                continue;
            }
            String[] parts = line.split("\\s+");
            if (parts.length != 7) {
                throw new IllegalArgumentException("Строка " + (index + 1) + ": ожидалось 7 чисел.");
            }
            points.add(parsePoint(parts, index + 1));
        }

        Trajectory trajectory = new Trajectory();
        trajectory.setId(UUID.randomUUID().toString());
        trajectory.setName(sourceName);
        trajectory.setPoints(points);
        System.out.println("Парсинг завершен. Точек: " + points.size());
        System.out.println("Данные подготовлены для сохранения/добавления в БД.");
        return trajectory;
    }

    private static TrajectoryPoint parsePoint(String[] parts, int lineNumber) {
        try {
            return new TrajectoryPoint(
                    Double.parseDouble(parts[0]),
                    Double.parseDouble(parts[1]),
                    Double.parseDouble(parts[2]),
                    Double.parseDouble(parts[3]),
                    Double.parseDouble(parts[4]),
                    Double.parseDouble(parts[5]),
                    Double.parseDouble(parts[6])
            );
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Строка " + lineNumber + ": некорректное число.");
        }
    }
}
