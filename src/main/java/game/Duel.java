package game;

public class Duel {
    private Player player1;
    private Player player2;
    private Gesture gesture1;
    private Gesture gesture2;
    private Runnable onEnd;

    public record Result(Player winner, Player loser) {}

    public Duel(Player player1, Player player2) {
        this.player1 = player1;
        this.player2 = player2;
        this.player1.enterDuel(this);
        this.player2.enterDuel(this);
    }

    public void setOnEnd(Runnable onEnd) {
        this.onEnd = onEnd;
    }

    public void handleGesture(Player player, Gesture gesture) {
        if (player == player1) {
            gesture1 = gesture;
        } else if (player == player2) {
            gesture2 = gesture;
        }

        if (gesture1 != null && gesture2 != null && onEnd != null) {
            onEnd.run();
        }
    }

    public Result evaluate() {
        if (gesture1 == null || gesture2 == null) {
            return null;
        }

        int comparison = gesture1.compareWith(gesture2);
        Result result = null;

        if (comparison == 1) {
            result = new Result(player1, player2);
        } else if (comparison == -1) {
            result = new Result(player2, player1);
        }

        player1.leaveDuel();
        player2.leaveDuel();

        return result;
    }
}