package etu.ru.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Trajectory {
    private String id;
    private String name;
    private TrajectorySourceFile trajectorySourceFile;
    private List<TrajectoryPoint> points;
}
