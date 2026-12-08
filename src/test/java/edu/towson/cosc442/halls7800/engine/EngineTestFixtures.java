package edu.towson.cosc442.halls7800.engine;

import edu.towson.cosc442.halls7800.entity.Monster;
import edu.towson.cosc442.halls7800.entity.MonsterType;
import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.world.Position;

final class EngineTestFixtures {

    static final long SEED = 421337L;
    static final String[] OPEN_FLOOR = {
        "#########",
        "#@......#",
        "#.......#",
        "#.......#",
        "#########"
    };

    private EngineTestFixtures() {
    }

    static GameSession newGame() {
        return newGame(OPEN_FLOOR);
    }

    static GameSession newGame(String... layout) {
        return new GameSession(SEED, new FixedFloorSource().add("Test floor", layout), "Tester");
    }

    static Monster addMonster(GameSession game, MonsterType type, Position position, boolean asleep) {
        Monster monster = new Monster(type, position, asleep);
        game.addMonster(monster);
        return monster;
    }
}
