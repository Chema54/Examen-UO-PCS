/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package project.common.util;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.logging.ConsoleHandler;
import java.util.logging.FileHandler;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;

/**
 *
 * @author josem
 */
public class SystemLogger {

    private static FileHandler fileHandler;

    private SystemLogger() {
    }

    public static void configure() throws IOException {
        Files.createDirectories(Paths.get("logs"));
        Logger rootLogger = Logger.getLogger("");
        rootLogger.setLevel(Level.ALL);
        fileHandler = new FileHandler("logs/system-%g.log", 1024 * 1024, 5, true);
        fileHandler.setFormatter(new SimpleFormatter());
        fileHandler.setLevel(Level.ALL);
        rootLogger.addHandler(fileHandler);
        ConsoleHandler consoleHandler = new ConsoleHandler();
        consoleHandler.setLevel(Level.WARNING);
        rootLogger.addHandler(consoleHandler);
    }

    public static Logger getLogger(Class<?> clazz) {
        return Logger.getLogger(clazz.getName());
    }
    
}
