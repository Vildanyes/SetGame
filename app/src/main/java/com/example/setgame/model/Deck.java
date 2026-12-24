package com.example.setgame.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Creates, shuffles, and deals the 81-card SET deck.
 * id = count*27 + shape*9 + fill*3 + color  →  81 unique cards
 */
public class Deck {

    private final List<Card> cards = new ArrayList<>(81);

    public Deck() {
        int id = 0;
        for (Card.Count count : Card.Count.values())
            for (Card.Shape shape : Card.Shape.values())
                for (Card.Fill fill : Card.Fill.values())
                    for (Card.Color color : Card.Color.values())
                        cards.add(new Card(id++, count, shape, fill, color));
        Collections.shuffle(cards);
    }


    public Card deal() {
        return cards.isEmpty() ? null : cards.remove(cards.size() - 1);
    }


    public List<Card> deal(int count) {
        List<Card> dealt = new ArrayList<>();
        for (int i = 0; i < count && !cards.isEmpty(); i++) dealt.add(deal());
        return dealt;
    }

    public int  remaining() { return cards.size(); }
    public boolean isEmpty() { return cards.isEmpty(); }
}
