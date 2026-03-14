package rpg.server.modules;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import rpg.config.profile.Server;
import rpg.server.core.broadcast.listener.BroadcastListenerInvoke;
import rpg.server.core.broadcast.queue.BroadcastEventQueue;
import rpg.server.core.broadcast.queue.BroadcastQueue;

/**
 * Main event loop (ticker) for the RPG server. Consumes events from a queue and processes them in a
 * dedicated thread.
 */
@Component
@RequiredArgsConstructor
@Slf4j
@Server
public class GameServer implements Runnable {
  /**
   * This is responsible for coordinating the event processing by delegating to appropriate
   * listeners.
   */
  private final BroadcastListenerInvoke listenerInvoke;

  /**
   * The queue from which this game server loop will consume events. Events are taken from this
   * queue for processing in each "tick".
   */
  private final BroadcastQueue queue;

  /**
   * Flag to control the worker thread's execution loop. {@code volatile} ensures visibility across
   * threads.
   */
  private volatile boolean running = true;

  /** The dedicated thread where the event processing loop runs. */
  private Thread workerThread;

  /**
   * The maximum number of times an event will be retried after a processing failure. If an event's
   * retry count exceeds this value, it will be moved to a dead-letter mechanism or discarded. This
   * value is configurable via Spring's property system. Default is 3.
   */
  @Value("${game.server.event.max-retries:3}")
  private int maxRetries;

  /**
   * Starts the {@code GameServer} worker thread. Invoked automatically by Spring after bean
   * construction.
   */
  @PostConstruct
  public void start() {
    log.info("Starting GameServer...");
    workerThread = new Thread(this, "GameServer-Worker");
    workerThread.start();
  }

  /**
   * Signals the worker thread to stop gracefully. Invoked automatically by Spring before bean
   * destruction.
   */
  @PreDestroy
  public void stop() {
    log.info("Stopping GameServer...");
    this.running = false;

    if (workerThread != null) {
      workerThread.interrupt();

      try {
        // Wait up to 5 seconds for the thread to finish.
        workerThread.join(5000);
      } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
        log.warn("Stopped");
      }
    }
  }

  /**
   * The main execution loop for the worker thread. Continuously processes events from the queue
   * until stopped. Handles {@link InterruptedException} for shutdown and other {@link Exception}s
   * for processing failures.
   */
  @Override
  public void run() {
    while (running) {
      BroadcastEventQueue eventQueueItem = null;

      try {
        eventQueueItem = queue.take();

        log.info("Processing event (Tick): {}", eventQueueItem.getEvent().getHeader().getEvent());

        listenerInvoke.invoke(eventQueueItem.getEvent());
      }
      // Handles thread interruption, typically for graceful shutdown.
      catch (InterruptedException e) {
        this.running = false;
        Thread.currentThread().interrupt();
        log.warn("GameServer worker thread interrupted. Shutting down loop.");
      }
      // Handles any other exceptions during event retrieval or initial processing.
      catch (Exception e) {
        log.error("Error during event processing (Tick): {}", e.getMessage(), e);

        if (eventQueueItem != null) {
          handleFailedEvent(eventQueueItem);
        }
      }
    }

    log.info("GameServer worker thread stopped.");
  }

  /**
   * Handles events that failed during processing. Implement retry logic, dead-letter queue, or
   * other failure handling here.
   *
   * @param eventQueueItem The event item that failed to process.
   */
  private void handleFailedEvent(BroadcastEventQueue eventQueueItem) {
    if (eventQueueItem.getProcessing().getRetryCount() < maxRetries) {
      log.warn(
          "Re-enqueuing event '{}'. Current attempt: {}. Max retries: {}",
          eventQueueItem.getId(),
          eventQueueItem.getProcessing().getRetryCount(),
          maxRetries);

      eventQueueItem.getProcessing().incrementRetryCount();

      queue.next(eventQueueItem);
    } else {
      log.error(
          "Event '{}' reached maximum retry attempts ({}). Moving to dead-letter or discarding.",
          eventQueueItem.getId(),
          maxRetries);
    }
  }
}
