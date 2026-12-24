package com.example.setgame;

import com.example.setgame.model.Card;
import com.example.setgame.model.Deck;
import org.junit.Test;
import java.util.HashSet;
import java.util.Set;
import static org.junit.Assert.*;

public class DeckTest {

    @Test public void deckHas81Cards() { assertEquals(81, new Deck().remaining()); }

    @Test public void allCardsUnique() {
        Deck deck = new Deck();
        Set<String> seen = new HashSet<>();
        while (!deck.isEmpty()) {
            Card c = deck.deal();
            assertTrue(seen.add(c.count + "_" + c.shape + "_" + c.fill + "_" + c.color));
        }
        assertEquals(81, seen.size());
    }

    @Test public void dealReducesCount() {
        Deck deck = new Deck(); deck.deal(12);
        assertEquals(69, deck.remaining());
    }

    @Test public void emptyDeckReturnsNull() {
        Deck deck = new Deck(); deck.deal(81);
        assertNull(deck.deal());
    }
}
