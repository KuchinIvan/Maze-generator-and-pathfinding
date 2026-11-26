package piapo.project.solver;

import piapo.project.model.Position;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

public class ReconstructPath {
    public static List<Position> reconstructPath(Map<Position, Position> parentMap, Position start, Position finish, boolean found) {
        List<Position> path = new ArrayList<>();
        if (!found) {
            return path;
        }

        Position current = finish;
        while (current != null) {
            path.add(current);
            if (current.equals(start)) {
                break;
            }
            current = parentMap.get(current);
        }

        Collections.reverse(path);
        return path;
    }
}
