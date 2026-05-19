import cli.CliParsers;
import core.MemFs;

public class Main {
    public static void main(String[] args) {
        MemFs fs = new MemFs();

        CliParsers cli = new CliParsers(fs);
        cli.run();
    }
}
