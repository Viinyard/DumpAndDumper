package dev.vinyard.dumpanddumper.dumper;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;

@Slf4j
@Service
public class CommandService {
    
    public record CommandResult(int exitCode, String stdout, String stderr) {}
    
    public CommandResult run(String... commands) throws IOException, InterruptedException {
        ProcessBuilder processBuilder = new ProcessBuilder(commands);
        
        Process process = processBuilder.start();
        
        StringBuilder out = new StringBuilder();
        StringBuilder err = new StringBuilder();
        
        Thread outThread = new Thread(() -> readStream(process.getInputStream(), out));
        Thread errThread = new Thread(() -> readStream(process.getErrorStream(), err));
        
        outThread.start();
        errThread.start();
        
        int exitCode = process.waitFor();
        
        outThread.join();
        errThread.join();
        
        return new CommandResult(exitCode, out.toString(), err.toString());
        
    }
    
    private void readStream(InputStream inputStream, StringBuilder stringBuilder) {
        try (BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
            String line;
            
            while ((line = bufferedReader.readLine()) != null)
                stringBuilder.append(line).append(System.lineSeparator());
        } catch (IOException e) {
            log.error("Error reading process stream", e);
        }
    }
}
