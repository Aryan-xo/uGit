package ugit;

import ugit.commands.*;

import java.io.IOException;

public class Main {
    public static void main(String[] args) {
        if (args.length == 0) {
            System.err.println("Usage: ugit <command> [<args>]");
            return;
        }

        String command = args[0];
        try {
            switch (command) {
                case "init":
                    InitCommand.execute();
                    break;
                case "hash-object":
                    HashObjectCommand.execute(args);
                    break;
                case "cat-file":
                    CatFileCommand.execute(args);
                    break;
                case "add":
                    AddCommand.execute(args);
                    break;
                case "write-tree":
                    WriteTreeCommand.execute();
                    break;
                case "commit":
                    CommitCommand.execute(args);
                    break;
                case "log":
                    LogCommand.execute();
                    break;
                case "branch":
                    BranchCommand.execute(args);
                    break;
                case "status":
                    StatusCommand.execute();
                    break;
                case "checkout":
                    CheckoutCommand.execute(args);
                    break;
                default:
                    System.err.println("ugit: '" + command + "' is not a ugit command.");
            }
        } catch (IOException e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        } catch (IllegalArgumentException e) {
            System.err.println("Error: " + e.getMessage());
        }
    }
}
