package com.example.setgame.model;


public class Card {

    public enum Count  { ONE, TWO, THREE }
    public enum Shape  { OVAL, SQUIGGLE, DIAMOND }
    public enum Fill   { SOLID, STRIPED, OPEN }
    public enum Color  { RED, GREEN, PURPLE }

    public final Count count;
    public final Shape shape;
    public final Fill  fill;
    public final Color color;
    public final int   id;

    public Card(int id, Count count, Shape shape, Fill fill, Color color) {
        this.id    = id;
        this.count = count;
        this.shape = shape;
        this.fill  = fill;
        this.color = color;
    }

    /** assets/cards/ ->: s[count][shape][fill][color].png */
    public String getImageFileName() {
        return "s" + count.ordinal() + shape.ordinal() + fill.ordinal() + color.ordinal() + ".png";
    }

    @Override
    public String toString() {
        return "Card{" + count + "," + shape + "," + fill + "," + color + "}";
    }
}
