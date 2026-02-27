package com.repoanalyzer.springaishell;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.shell.command.annotation.CommandScan;

import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

@SpringBootApplication
@CommandScan("com.repoanalyzer.springaishell.command")
public class SpringAiShellApplication {

	public static void main(String[] args) {
		System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));
		System.setErr(new PrintStream(System.err, true, StandardCharsets.UTF_8));

		if (args.length == 0) {
			GenieCliBanner.print();
			return;
		}
		SpringApplication.run(SpringAiShellApplication.class, args);
	}
}
