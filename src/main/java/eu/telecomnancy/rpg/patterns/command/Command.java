package eu.telecomnancy.rpg.patterns.command;

public interface Command {
    void execute();

    /**
     * Si une commande n’est pas annulable, elle peut throw UnsupportedOperationException.
     */
    default void undo() {
        throw new UnsupportedOperationException("Undo not supported");
    }
}