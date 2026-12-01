package piapo.project.generatorTests;

import org.junit.jupiter.api.*;
import piapo.project.generator.KruskalMazeGenerator;
import piapo.project.model.AlgorithmStep;
import piapo.project.model.CellType;
import piapo.project.model.Maze;
import piapo.project.model.Position;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Модульные тесты для класса KruskalMazeGenerator")
class KruskalGeneratorTests {

    private static int maxBoundarySize;
    private KruskalMazeGenerator generator;
    private Maze generatedMaze;

    @BeforeAll
    static void initAll() {
        maxBoundarySize = 256;
    }

    @BeforeEach
    void setUp() {
        generator = new KruskalMazeGenerator();
    }

    @AfterEach
    void cleanUp() {
        generatedMaze = null;
        generator = null;
    }

    @AfterAll
    static void cleanUpAll() {
        maxBoundarySize = 0;
    }

    @Test
    @DisplayName("минимальный размер 1x1 генерируется без ошибок")
    void shouldGenerateMinSize1x1() {
        generatedMaze = generator.generateMaze(1, 1);

        assertNotNull(generatedMaze);
        assertEquals(1, generatedMaze.getWidth());
        assertEquals(1, generatedMaze.getHeight());
        assertEquals(CellType.FINISH, generatedMaze.getCellType(0, 0));
        assertFalse(generatedMaze.getGenerationSteps().isEmpty());
    }

    @Test
    @DisplayName("нечётный лабиринт 15x15 связен и все чётные комнаты проходимы")
    void shouldGenerateConnectedOddMazeWithAllRoomsOpen() {
        generatedMaze = generator.generateMaze(15, 15);

        assertEquals(15, generatedMaze.getWidth());
        assertEquals(15, generatedMaze.getHeight());
        assertEquals(CellType.START, generatedMaze.getCellType(0, 0));
        assertEquals(CellType.FINISH, generatedMaze.getCellType(14, 14));

        for (int y = 0; y < 15; y += 2) {
            for (int x = 0; x < 15; x += 2) {
                assertTrue(generatedMaze.isPassable(x, y), "Комната (" + x + ", " + y + ") должна быть открыта");
            }
        }
        assertTrue(hasPath(generatedMaze), "Между START и FINISH должен существовать путь");
    }

    @Test
    @DisplayName("чётный лабиринт 10x10 корректно пробивает выход к FINISH")
    void shouldGenerateConnectedEvenMaze() {
        generatedMaze = generator.generateMaze(10, 10);

        assertEquals(CellType.START, generatedMaze.getCellType(0, 0));
        assertEquals(CellType.FINISH, generatedMaze.getCellType(9, 9));
        assertTrue(hasPath(generatedMaze), "На чётном поле выход к FINISH должен быть проходим");
    }

    @Test
    @DisplayName("комбинации чётных, нечётных и узких прямоугольных размеров")
    void shouldGenerateConnectedRectangularAndNarrowMazes() {
        int[][] dimensions = {
            {7, 10},
            {10, 7},
            {1, 9},
            {9, 1}
        };

        for (int[] dim : dimensions) {
            int w = dim[0];
            int h = dim[1];
            generatedMaze = generator.generateMaze(w, h);

            assertEquals(w, generatedMaze.getWidth());
            assertEquals(h, generatedMaze.getHeight());
            assertEquals(CellType.START, generatedMaze.getCellType(0, 0));
            assertEquals(CellType.FINISH, generatedMaze.getCellType(w - 1, h - 1));
            assertTrue(hasPath(generatedMaze), "Нет пути в лабиринте " + w + "x" + h);
        }
    }

    @Test
    @DisplayName("максимальный граничный размер 256x256 генерируется корректно")
    void shouldGenerateMaxBoundaryMaze256x256() {
        generatedMaze = generator.generateMaze(maxBoundarySize, maxBoundarySize);

        assertEquals(maxBoundarySize, generatedMaze.getWidth());
        assertEquals(maxBoundarySize, generatedMaze.getHeight());
        assertEquals(CellType.START, generatedMaze.getCellType(0, 0));
        assertEquals(CellType.FINISH, generatedMaze.getCellType(maxBoundarySize - 1, maxBoundarySize - 1));
        assertTrue(hasPath(generatedMaze));
    }

    @Test
    @DisplayName("список шагов генерации начинается со START и заканчивается FINISH")
    void shouldRecordValidGenerationSteps() {
        generatedMaze = generator.generateMaze(9, 9);
        List<AlgorithmStep> steps = generatedMaze.getGenerationSteps();

        assertFalse(steps.isEmpty());
        assertEquals(new Position(0, 0), steps.get(0).position());
        assertEquals(CellType.START, steps.get(0).state());

        AlgorithmStep lastStep = steps.get(steps.size() - 1);
        assertEquals(new Position(8, 8), lastStep.position());
        assertEquals(CellType.FINISH, lastStep.state());
    }

    @Test
    @DisplayName("отрицательные размеры вызывают NegativeArraySizeException")
    void shouldThrowExceptionForNegativeDimensions() {
        assertThrows(NegativeArraySizeException.class, () -> generator.generateMaze(-5, 5));
        assertThrows(NegativeArraySizeException.class, () -> generator.generateMaze(5, -5));
    }

    private boolean hasPath(Maze maze) {
        Position start = maze.getStart();
        Position finish = maze.getFinish();
        Queue<Position> queue = new ArrayDeque<>();
        Set<Position> visited = new HashSet<>();

        queue.add(start);
        visited.add(start);

        int[][] dirs = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};

        while (!queue.isEmpty()) {
            Position current = queue.poll();
            if (current.equals(finish)) {
                return true;
            }
            for (int[] dir : dirs) {
                int nx = current.x() + dir[0];
                int ny = current.y() + dir[1];
                Position next = new Position(nx, ny);
                if (maze.isPassable(nx, ny) && !visited.contains(next)) {
                    visited.add(next);
                    queue.add(next);
                }
            }
        }
        return false;
    }
}