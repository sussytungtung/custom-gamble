package dev.customgamble.game;

import dev.customgamble.CustomGambleClient;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Random;

public final class BlackjackGame {
    public record Card(String rank, String suit) {
        public int value() {
            if (rank.equals("A")) return 11;
            if (rank.equals("K") || rank.equals("Q") || rank.equals("J")) return 10;
            return Integer.parseInt(rank);
        }
        @Override public String toString() { return rank + suit; }
    }

    private final Random random = new Random();
    private final List<Card> deck = new ArrayList<>();
    public final List<Card> playerHand = new ArrayList<>();
    public final List<Card> dealerHand = new ArrayList<>();
    public String playerName = "";
    public long bet = 2_000_000L;
    public String status = "Waiting for a player";
    public String result = "";
    public boolean roundActive;
    public boolean playerStanding;
    public long roundsPlayed;
    public long wins;
    public long losses;
    public long pushes;

    public void setBet(long amount) { if (amount > 0) bet = amount; }

    public void deal(String player) {
        playerName = player == null ? "" : player.trim();
        if (playerName.isBlank()) { status = "Enter the player's Twitch name first"; return; }
        deck.clear(); playerHand.clear(); dealerHand.clear();
        String[] suits = {"♠", "♥", "♦", "♣"};
        String[] ranks = {"A","2","3","4","5","6","7","8","9","10","J","Q","K"};
        for (String suit : suits) for (String rank : ranks) deck.add(new Card(rank, suit));
        Collections.shuffle(deck, random);
        playerHand.add(draw()); playerHand.add(draw());
        dealerHand.add(draw()); dealerHand.add(draw());
        roundActive = true; playerStanding = false; result = "";
        status = "Waiting for " + playerName + " to type !hit or !stand";
        if (score(playerHand) == 21) stand();
    }

    public void onChat(String author, String message) {
        if (!roundActive || !author.equalsIgnoreCase(playerName)) return;
        String command = message.trim().toLowerCase(Locale.ROOT);
        if (command.equals("!hit")) hit();
        else if (command.equals("!stand")) stand();
    }

    public void hit() {
        if (!roundActive || playerStanding) return;
        playerHand.add(draw());
        int score = score(playerHand);
        if (score > 21) settle("Bust — dealer wins", "loss");
        else if (score == 21) stand();
        else status = playerName + " hit: " + score;
    }

    public void stand() {
        if (!roundActive || playerStanding) return;
        playerStanding = true;
        while (score(dealerHand) < 17) dealerHand.add(draw());
        int p = score(playerHand), d = score(dealerHand);
        if (d > 21 || p > d) settle("Blackjack wins — " + playerName, "win");
        else if (p == d) settle("Push — bet returned", "push");
        else settle("Dealer wins", "loss");
    }

    private void settle(String text, String kind) {
        roundActive = false; result = text; status = text; roundsPlayed++;
        if (kind.equals("win")) wins++;
        else if (kind.equals("loss")) losses++;
        else pushes++;
    }

    public void dealerHit() {
        if (!roundActive) { status = "No active hand"; return; }
        dealerHand.add(draw());
        if (score(dealerHand) > 21) settle("Dealer busts — " + playerName + " wins", "win");
        else status = "Dealer hit: " + score(dealerHand);
    }

    public void dealerStand() {
        if (!roundActive) { status = "No active hand"; return; }
        playerStanding = true;
        while (score(dealerHand) < 17) dealerHand.add(draw());
        int p = score(playerHand), d = score(dealerHand);
        if (d > 21 || p > d) settle("Blackjack wins — " + playerName, "win");
        else if (p == d) settle("Push — bet returned", "push");
        else settle("Dealer wins", "loss");
    }

    public int playerScore() { return score(playerHand); }
    public int dealerScore() { return score(dealerHand); }

    public void tick() { }
    private Card draw() { return deck.isEmpty() ? new Card("A", "♠") : deck.remove(deck.size() - 1); }
    public static int score(List<Card> cards) {
        int total = 0, aces = 0;
        for (Card c : cards) { total += c.value(); if (c.rank().equals("A")) aces++; }
        while (total > 21 && aces-- > 0) total -= 10;
        return total;
    }
}
