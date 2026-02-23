public interface Strategy {
    String getMove(String playerMove);
    default String getName() {
        return getClass().getSimpleName();
    }
}
