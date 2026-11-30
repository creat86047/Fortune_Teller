package com.example.fortuneteller.engine;

import com.example.fortuneteller.model.CoinResult;
import java.util.Random;

public class CoinTossEngine {
    private static final Random random = new Random();

    /**
     * Perform a random toss of 3 coins (0 = tails, 1 = heads) for a specified line position (1~6).
     */
    public static CoinResult tossCoins(int linePosition) {
        int coin1 = random.nextInt(2);
        int coin2 = random.nextInt(2);
        int coin3 = random.nextInt(2);
        return new CoinResult(linePosition, coin1, coin2, coin3);
    }

    /**
     * Derive original 6-bit binary code from 6 coin results (line 1 to line 6).
     * 7(少陽) or 9(老陽) -> '1' (陽爻)
     * 6(老陰) or 8(少陰) -> '0' (陰爻)
     */
    public static String getOriginalBinaryCode(CoinResult[] coinResults) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 6; i++) {
            int total = coinResults[i].getTotalValue();
            if (total == 7 || total == 9) {
                sb.append("1");
            } else {
                sb.append("0");
            }
        }
        return sb.toString();
    }

    /**
     * Derive changed 6-bit binary code from 6 coin results (line 1 to line 6).
     * Moving lines flip:
     * 6(老陰) -> 陽爻 ('1')
     * 9(老陽) -> 陰爻 ('0')
     * 7(少陽) -> 陽爻 ('1')
     * 8(少陰) -> 陰爻 ('0')
     */
    public static String getChangedBinaryCode(CoinResult[] coinResults) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 6; i++) {
            int total = coinResults[i].getTotalValue();
            if (total == 6 || total == 7) {
                sb.append("1");
            } else {
                sb.append("0");
            }
        }
        return sb.toString();
    }

    /**
     * Check if there is any moving line among the 6 tosses.
     */
    public static boolean hasMovingLines(CoinResult[] coinResults) {
        for (int i = 0; i < 6; i++) {
            if (coinResults[i].isMoving()) {
                return true;
            }
        }
        return false;
    }
}
