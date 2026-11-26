package piapo.project.solver;

import piapo.project.model.Maze;
import piapo.project.model.PathResult;
import piapo.project.model.Position;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

public interface PathFinder {
    PathResult findPath(Maze maze);
}