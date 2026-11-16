package com.example.JavaProject.domain.games.engine;

import org.springframework.stereotype.Component;

import java.util.concurrent.ThreadLocalRandom;

@Component
public class RandomDice implements Dice {

    @Override
    public int rollPercent() {
        return ThreadLocalRandom.current().nextInt(1, 101);
    }

    @Override
    public int pick(int bound) {
        return ThreadLocalRandom.current().nextInt(bound);
    }
}
