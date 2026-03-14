package rpg.platform.core.spring.data.pageable;

import org.springframework.data.domain.Slice;

import java.util.List;

public record ApiPageableResponse<T>(List<T> items, boolean hasNext) {
  public static <T> ApiPageableResponse<T> from(Slice<T> slice) {
    return new ApiPageableResponse<>(slice.getContent(), slice.hasNext());
  }
}
