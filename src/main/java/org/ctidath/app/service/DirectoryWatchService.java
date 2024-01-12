package org.ctidath.app.service;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

//@Service
public class DirectoryWatchService {

    private static final int MAX_QUEUE = 50;

    private final Path watchDir = Paths.get("/path/to/watch");

    private final List<String> fileQueue = new ArrayList<>();
    private final AtomicBoolean running = new AtomicBoolean(true);

    private WatchService watchService;
    private Thread watchThread;

    @PostConstruct
    public void start() throws IOException {
        this.watchService = FileSystems.getDefault().newWatchService();

        watchDir.register(
                watchService,
                StandardWatchEventKinds.ENTRY_CREATE
        );

        watchThread = new Thread(this::processEvents, "directory-watch-thread");
        watchThread.start();
    }

    private void processEvents() {
        try {
            while (running.get()) {
                WatchKey key = watchService.take();

                for (WatchEvent<?> event : key.pollEvents()) {

                    if (event.kind() == StandardWatchEventKinds.OVERFLOW) {
                        continue;
                    }

                    Path relativePath = (Path) event.context();
                    Path fullPath = watchDir.resolve(relativePath);

                    if (Files.isDirectory(fullPath)) {
                        handleNewDirectory(fullPath);
                    } else {
                        handleNewFile(fullPath);
                    }
                }

                boolean valid = key.reset();
                if (!valid) {
                    break;
                }
            }
        } catch (InterruptedException ignored) {
            Thread.currentThread().interrupt();
        } finally {
            closeWatcher();
        }
    }

    private synchronized void handleNewFile(Path file) {
        if (fileQueue.size() >= MAX_QUEUE) {
            stopCrawl();
            return;
        }

        fileQueue.add(file.getFileName().toString());

        if (fileQueue.size() >= MAX_QUEUE) {
            stopCrawl();
        }
    }

    private void handleNewDirectory(Path directory) {
        // Optional: register subdirectories recursively if required
        // Or just log/ignore
    }

    public synchronized List<String> getQueuedFiles() {
        return List.copyOf(fileQueue);
    }

    public synchronized void stopCrawl() {
        if (running.compareAndSet(true, false)) {
            closeWatcher();
            // Any additional shutdown logic here
        }
    }

    @PreDestroy
    public void shutdown() {
        stopCrawl();
    }

    private void closeWatcher() {
        try {
            if (watchService != null) {
                watchService.close();
            }
        } catch (IOException ignored) {
        }
    }
}

