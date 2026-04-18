package cli;

import java.util.Scanner;

import fs.MemFs;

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
                case "TREE":
                    tree(args);
                    break;
                default:
                    // 暂时不需要报错
                    // System.out.println("unknown command: " + command);
                    break;
            }
        } catch (Exception e) {
            // 暂时不需要报错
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
        long size = Long.valueOf(args[2]);

        fs.touch(path, size);
    }

    private void ls(String[] args) {
        if (args.length != 2) {
            throw new IllegalArgumentException("USAGE: LS <PATH>");
        }

        String path = args[1];

        fs.ls(path);
    }

    private void info(String[] args) {
        if (args.length != 2) {
            throw new IllegalArgumentException("USAGE: INFO <PATH>");
        }

        String path = args[1];

        fs.info(path);
    }

    private void tree(String[] args) {
        if (args.length != 2) {
            throw new IllegalArgumentException("USAGE: TREE <PATH>");
        }

        String path = args[1];

        fs.tree(path);
    }
}