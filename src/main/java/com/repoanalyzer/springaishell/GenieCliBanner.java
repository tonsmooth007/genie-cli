package com.repoanalyzer.springaishell;

public class GenieCliBanner {
    private static final String VERSION = "0.1.0";

    public static void print() {
        System.out.println("""
                
                  ██████╗ ███████╗███╗   ██╗██╗███████╗
                 ██╔════╝ ██╔════╝████╗  ██║██║██╔════╝
                 ██║  ███╗█████╗  ██╔██╗ ██║██║█████╗  
                 ██║   ██║██╔══╝  ██║╚██╗██║██║██╔══╝  
                 ╚██████╔╝███████╗██║ ╚████║██║███████╗
                  ╚═════╝ ╚══════╝╚═╝  ╚═══╝╚═╝╚══════╝
                              ▄▄▄▄▄▄▄▄▄▄▄▄▄
                              ▌  C L I    ▐
                              ▀▀▀▀▀▀▀▀▀▀▀▀▀
                
                """);

        System.out.printf("  AI-Powered Spec Documentation Generator  ✨  v%s%n", VERSION);
        System.out.println();
        System.out.println("  Usage:");
        System.out.println("    genie-cli analyze --repo <path>   Analyze a Git repository");
        System.out.println("    genie-cli analyze                 Use current directory");
        System.out.println("    genie-cli analyze --output        Write to .genie-cli/generated-spec.md");
        System.out.println("    genie-cli install skills          Install SKILL.md into current project");
        System.out.println();
        System.out.println("  Options:");
        System.out.println("    -r, --repo <path>   Path to the target Git repository");
        System.out.println("    -o, --output        Confirm output file generation");
        System.out.println();
    }
}
