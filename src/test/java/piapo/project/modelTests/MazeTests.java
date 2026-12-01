package piapo.project.modelTests;

import org.junit.jupiter.api.*;
import piapo.project.model.AlgorithmStep;
import piapo.project.model.CellType;
import piapo.project.model.Maze;
import piapo.project.model.Position;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Модульные тесты для класса Maze")
class MazeTests {

    private static int defaultWidth;
    private static int defaultHeight;
    private Maze maze;

    @BeforeAll
    static void initAll() {
        defaultWidth = 5;
        defaultHeight = 5;
    }

    @BeforeEach
    void setUp() {
        maze = new Maze(defaultWidth, defaultHeight);
    }

    @AfterEach
    void cleanUp() {
        maze = null;
    }

    @AfterAll
    static void cleanUpAll() {
        defaultWidth = 0;
        defaultHeight = 0;
    }

    @Nested
    @DisplayName("Тесты конструктора Maze(width, height)")
    class ConstructorTests {

        @Test
        @DisplayName("минимальный валидный размер 1x1")
        void shouldCreateMinValidMaze1x1() {
            Maze smallMaze = new Maze(1, 1);
            assertEquals(1, smallMaze.getWidth());
            assertEquals(1, smallMaze.getHeight());
            assertEquals(new Position(0, 0), smallMaze.getStart());
            assertEquals(new Position(0, 0), smallMaze.getFinish());
        }

        @Test
        @DisplayName("стандартный квадратный лабиринт 5x5")
        void shouldCreateStandardSquareMaze() {
            assertEquals(5, maze.getWidth());
            assertEquals(5, maze.getHeight());
            assertEquals(new Position(0, 0), maze.getStart());
            assertEquals(new Position(4, 4), maze.getFinish());
        }

        @Test
        @DisplayName("прямоугольный лабиринт 10x4 (проверка [height][width])")
        void shouldCreateRectangularMazeWithCorrectMatrixOrientation() {
            Maze rectMaze = new Maze(10, 4);
            assertEquals(10, rectMaze.getWidth());
            assertEquals(4, rectMaze.getHeight());
            assertEquals(4, rectMaze.getGrid().length);       // строки = height
            assertEquals(10, rectMaze.getGrid()[0].length);   // столбцы = width
            assertEquals(new Position(9, 3), rectMaze.getFinish());
        }

        @Test
        @DisplayName("после создания все клетки заполнены WALL, список шагов пуст")
        void shouldInitializeGridWithWallsAndEmptySteps() {
            for (int y = 0; y < maze.getHeight(); y++) {
                for (int x = 0; x < maze.getWidth(); x++) {
                    assertEquals(CellType.WALL, maze.getGrid()[y][x]);
                }
            }
            assertNotNull(maze.getGenerationSteps());
            assertTrue(maze.getGenerationSteps().isEmpty());
        }

        @Test
        @DisplayName("нулевой размер 0x0 создаёт пустую сетку")
        void shouldCreateEmptyGridForZeroSize() {
            Maze zeroMaze = new Maze(0, 0);
            assertEquals(0, zeroMaze.getWidth());
            assertEquals(0, zeroMaze.getHeight());
            assertEquals(0, zeroMaze.getGrid().length);
        }

        @Test
        @DisplayName("отрицательная ширина или высота бросает NegativeArraySizeException")
        void shouldThrowExceptionForNegativeDimensions() {
            assertThrows(NegativeArraySizeException.class, () -> new Maze(-1, 5));
            assertThrows(NegativeArraySizeException.class, () -> new Maze(5, -1));
        }
    }

    @Nested
    @DisplayName("Тесты метода isInside(x, y)")
    class IsInsideTests {

        @Test
        @DisplayName("точка внутри лабиринта (2, 2) -> true")
        void shouldReturnTrueForCenterPoint() {
            assertTrue(maze.isInside(2, 2));
        }

        @Test
        @DisplayName("нижняя граница (0, 0) -> true")
        void shouldReturnTrueForTopLeftBoundary() {
            assertTrue(maze.isInside(0, 0));
        }

        @Test
        @DisplayName("верхняя граница (width-1, height-1) -> true")
        void shouldReturnTrueForBottomRightBoundary() {
            assertTrue(maze.isInside(defaultWidth - 1, defaultHeight - 1));
        }

        @Test
        @DisplayName("выход за нижнюю границу (-1, 0) и (0, -1) -> false")
        void shouldReturnFalseForJustBelowZero() {
            assertFalse(maze.isInside(-1, 0));
            assertFalse(maze.isInside(0, -1));
        }

        @Test
        @DisplayName("выход за верхнюю границу (width, 0) и (0, height) -> false")
        void shouldReturnFalseForEqualToDimensions() {
            assertFalse(maze.isInside(defaultWidth, 0));
            assertFalse(maze.isInside(0, defaultHeight));
        }

        @Test
        @DisplayName("Попарное тестирование: комбинации валидных и невалидных X и Y")
        void shouldHandlePairwiseCoordinateCombinations() {
            assertFalse(maze.isInside(-5, 2));
            assertFalse(maze.isInside(2, -5));
            assertFalse(maze.isInside(10, 2));
            assertFalse(maze.isInside(2, 10));
            assertFalse(maze.isInside(-1, 10));
            assertFalse(maze.isInside(10, -1));
        }
    }

    @Nested
    @DisplayName("Тесты метода getCellType(x, y)")
    class GetCellTypeTests {

        @Test
        @DisplayName("нетронутая клетка внутри поля возвращает WALL")
        void shouldReturnWallByDefault() {
            assertEquals(CellType.WALL, maze.getCellType(2, 2));
        }

        @Test
        @DisplayName("изменённая клетка внутри поля возвращает новый тип")
        void shouldReturnUpdatedCellType() {
            maze.setCellType(2, 3, CellType.PASSAGE);
            assertEquals(CellType.PASSAGE, maze.getCellType(2, 3));
        }

        @Test
        @DisplayName("чтение угловых клеток (0, 0) и (4, 4)")
        void shouldReturnCorrectTypeOnBoundaries() {
            maze.setCellType(0, 0, CellType.START);
            maze.setCellType(4, 4, CellType.FINISH);
            assertEquals(CellType.START, maze.getCellType(0, 0));
            assertEquals(CellType.FINISH, maze.getCellType(4, 4));
        }

        @Test
        @DisplayName("координаты меньше нуля возвращают WALL без исключения")
        void shouldReturnWallForNegativeCoordinates() {
            assertEquals(CellType.WALL, maze.getCellType(-1, 0));
            assertEquals(CellType.WALL, maze.getCellType(0, -1));
        }

        @Test
        @DisplayName("координаты >= width/height возвращают WALL без исключения")
        void shouldReturnWallForOutOfUpperBounds() {
            assertEquals(CellType.WALL, maze.getCellType(defaultWidth, 2));
            assertEquals(CellType.WALL, maze.getCellType(2, defaultHeight));
        }
    }

    @Nested
    @DisplayName("Тесты метода setCellType(x, y, type)")
    class SetCellTypeTests {

        @Test
        @DisplayName("установка PASSAGE в центр лабиринта")
        void shouldSetPassageInCenter() {
            maze.setCellType(2, 2, CellType.PASSAGE);
            assertEquals(CellType.PASSAGE, maze.getCellType(2, 2));
        }

        @Test
        @DisplayName("установка START и FINISH на граничные углы")
        void shouldSetTypesOnBoundaries() {
            maze.setCellType(0, 0, CellType.START);
            maze.setCellType(4, 4, CellType.FINISH);
            assertEquals(CellType.START, maze.getGrid()[0][0]);
            assertEquals(CellType.FINISH, maze.getGrid()[4][4]);
        }

        @Test
        @DisplayName("перезапись уже установленного типа клетки")
        void shouldOverwriteExistingCellType() {
            maze.setCellType(1, 1, CellType.PASSAGE);
            maze.setCellType(1, 1, CellType.VISITED);
            maze.setCellType(1, 1, CellType.PATH);
            assertEquals(CellType.PATH, maze.getCellType(1, 1));
        }

        @Test
        @DisplayName("проверка индексации [y][x] на прямоугольном поле 8x3")
        void shouldWriteToCorrectMatrixIndexOnRectangularMaze() {
            Maze rectMaze = new Maze(8, 3);
            rectMaze.setCellType(7, 2, CellType.PASSAGE);
            assertEquals(CellType.PASSAGE, rectMaze.getGrid()[2][7]);
        }

        @Test
        @DisplayName("запись за отрицательную границу игнорируется без ошибок")
        void shouldIgnoreNegativeCoordinates() {
            assertDoesNotThrow(() -> maze.setCellType(-1, 0, CellType.PASSAGE));
            assertDoesNotThrow(() -> maze.setCellType(0, -1, CellType.PASSAGE));
        }

        @Test
        @DisplayName("запись за верхнюю границу игнорируется без ошибок")
        void shouldIgnoreOutOfUpperBounds() {
            assertDoesNotThrow(() -> maze.setCellType(defaultWidth, 0, CellType.PASSAGE));
            assertDoesNotThrow(() -> maze.setCellType(0, defaultHeight, CellType.PASSAGE));
        }
    }

    @Nested
    @DisplayName("Тесты метода isPassable(x, y)")
    class IsPassableTests {

        @Test
        @DisplayName("клетка типа WALL непроходима -> false")
        void shouldReturnFalseForWall() {
            assertFalse(maze.isPassable(2, 2));
        }

        @Test
        @DisplayName("клетка типа PASSAGE проходима -> true")
        void shouldReturnTrueForPassage() {
            maze.setCellType(2, 2, CellType.PASSAGE);
            assertTrue(maze.isPassable(2, 2));
        }

        @Test
        @DisplayName("клетки START и FINISH проходимы -> true")
        void shouldReturnTrueForStartAndFinish() {
            maze.setCellType(0, 0, CellType.START);
            maze.setCellType(4, 4, CellType.FINISH);
            assertTrue(maze.isPassable(0, 0));
            assertTrue(maze.isPassable(4, 4));
        }

        @Test
        @DisplayName("клетки VISITED и PATH проходимы -> true")
        void shouldReturnTrueForVisitedAndPath() {
            maze.setCellType(1, 2, CellType.VISITED);
            maze.setCellType(2, 1, CellType.PATH);
            assertTrue(maze.isPassable(1, 2));
            assertTrue(maze.isPassable(2, 1));
        }

        @Test
        @DisplayName("координаты за отрицательной границей непроходимы -> false")
        void shouldReturnFalseForNegativeCoordinates() {
            assertFalse(maze.isPassable(-1, 0));
            assertFalse(maze.isPassable(0, -1));
        }

        @Test
        @DisplayName("координаты за верхней границей непроходимы -> false")
        void shouldReturnFalseForOutOfUpperBounds() {
            assertFalse(maze.isPassable(defaultWidth, 0));
            assertFalse(maze.isPassable(0, defaultHeight));
        }
    }

    @Nested
    @DisplayName("Тесты метода addGenerationStep(position, cellType)")
    class AddGenerationStepTests {

        @Test
        @DisplayName("до добавления шагов список пуст (size == 0)")
        void shouldHaveEmptyListInitially() {
            assertEquals(0, maze.getGenerationSteps().size());
        }

        @Test
        @DisplayName("добавление одного шага корректно сохраняет позицию и тип")
        void shouldAddSingleStepCorrectly() {
            Position pos = new Position(1, 2);
            maze.addGenerationStep(pos, CellType.PASSAGE);

            List<AlgorithmStep> steps = maze.getGenerationSteps();
            assertEquals(1, steps.size());
            assertEquals(pos, steps.get(0).position());
            assertEquals(CellType.PASSAGE, steps.get(0).state());
        }

        @Test
        @DisplayName("порядок добавления нескольких шагов сохраняется (FIFO)")
        void shouldPreserveOrderOfMultipleSteps() {
            maze.addGenerationStep(new Position(0, 0), CellType.START);
            maze.addGenerationStep(new Position(1, 0), CellType.PASSAGE);
            maze.addGenerationStep(new Position(4, 4), CellType.FINISH);

            List<AlgorithmStep> steps = maze.getGenerationSteps();
            assertEquals(3, steps.size());
            assertEquals(CellType.START, steps.get(0).state());
            assertEquals(CellType.PASSAGE, steps.get(1).state());
            assertEquals(CellType.FINISH, steps.get(2).state());
        }

        @Test
        @DisplayName("повторное добавление той же позиции с новым типом фиксируется как новый шаг")
        void shouldAllowMultipleStepsForSamePosition() {
            Position pos = new Position(0, 0);
            maze.addGenerationStep(pos, CellType.PASSAGE);
            maze.addGenerationStep(pos, CellType.START);

            assertEquals(2, maze.getGenerationSteps().size());
            assertEquals(CellType.PASSAGE, maze.getGenerationSteps().get(0).state());
            assertEquals(CellType.START, maze.getGenerationSteps().get(1).state());
        }

        @Test
        @DisplayName("добавление шагов на граничных координатах (0,0) и (width-1, height-1)")
        void shouldAddStepsOnBoundaryPositions() {
            maze.addGenerationStep(maze.getStart(), CellType.START);
            maze.addGenerationStep(maze.getFinish(), CellType.FINISH);

            assertEquals(2, maze.getGenerationSteps().size());
            assertEquals(new Position(0, 0), maze.getGenerationSteps().get(0).position());
            assertEquals(new Position(4, 4), maze.getGenerationSteps().get(1).position());
        }
    }
}