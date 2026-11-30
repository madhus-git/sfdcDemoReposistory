package com.example;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;

public class HtmlGenerator {

    public static void main(String[] args) throws IOException {
        Path outDir = Path.of(args.length > 0 ? args[0] : "site");
        Files.createDirectories(outDir);

        String html = """
            <!DOCTYPE html>
            <html lang="en">
            <head>
              <meta charset="UTF-8">
              <meta name="viewport" content="width=device-width, initial-scale=1">
              <title>Demo App</title>
              <style>
                body { font-family: sans-serif; display: flex; flex-direction: column;
                       align-items: center; justify-content: center; height: 100vh; margin: 0;
                       background: #f4f6f8; }
                h1 { color: #1f4e79; }
                p { color: #555; }
              </style>
            </head>
            <body>
              <h1>{{message}}</h1>
              <p>Built by GitHub Actions at {{time}}</p>
            </body>
            </html>
            """
            .replace("{{message}}", App.greet("GitHub Actions"))
            .replace("{{time}}", Instant.now().toString());

        Files.writeString(outDir.resolve("index.html"), html, StandardCharsets.UTF_8);
        System.out.println("Generated " + outDir.resolve("index.html"));
    }
}