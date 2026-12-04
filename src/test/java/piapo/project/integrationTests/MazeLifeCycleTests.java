package piapo.project.integrationTests;

import org.junit.jupiter.api.*;
import piapo.project.generator.DfsMazeGenerator;
import piapo.project.generator.KruskalMazeGenerator;
import piapo.project.model.Maze;
import piapo.project.model.PathResult;
import piapo.project.model.Position;
import piapo.project.solver.AStarPathFinder;
import piapo.project.solver.BfsPathFinder;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Интеграционные тесты: жизненный цикл лабиринта")
public class MazeLifeCycleTests {

    private static DfsMazeGenerator dfsGenerator;
    private static KruskalMazeGenerator kruskalGenerator;
    private static BfsPathFinder bfsSolver;
    private static AStarPathFinder aStarSolver;
    private static Maze maze;

    @BeforeAll
    static void initGenerators() {
        dfsGenerator = new DfsMazeGenerator();
        kruskalGenerator = new KruskalMazeGenerator();
    }

    @BeforeEach
    void setup() {
        bfsSolver = new BfsPathFinder();
        aStarSolver = new AStarPathFinder();
    }

    @AfterEach
    void cleanUp() {
        bfsSolver = null;
        aStarSolver = null;
        maze = null;
    }

    @AfterAll
    static void cleanUpAll() {
        dfsGenerator = null;
        kruskalGenerator = null;
    }

    @Test
    @DisplayName("Генерация DFS и поиск кратчайшего пути через BFS и A*")
    void shouldGenerateByDfsAndFindWithBothAlgorhitms() {

        maze = dfsGenerator.generateMaze(21, 21);

        PathResult bfsResult = bfsSolver.findPath(maze);
        PathResult aStarResult = aStarSolver.findPath(maze);

        assertAll("Проверка результатов поиска на лабиринте DFS",
                () -> assertTrue(bfsResult.isFound(), "BFS должен найти путь"),
                () -> assertTrue(aStarResult.isFound(), "A* должен найти путь"),
                () -> assertValidPath(maze, bfsResult.getPath()),
                () -> assertValidPath(maze, aStarResult.getPath()),
                () -> assertEquals(
                        bfsResult.getPath().size(),
                        aStarResult.getPath().size(),
                        "Длины кратчайших путей BFS и A* должны совпадать"
                )
        );
    }

    @Test
    @DisplayName("Генерация алгоритмом Крускала и поиск пути через BFS и A*")
    void shouldGenerateByKruskalAndSolveWithBothAlgorhitms() {

        maze = kruskalGenerator.generateMaze(21,21);

        PathResult bfsResult = bfsSolver.findPath(maze);
        PathResult aStarResult = aStarSolver.findPath(maze);

        assertAll("Проверка результатов поиска на лабиринте DFS",
                () -> assertTrue(bfsResult.isFound(), "BFS должен найти путь"),
                () -> assertTrue(aStarResult.isFound(), "A* должен найти путь"),
                () -> assertValidPath(maze, bfsResult.getPath()),
                () -> assertValidPath(maze, aStarResult.getPath()),
                () -> assertEquals(
                        bfsResult.getPath().size(),
                        aStarResult.getPath().size(),
                        "Длины кратчайших путей BFS и A* должны совпадать"
                )
        );
    }


    private void assertValidPath(Maze maze, List<Position> path) {
        assertNotNull(path, "Путь не должен быть null");
        assertFalse(path.isEmpty(), "Путь не должен быть пустым");
        assertEquals(maze.getStart(), path.getFirst(), "Путь должен начинаться в START");
        assertEquals(maze.getFinish(), path.getLast(), "Путь должен заканчиваться в FINISH");

        for (int i = 0; i < path.size(); i++) {
            Position current = path.get(i);
            assertTrue(
                    maze.isPassable(current.x(), current.y()),
                    "Клетка пути должна быть проходимой: " + current
            );
            if (i > 0) {
                Position previous = path.get(i - 1);
                int manhattanDistance = Math.abs(current.x() - previous.x())
                        + Math.abs(current.y() - previous.y());
                assertEquals(1, manhattanDistance, "Соседние клетки пути должны отстоять на 1 шаг");
            }
        }
    }
}
