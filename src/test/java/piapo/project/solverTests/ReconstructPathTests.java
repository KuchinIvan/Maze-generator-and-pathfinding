package piapo.project.solverTests;

import org.junit.jupiter.api.*;
import piapo.project.model.Position;
import piapo.project.solver.ReconstructPath;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Модульные тесты для класса ReconstructPath")
class ReconstructPathTests {

    private static Position defaultStart;
    private Map<Position, Position> parentMap;

    @BeforeAll
    static void initAll() {
        defaultStart = new Position(0, 0);
    }

    @BeforeEach
    void setUp() {
        parentMap = new HashMap<>();
    }

    @AfterEach
    void cleanUp() {
        parentMap.clear();
        parentMap = null;
    }

    @AfterAll
    static void cleanUpAll() {
        defaultStart = null;
    }

    @Test
    @DisplayName("при found = false возвращается пустой список, даже если parentMap заполнен")
    void shouldReturnEmptyListWhenNotFound() {
        Position finish = new Position(1, 0);
        parentMap.put(finish, defaultStart);

        List<Position> path = ReconstructPath.reconstructPath(parentMap, defaultStart, finish, false);

        assertNotNull(path);
        assertTrue(path.isEmpty());
    }

    @Test
    @DisplayName("start совпадает с finish (путь из 1 клетки, пустой parentMap)")
    void shouldReturnSingleElementWhenStartEqualsFinish() {
        List<Position> path = ReconstructPath.reconstructPath(parentMap, defaultStart, defaultStart, true);

        assertEquals(List.of(defaultStart), path);
    }

    @Test
    @DisplayName("минимальный переход из 2 клеток (start -> finish)")
    void shouldReconstructTwoStepPath() {
        Position finish = new Position(1, 0);
        parentMap.put(finish, defaultStart);

        List<Position> path = ReconstructPath.reconstructPath(parentMap, defaultStart, finish, true);

        assertEquals(List.of(defaultStart, finish), path);
    }

    @Test
    @DisplayName("восстановление стандартного пути из нескольких шагов при наличии побочных ветвей")
    void shouldReconstructMultiStepPathIgnoringUnrelatedBranches() {
        Position p1 = new Position(1, 0);
        Position p2 = new Position(1, 1);
        Position p3 = new Position(2, 1);
        Position finish = new Position(2, 2);

        parentMap.put(p1, defaultStart);
        parentMap.put(p2, p1);
        parentMap.put(p3, p2);
        parentMap.put(finish, p3);

        parentMap.put(new Position(0, 1), defaultStart);
        parentMap.put(new Position(0, 2), new Position(0, 1));

        List<Position> path = ReconstructPath.reconstructPath(parentMap, defaultStart, finish, true);

        assertEquals(List.of(defaultStart, p1, p2, p3, finish), path);
    }

    @Test
    @DisplayName("разорванная цепочка в parentMap не приводит к падению")
    void shouldStopGracefullyWhenChainIsBroken() {
        Position mid = new Position(1, 1);
        Position finish = new Position(2, 1);

        parentMap.put(finish, mid);

        List<Position> path = ReconstructPath.reconstructPath(parentMap, defaultStart, finish, true);

        assertEquals(List.of(mid, finish), path);
    }

    @Test
    @DisplayName("finish равен null при found = true -> пустой список без исключения")
    void shouldReturnEmptyListWhenFinishIsNull() {
        List<Position> path = ReconstructPath.reconstructPath(parentMap, defaultStart, null, true);

        assertNotNull(path);
        assertTrue(path.isEmpty());
    }

    @Test
    @DisplayName("parentMap равен null при found = true и start != finish -> NullPointerException")
    void shouldThrowExceptionWhenParentMapIsNullAndPathRequired() {
        Position finish = new Position(2, 2);

        assertThrows(NullPointerException.class, () -> ReconstructPath.reconstructPath(null, defaultStart, finish, true));
    }
}