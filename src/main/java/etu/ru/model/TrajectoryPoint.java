package etu.ru.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class TrajectoryPoint {
    private double t; // наверное время

    private double x; // наверное координаты
    private double y;
    private double z;

    private double deltaX; // сдвиг или что-то подобное
    private double deltaY;
    private double deltaZ;
}
