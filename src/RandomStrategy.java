import java.util.concurrent.ThreadLocalRandom;

public class RandomStrategy implements Strategy {
    @Override
    public String getMove(String playerMove) {
        int r = ThreadLocalRandom.current().nextInt(3);
        return r == 0 ? "R" : r == 1 ? "P" : "S";
    }
}
