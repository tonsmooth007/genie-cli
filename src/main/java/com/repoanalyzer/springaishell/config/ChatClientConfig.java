package com.repoanalyzer.springaishell.config;

import org.springaicommunity.agent.tools.SkillsTool;
import org.springaicommunity.agent.utils.AgentEnvironment;
import org.springframework.ai.anthropic.AnthropicChatOptions;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

@Configuration
public class ChatClientConfig {

    @Bean(name = "repositoryAnalyzer")
    public ChatClient repositoryAnalyzer(ChatClient.Builder builder) throws IOException {
        // SkillsTool.Builder reads via JarFile and cannot handle Spring Boot's nested: URL protocol.
        // Extract the bundled SKILL.md to a temp directory so addSkillsDirectory() reads it from
        // the real filesystem instead.
        Path skillsDir = Files.createTempDirectory("genie-cli-skills-");
        Files.copy(
                new ClassPathResource(".claude/skills/repo-analyzer/SKILL.md").getInputStream(),
                skillsDir.resolve("SKILL.md")
        );

        var skillsTool = SkillsTool.builder()
                .addSkillsDirectory(skillsDir.toString())
                .build();

        String systemPrompt = new ClassPathResource("prompt/MAIN_AGENT_SYSTEM_PROMPT_V2.md")
                .getContentAsString(StandardCharsets.UTF_8)
                .replace("{" + AgentEnvironment.ENVIRONMENT_INFO_KEY + "}", AgentEnvironment.info())
                .replace("{" + AgentEnvironment.AGENT_MODEL_KEY + "}", "claude-sonnet-4-6")
                .replace("{" + AgentEnvironment.AGENT_MODEL_KNOWLEDGE_CUTOFF_KEY + "}", "August 2025")
                .replace("{" + AgentEnvironment.GIT_STATUS_KEY + "}", AgentEnvironment.gitStatus());

        var options = AnthropicChatOptions.builder()
                .model("claude-sonnet-4-6")
                .maxTokens(8500)
                .build();

        return builder
                .defaultSystem(systemPrompt)
                .defaultOptions(options)
                .defaultToolCallbacks(skillsTool)
                .build();
    }
}
