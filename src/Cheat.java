public class Cheat implements Strategy {
    public String getMove(String playerMove) {
        if (playerMove == null) return randomFallback();
        switch (playerMove) {
            case "R": return "P";
            case "P": return "S";
            case "S": return "R";
            default: return randomFallback();
        }
    }

    private String randomFallback() {
        int r = (int)(Math.random() * 3);
        return r == 0 ? "R" : r == 1 ? "P" : "S";
    }
}
