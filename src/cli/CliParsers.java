package cli;

import core.MemFs;

import java.util.Scanner;

public class CliParsers {
    private final MemFs fs;

    public CliParsers(MemFs fs) {
        this.fs = fs;
    }

    public void run() {
        @SuppressWarnings("resource")
        Scanner sc = new Scanner(System.in);

        while (sc.hasNextLine()) {
            String line = sc.nextLine();
            parseLine(line);
        }
    }

    public void parseLine(String line) {
        String[] args = splitArgs(line);

        if (args.length == 0) {
            return;
        }

        String command = args[0];
        try {
            switch (command) {
                case "MKDIR":
                    mkdir(args);
                    break;
                case "TOUCH":
                    touch(args);
                    break;
                case "LS":
                    ls(args);
                    break;
                case "INFO":
                    info(args);
                    break;
                case "FIND":
                    find(args);
                    break;
                case "RM":
                    rm(args);
                    break;
                case "LINK":
                    link(args);
                    break;
                default:
                    // 不需要报错
                    // System.out.println("unknown command: " + command);
                    break;
            }
        } catch (Exception e) {
            // 不需要报错
            // System.out.println("error: " + e.getMessage());
        }
    }

    private String[] splitArgs(String line) {
        return line.trim().isEmpty() ? new String[0] : line.trim().split("\\s+");
    }

    private void mkdir(String[] args) {
        if (args.length != 2) {
            throw new IllegalArgumentException("USAGE: MKDIR <PATH>");
        }

        String path = args[1];

        fs.mkdir(path);
    }

    private void touch(String[] args) {
        if (args.length != 3) {
            throw new IllegalArgumentException("USAGE: TOUCH <PATH> SIZE");
        }

        String path = args[1];
        long size = Long.parseLong(args[2]);

        fs.touch(path, size);
    }

    private void ls(String[] args) {
        if (args.length != 2) {
            throw new IllegalArgumentException("USAGE: LS <PATH>");
        }

        String path = args[1];

        for (String name : fs.ls(path)) {
            System.out.println(name);
        }
    }

    private void info(String[] args) {
        if (args.length != 2) {
            throw new IllegalArgumentException("USAGE: INFO <PATH>");
        }

        String path = args[1];

        System.out.println(fs.info(path));
    }

    private void find(String[] args) {
        if (args.length != 3) {
            throw new IllegalArgumentException("USAGE: FIND <PATH> <name>");
        }

        String path = args[1];
        String name = args[2];

        for (String file: fs.find(path, name)) {
            System.out.println(file);
        }
    }

    private void rm(String[] args) {
        if (args.length != 2) {
            throw new IllegalArgumentException("USAGE: RM <PATH>");
        }

        String path = args[1];

        fs.rm(path);
    }

    private void link(String[] args) {
        if (args.length != 3) {
            throw new IllegalArgumentException("USAGE: LINK  <srcPath> <dstPath>");
        }

        String srcPath = args[1];
        String dstPath = args[2];

        fs.link(srcPath, dstPath);
    }
}
