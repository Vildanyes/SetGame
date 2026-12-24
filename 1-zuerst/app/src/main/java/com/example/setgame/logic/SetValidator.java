package com.example.setgame.logic;

import com.example.setgame.model.Card;
import java.util.ArrayList;
import java.util.List;


public class SetValidator {

    private SetValidator() {}

    public static boolean isValidSet(Card a, Card b, Card c) {
        return ok(a.count.ordinal(),  b.count.ordinal(),  c.count.ordinal())
            && ok(a.shape.ordinal(),  b.shape.ordinal(),  c.shape.ordinal())
            && ok(a.fill.ordinal(),   b.fill.ordinal(),   c.fill.ordinal())
            && ok(a.color.ordinal(),  b.color.ordinal(),  c.color.ordinal());
    }

    private static boolean ok(int x, int y, int z) { return (x + y + z) % 3 == 0; }


    public static int[] findAnySet(List<Card> cards) {
        int n = cards.size();
        for (int i = 0; i < n - 2; i++)
            for (int j = i + 1; j < n - 1; j++)
                for (int k = j + 1; k < n; k++)
                    if (isValidSet(cards.get(i), cards.get(j), cards.get(k)))
                        return new int[]{i, j, k};
        return null;
    }

    public static List<int[]> findAllSets(List<Card> cards) {
        List<int[]> result = new ArrayList<>();
        int n = cards.size();
        for (int i = 0; i < n - 2; i++)
            for (int j = i + 1; j < n - 1; j++)
                for (int k = j + 1; k < n; k++)
                    if (isValidSet(cards.get(i), cards.get(j), cards.get(k)))
                        result.add(new int[]{i, j, k});
        return result;
    }
}
