package queue;

import com.google.gson.Gson;
import com.google.gson.JsonPrimitive;
import com.google.gson.annotations.SerializedName;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class Main {
    private static class Command {
        @SerializedName(value = "op", alternate = {"cmd", "command"})
        String op;
        JsonPrimitive id;
        long urgency;
        long work;
    }

    public static void main(String[] args) throws IOException {
        try (BufferedReader reader = args.length == 0
                ? new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8))
                : Files.newBufferedReader(Path.of(args[0]))) {
            run(reader, System.out);
        }
    }

    static void run(BufferedReader reader, PrintStream out) throws IOException {
        Gson gson = new Gson();
        JobQueue queue = new JobQueue();
        String line;
        while ((line = reader.readLine()) != null) {
            if (line.isBlank()) {
                continue;
            }
            Command command = gson.fromJson(line, Command.class);
            switch (command.op) {
                case "ADD" -> queue.add(command.id.toString(), command.urgency, command.work);
                case "CHANGE" -> queue.change(command.id.toString(), command.urgency, command.work);
                case "TAKE" -> out.println(queue.take());
                default -> throw new IllegalArgumentException("Неизвестная команда: " + command.op);
            }
        }
    }
}
