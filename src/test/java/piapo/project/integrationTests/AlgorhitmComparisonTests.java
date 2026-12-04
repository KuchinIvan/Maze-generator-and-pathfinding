package piapo.project.integrationTests;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import piapo.project.generator.DfsMazeGenerator;
import piapo.project.generator.KruskalMazeGenerator;
import piapo.project.model.AlgorithmStep;
import piapo.project.model.CellType;
import piapo.project.model.Maze;
import piapo.project.model.PathResult;
import piapo.project.solver.AStarPathFinder;
import piapo.project.solver.BfsPathFinder;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Интеграционные тесты: сравнение алгоритмов и изоляция состояния (ТС-3, ТС-4)")
class AlgorhitmComparisonTests {

    private static DfsMazeGenerator dfsGenerator;
    private static KruskalMazeGenerator kruskalGenerator;
    private BfsPathFinder bfsSolver;
    private AStarPathFinder aStarSolver;
    private static Maze maze;

    @BeforeAll
    static void initGenerators() {
        dfsGenerator = new DfsMazeGenerator();
        kruskalGenerator = new KruskalMazeGenerator();
    }

    @BeforeEach
    void setUp() {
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
    @DisplayName("Сравнение метрик и шагов визуализации BFS и A* на лабиринте 41x41")
    void shouldProduceConsistentMetricsForComparisonOnLargeMaze() {

        maze = kruskalGenerator.generateMaze(41, 41);

        PathResult bfs = bfsSolver.findPath(maze);
        PathResult aStar = aStarSolver.findPath(maze);

        assertAll("Проверка метрик сравнения",
                () -> assertEquals("BFS", bfs.getAlgorithmName()),
                () -> assertEquals("A*", aStar.getAlgorithmName()),
                () -> assertTrue(bfs.isFound() && aStar.isFound()),
                () -> assertEquals(bfs.getPath().size(), aStar.getPath().size()),
                () -> assertTrue(bfs.getExecutionTimeMs() >= 0),
                () -> assertTrue(aStar.getExecutionTimeMs() >= 0),
                () -> assertTrue(bfs.getVisitedCount() >= bfs.getPath().size()),
                () -> assertTrue(aStar.getVisitedCount() >= aStar.getPath().size()),
                () -> assertFalse(bfs.getSteps().isEmpty()),
                () -> assertFalse(aStar.getSteps().isEmpty())
        );

        assertValidVisualizationSteps(maze, bfs);
        assertValidVisualizationSteps(maze, aStar);
    }

    @Test
    @DisplayName("Многократная перегенерация разных размеров без утечки состояния")
    void shouldIsolateStateAcrossSequentialRuns() {

        int[][] sizes = {{11, 11}, {15, 21}, {25, 15}};

        for (int[] size : sizes) {
            maze = dfsGenerator.generateMaze(size[0], size[1]);

            PathResult bfsResult = bfsSolver.findPath(maze);
            PathResult aStarResult = aStarSolver.findPath(maze);

            assertAll("Проверка итерации " + size[0] + "x" + size[1],
                    () -> assertTrue(bfsResult.isFound()),
                    () -> assertTrue(aStarResult.isFound()),
                    () -> assertEquals(bfsResult.getPath().size(), aStarResult.getPath().size()),
                    () -> assertEquals(maze.getStart(), bfsResult.getPath().getFirst()),
                    () -> assertEquals(maze.getFinish(), bfsResult.getPath().getLast()),
                    () -> assertEquals(maze.getStart(), aStarResult.getPath().getFirst()),
                    () -> assertEquals(maze.getFinish(), aStarResult.getPath().getLast())
            );
            maze = null;
        }
    }

    private void assertValidVisualizationSteps(Maze maze, PathResult result) {
        for (AlgorithmStep step : result.getSteps()) {
            assertEquals(CellType.VISITED, step.state(), "Все шаги обхода должны иметь статус VISITED");
            assertNotEquals(maze.getStart(), step.position(), "Шаги обхода не должны перезаписывать START");
            assertNotEquals(maze.getFinish(), step.position(), "Шаги обхода не должны перезаписывать FINISH");
        }
    }
}