package piapo.project.solverTests;

import org.junit.jupiter.api.*;
import piapo.project.model.CellType;
import piapo.project.model.Maze;
import piapo.project.model.PathResult;
import piapo.project.model.Position;
import piapo.project.solver.AStarPathFinder;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Модульные тесты для класса AStarPathFinder")
class AStarSolverTests {

    private static String expectedAlgorithmName;
    private AStarPathFinder pathFinder;
    private Maze maze;

    @BeforeAll
    static void initAll() {
        expectedAlgorithmName = "A*";
    }

    @BeforeEach
    void setUp() {
        pathFinder = new AStarPathFinder();
    }

    @AfterEach
    void cleanUp() {
        maze = null;
        pathFinder = null;
    }

    @AfterAll
    static void cleanUpAll() {
        expectedAlgorithmName = null;
    }

    @Test
    @DisplayName("минимальный лабиринт 1x1")
    void shouldFindPathInMinMaze1x1() {
        maze = new Maze(1, 1);
        maze.setCellType(0, 0, CellType.START);

        PathResult result = pathFinder.findPath(maze);

        assertEquals(expectedAlgorithmName, result.getAlgorithmName());
        assertTrue(result.isFound());
        assertEquals(1, result.getPath().size());
        assertEquals(new Position(0, 0), result.getPath().get(0));
        assertEquals(1, result.getVisitedCount());
        assertTrue(result.getExecutionTimeMs() >= 0);
    }

    @Test
    @DisplayName("открытое поле 5x5 без стен - длина пути равна манхэттенскому расстоянию + 1")
    void shouldFindShortestPathInOpenGrid() {
        maze = createOpenMaze(5, 5);

        PathResult result = pathFinder.findPath(maze);

        assertTrue(result.isFound());
        assertEquals(9, result.getPath().size());
        assertValidContinuousPath(maze, result.getPath());
    }

    @Test
    @DisplayName("выбор кратчайшего пути при наличии короткого и длинного маршрутов")
    void shouldChooseShortestPathAmongTwoRoutes() {

        maze = new Maze(5, 5);

        for (int x = 0; x < 5; x++) maze.setCellType(x, 0, CellType.PASSAGE);
        for (int y = 0; y < 5; y++) maze.setCellType(4, y, CellType.PASSAGE);

        for (int y = 0; y < 5; y++) maze.setCellType(0, y, CellType.PASSAGE);
        for (int x = 0; x < 3; x++) maze.setCellType(x, 4, CellType.PASSAGE);
        maze.setCellType(2, 3, CellType.PASSAGE);
        maze.setCellType(2, 2, CellType.PASSAGE);
        maze.setCellType(3, 2, CellType.PASSAGE);
        maze.setCellType(3, 3, CellType.PASSAGE);
        maze.setCellType(3, 4, CellType.PASSAGE);

        maze.setCellType(0, 0, CellType.START);
        maze.setCellType(4, 4, CellType.FINISH);

        PathResult result = pathFinder.findPath(maze);

        assertTrue(result.isFound());
        assertEquals(9, result.getPath().size());
        assertValidContinuousPath(maze, result.getPath());
    }

    @Test
    @DisplayName("обход тупика и препятствия (эвристика ведёт в стену, нужен откат)")
    void shouldFindPathAroundObstacleWall() {
        maze = createOpenMaze(5, 5);

        maze.setCellType(2, 0, CellType.WALL);
        maze.setCellType(2, 1, CellType.WALL);
        maze.setCellType(2, 2, CellType.WALL);
        maze.setCellType(2, 3, CellType.WALL);

        PathResult result = pathFinder.findPath(maze);

        assertTrue(result.isFound());
        assertEquals(9, result.getPath().size());
        assertTrue(result.getPath().contains(new Position(2, 4)));
        assertValidContinuousPath(maze, result.getPath());
    }

    @Test
    @DisplayName("узкие линейные коридоры 1x5 и 5x1")
    void shouldFindPathInNarrowCorridors() {
        Maze verticalMaze = createOpenMaze(1, 5);
        PathResult verticalResult = pathFinder.findPath(verticalMaze);
        assertTrue(verticalResult.isFound());
        assertEquals(5, verticalResult.getPath().size());
        assertValidContinuousPath(verticalMaze, verticalResult.getPath());

        Maze horizontalMaze = createOpenMaze(5, 1);
        PathResult horizontalResult = pathFinder.findPath(horizontalMaze);
        assertTrue(horizontalResult.isFound());
        assertEquals(5, horizontalResult.getPath().size());
        assertValidContinuousPath(horizontalMaze, horizontalResult.getPath());
    }

    @Test
    @DisplayName("путь отсутствует (финиш полностью отрезан стеной)")
    void shouldReturnNotFoundWhenNoPathExists() {
        maze = createOpenMaze(5, 5);
        // Отрезаем правую часть сплошной стеной по столбцу x = 2
        for (int y = 0; y < 5; y++) {
            maze.setCellType(2, y, CellType.WALL);
        }

        PathResult result = pathFinder.findPath(maze);

        assertFalse(result.isFound());
        assertTrue(result.getPath().isEmpty());
        assertTrue(result.getVisitedCount() > 0);
    }

    @Test
    @DisplayName("передача null вместо Maze вызывает NullPointerException")
    void shouldThrowExceptionWhenMazeIsNull() {
        assertThrows(NullPointerException.class, () -> pathFinder.findPath(null));
    }

    private Maze createOpenMaze(int width, int height) {
        Maze m = new Maze(width, height);
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                m.setCellType(x, y, CellType.PASSAGE);
            }
        }
        m.setCellType(0, 0, CellType.START);
        m.setCellType(width - 1, height - 1, CellType.FINISH);
        return m;
    }

    private void assertValidContinuousPath(Maze m, List<Position> path) {
        assertFalse(path.isEmpty());
        assertEquals(m.getStart(), path.get(0));
        assertEquals(m.getFinish(), path.get(path.size() - 1));

        for (int i = 0; i < path.size(); i++) {
            Position p = path.get(i);
            assertTrue(m.isPassable(p.x(), p.y()), "Клетка пути должна быть проходимой: " + p);
            if (i > 0) {
                Position prev = path.get(i - 1);
                int dist = Math.abs(p.x() - prev.x()) + Math.abs(p.y() - prev.y());
                assertEquals(1, dist, "Соседние клетки пути должны отстоять ровно на 1 шаг");
            }
        }
    }
}