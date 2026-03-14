package rpg.server.core.broadcast.queue;

import java.util.concurrent.BlockingDeque;
import java.util.concurrent.LinkedBlockingDeque;
import lombok.Getter;
import org.springframework.stereotype.Service;
import rpg.config.profile.Server;

@Service
@Getter
@Server
public class BroadcastQueue {

  /**
   * Bounded queue holding the pending game events. Capacity is limited to 100 elements; producers
   * will block when it is full.
   */
  private final BlockingDeque<BroadcastEventQueue> queue = new LinkedBlockingDeque<>(100);

  /**
   * Attempts to add a new {@link BroadcastEventQueue} to the queue.
   *
   * @param event the event to enqueue
   * @return {@code true} if the event was accepted and enqueued
   */
  public boolean add(BroadcastEventQueue event) {
    try {
      // May block if the queue is full (capacity reached).
      queue.putLast(event);
      return true;
    } catch (InterruptedException e) {
      // Restore the interrupt flag and clean up the id from the set
      Thread.currentThread().interrupt();
      return false;
    }
  }

  /**
   * Retrieves and removes the next {@link BroadcastEventQueue} from the queue, blocking if
   * necessary until an element becomes available.
   */
  public BroadcastEventQueue take() throws InterruptedException {
    return queue.take();
  }

  /**
   * Returns the current number of events in the queue.
   *
   * @return the queue size
   */
  public int size() {
    return queue.size();
  }

  /**
   * Schedules the given event to be processed as soon as possible, before any other events
   * currently waiting in the queue.
   */
  public void next(BroadcastEventQueue event) {
    try {
      queue.putFirst(event);
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
    }
  }
}
