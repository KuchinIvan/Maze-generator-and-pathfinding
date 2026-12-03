package piapo.project;

import piapo.project.generator.MazeGenerator;
import piapo.project.generator.DfsMazeGenerator;
import piapo.project.generator.KruskalMazeGenerator;
import piapo.project.solver.PathFinder;
import piapo.project.solver.BfsPathFinder;
import piapo.project.solver.AStarPathFinder;
import piapo.project.model.CellType;
import piapo.project.model.Maze;
import piapo.project.model.PathResult;
import piapo.project.model.Position;

import java.util.Scanner;

public class Main {

    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        MazeApp.main(args);
    }
}