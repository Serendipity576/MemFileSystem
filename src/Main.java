import cli.CliParsers;
import fs.MemFs;

public class Main {
    public static void main(String[] args) {
        MemFs fs = new MemFs();
        fs.init();

        CliParsers cli = new CliParsers(fs);
        cli.run();
    }
}
