package com.repoanalyzer.springaishell.command;

import org.springframework.core.io.ClassPathResource;
import org.springframework.shell.command.annotation.Command;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Command(command = "install", description = "Install genie-cli skills into the current project")
public class InstallSkillsCommand {

    private static final String SKILL_SOURCE      = "dist/SKILL.md";
    private static final String SKILL_TARGET_DIR  = ".claude/skills/genie-cli";
    private static final String SKILL_TARGET_FILE = "SKILL.md";

    @Command(command = "skills", description = "Install SKILL.md into .claude/skills/genie-cli/")
    public void installSkills() {
        Path cwd        = Paths.get(System.getProperty("user.dir"));
        Path skillsDir  = cwd.resolve(SKILL_TARGET_DIR);
        Path skillFile  = skillsDir.resolve(SKILL_TARGET_FILE);

        try {
            // Create .claude/skills/genie-cli/ if it doesn't exist
            if (!Files.exists(skillsDir)) {
                Files.createDirectories(skillsDir);
                System.out.println("📁  Created: " + cwd.relativize(skillsDir));
            } else {
                System.out.println("📁  Found existing: " + cwd.relativize(skillsDir));
            }

            // Copy SKILL.md from classpath into the target directory
            ClassPathResource resource = new ClassPathResource(SKILL_SOURCE);
            try (InputStream in = resource.getInputStream()) {
                Files.copy(in, skillFile, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            }

            System.out.println("✅  Skill installed: " + cwd.relativize(skillFile));
            System.out.println();
            System.out.println("  You can now use the genie-cli skill in Claude Code or any");
            System.out.println("  Spring AI agent pointing at this project directory.");
            System.out.println();

        } catch (IOException e) {
            System.err.println("\n❌  Failed to install skill: " + e.getMessage());
            System.exit(1);
        }
    }
}
