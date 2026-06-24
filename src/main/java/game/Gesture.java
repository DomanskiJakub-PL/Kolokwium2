package game;

public enum Gesture {
    ROCK, PAPER, SCISSORS;

    public static Gesture fromString(String s) {
        return switch (s) {
            case "r" -> ROCK;
            case "p" -> PAPER;
            case "s" -> SCISSORS;
            default -> throw new IllegalArgumentException();
        };
    }

    public int compareWith(Gesture other) {
        if (this == other) return 0;
        if ((this == ROCK && other == SCISSORS) ||
                (this == PAPER && other == ROCK) ||
                (this == SCISSORS && other == PAPER)) {
            return 1;
        }
        return -1;
    }
}