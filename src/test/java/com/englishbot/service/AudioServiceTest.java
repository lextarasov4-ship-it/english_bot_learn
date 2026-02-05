package com.englishbot.service;

import com.englishbot.config.AppProperties;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class AudioServiceTest {

    @Test
    void buildsOggToWavCommand() {
        AppProperties properties = new AppProperties();
        properties.getFfmpeg().setBinaryPath("ffmpeg");
        AudioService service = new AudioService(properties);

        List<String> command = service.buildOggToWavCommand(Path.of("input.ogg"), Path.of("output.wav"));

        assertThat(command).containsExactly(
                "ffmpeg", "-y", "-i", "input.ogg", "-ar", "16000", "-ac", "1", "output.wav"
        );
    }

    @Test
    void buildsOpusCommand() {
        AppProperties properties = new AppProperties();
        properties.getFfmpeg().setBinaryPath("ffmpeg");
        AudioService service = new AudioService(properties);

        List<String> command = service.buildToOpusCommand(Path.of("input.mp3"), Path.of("output.ogg"));

        assertThat(command).containsExactly(
                "ffmpeg", "-y", "-i", "input.mp3", "-c:a", "libopus", "-b:a", "32k", "-vbr", "on", "output.ogg"
        );
    }
}
