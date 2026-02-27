package com.repoanalyzer.springaishell.command;

import org.springaicommunity.agent.tools.FileSystemTools;
import org.springaicommunity.agent.tools.GlobTool;
import org.springaicommunity.agent.tools.GrepTool;
import org.springaicommunity.agent.tools.ShellTools;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.shell.command.annotation.Command;
import org.springframework.shell.command.annotation.Option;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Command
public class AnalyzeCommand {

    private final ChatClient repositoryAnalyzer;

    public AnalyzeCommand(@Qualifier("repositoryAnalyzer") ChatClient repositoryAnalyzer) {
        this.repositoryAnalyzer = repositoryAnalyzer;
    }

    @Command(command = "analyze", description = "Analyze a Git repository and generate spec documentation")
    public void analyze(
            @Option(longNames = "repo", shortNames = 'r',
                    description = "Path to the Git repository (defaults to current directory)")
            String repo,
            @Option(longNames = "output", shortNames = 'o',
                    description = "Output file path (defaults to .genie-cli/<repo-name>-spec.md in current directory)")
            String output
    ) {
        Path repoPath   = resolveRepoPath(repo);
        Path outputPath = resolveOutputPath(output, repoPath);

        var shellTools      = ShellTools.builder().build();
        var fileSystemTools = FileSystemTools.builder().build();
        var globTool        = GlobTool.builder().workingDirectory(repoPath).build();
        var grepTool        = GrepTool.builder().workingDirectory(repoPath).build();

        System.out.println("Analyzing: " + repoPath);
        System.out.println("Output:    " + outputPath);
        System.out.println();

        String userPrompt = """
                Analyze the Git repository at: %s

                Use the available tools to explore the repository — run git commands, read files, \
                search code — then generate a comprehensive specification document following the \
                git-spec-generator skill.

                Return the full spec as markdown. Do NOT write to any files; output the markdown directly.
                """.formatted(repoPath);

        var content = new StringBuilder();

        repositoryAnalyzer.prompt()
                .user(userPrompt)
                .tools(shellTools, fileSystemTools, globTool, grepTool)
                .stream()
                .content()
                .doOnNext(chunk -> {
                    System.out.print(chunk);
                    content.append(chunk);
                })
                .blockLast();

        System.out.println();

        try {
            Files.createDirectories(outputPath.getParent());
            Files.writeString(outputPath, content.toString());
            System.out.println("\nSpec written to: " + outputPath);
        } catch (IOException e) {
            System.err.println("\nFailed to write spec: " + e.getMessage());
            System.exit(1);
        }
    }

    private Path resolveRepoPath(String repo) {
        Path path = (repo != null)
                ? Paths.get(repo).toAbsolutePath()
                : Paths.get(System.getProperty("user.dir")).toAbsolutePath();

        if (!Files.isDirectory(path)) {
            System.err.println("Path does not exist or is not a directory: " + path);
            System.exit(1);
        }
        if (!Files.exists(path.resolve(".git"))) {
            System.err.println("Not a Git repository (no .git found): " + path);
            System.exit(1);
        }
        return path;
    }

    private Path resolveOutputPath(String output, Path repoPath) {
        if (output != null) {
            return Paths.get(output).toAbsolutePath();
        }
        String repoName = repoPath.getFileName().toString();
        return Paths.get(System.getProperty("user.dir"))
                .resolve(".genie-cli")
                .resolve(repoName + "-spec.md");
    }
}
