package com.example.setgame;

import com.example.setgame.logic.SetValidator;
import com.example.setgame.model.Card;
import org.junit.Test;
import static org.junit.Assert.*;

public class SetValidatorTest {

    private Card c(Card.Count cnt, Card.Shape sh, Card.Fill fi, Card.Color col) {
        return new Card(0, cnt, sh, fi, col);
    }

    @Test public void allSame_valid() {
        Card a = c(Card.Count.ONE, Card.Shape.OVAL, Card.Fill.SOLID, Card.Color.RED);
        assertTrue(SetValidator.isValidSet(a, a, a));
    }

    @Test public void allDifferent_valid() {
        Card a = c(Card.Count.ONE,   Card.Shape.OVAL,     Card.Fill.SOLID,   Card.Color.RED);
        Card b = c(Card.Count.TWO,   Card.Shape.SQUIGGLE, Card.Fill.STRIPED, Card.Color.GREEN);
        Card cc = c(Card.Count.THREE, Card.Shape.DIAMOND,  Card.Fill.OPEN,    Card.Color.PURPLE);
        assertTrue(SetValidator.isValidSet(a, b, cc));
    }

    @Test public void twoSameOneOther_invalid() {
        Card a = c(Card.Count.ONE, Card.Shape.OVAL, Card.Fill.SOLID, Card.Color.RED);
        Card b = c(Card.Count.ONE, Card.Shape.OVAL, Card.Fill.SOLID, Card.Color.RED);
        Card cc = c(Card.Count.TWO, Card.Shape.OVAL, Card.Fill.SOLID, Card.Color.RED);
        assertFalse(SetValidator.isValidSet(a, b, cc));
    }

    @Test public void onlyColorDifferent_valid() {
        Card a = c(Card.Count.TWO, Card.Shape.DIAMOND, Card.Fill.OPEN, Card.Color.RED);
        Card b = c(Card.Count.TWO, Card.Shape.DIAMOND, Card.Fill.OPEN, Card.Color.GREEN);
        Card cc = c(Card.Count.TWO, Card.Shape.DIAMOND, Card.Fill.OPEN, Card.Color.PURPLE);
        assertTrue(SetValidator.isValidSet(a, b, cc));
    }
}
