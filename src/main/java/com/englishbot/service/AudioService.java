package com.englishbot.service;

import com.englishbot.config.AppProperties;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class AudioService {
    private final AppProperties properties;

    public Path convertOggToWav(Path inputOgg) throws IOException, InterruptedException {
        Path output = Files.createTempFile("voice", ".wav");
        List<String> command = buildOggToWavCommand(inputOgg, output);
        runFfmpeg(command);
        return output;
    }

    public Path convertToOpus(Path inputAudio) throws IOException, InterruptedException {
        Path output = Files.createTempFile("voice", ".ogg");
        List<String> command = buildToOpusCommand(inputAudio, output);
        runFfmpeg(command);
        return output;
    }

    public List<String> buildOggToWavCommand(Path input, Path output) {
        List<String> command = new ArrayList<>();
        command.add(properties.getFfmpeg().getBinaryPath());
        command.add("-y");
        command.add("-i");
        command.add(input.toString());
        command.add("-ar");
        command.add("16000");
        command.add("-ac");
        command.add("1");
        command.add(output.toString());
        return command;
    }

    public List<String> buildToOpusCommand(Path input, Path output) {
        List<String> command = new ArrayList<>();
        command.add(properties.getFfmpeg().getBinaryPath());
        command.add("-y");
        command.add("-i");
        command.add(input.toString());
        command.add("-c:a");
        command.add("libopus");
        command.add("-b:a");
        command.add("32k");
        command.add("-vbr");
        command.add("on");
        command.add(output.toString());
        return command;
    }

    private void runFfmpeg(List<String> command) throws IOException, InterruptedException {
        ProcessBuilder builder = new ProcessBuilder(command);
        builder.redirectErrorStream(true);
        Process process = builder.start();
        boolean finished = process.waitFor(properties.getFfmpeg().getTimeoutSeconds(), TimeUnit.SECONDS);
        if (!finished) {
            process.destroyForcibly();
            throw new IOException("ffmpeg timed out after " + properties.getFfmpeg().getTimeoutSeconds() + "s");
        }
        int exitCode = process.exitValue();
        if (exitCode != 0) {
            throw new IOException("ffmpeg failed with exit code " + exitCode);
        }
        log.info("ffmpeg completed in {}s", Duration.ofMillis(process.info().totalCpuDuration().orElse(Duration.ZERO).toMillis()).toSeconds());
    }

    public void safeDelete(Path path) {
        if (path == null) {
            return;
        }
        try {
            Files.deleteIfExists(path);
        } catch (IOException ex) {
            log.warn("Failed to delete temp file {}", path, ex);
        }
    }
}
