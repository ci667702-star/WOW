package com.example.JavaProject.domain.games.engine;

/** 무작위 값. 테스트에서는 정해진 값을 돌려주도록 바꿔 끼운다. */
public interface Dice {

    /** 1~100 */
    int rollPercent();

    /** 0 이상 bound 미만 */
    int pick(int bound);
}
