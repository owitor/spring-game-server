package rpg.platform.core.spring.data.pageable;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.data.domain.Limit;
import org.springframework.data.domain.OffsetScrollPosition;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import java.util.Optional;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PageableRequest implements Pageable {
  private Integer page;
  private Integer size;

  @Override
  public boolean isPaged() {
    return Pageable.super.isPaged();
  }

  @Override
  public boolean isUnpaged() {
    return Pageable.super.isUnpaged();
  }

  @Override
  public int getPageNumber() {
    return this.page != null ? this.page : 0;
  }

  @Override
  public int getPageSize() {
    return this.size != null ? this.size : 20;
  }

  @Override
  public long getOffset() {
    return (long) getPageNumber() * getPageSize();
  }

  @Override
  @NonNull
  public Sort getSort() {
    return Sort.unsorted();
  }

  @Override
  @NonNull
  public Sort getSortOr(@NonNull Sort sort) {
    return Pageable.super.getSortOr(sort);
  }

  @Override
  @NonNull
  public Pageable next() {
    return new PageableRequest(getPageNumber() + 1, getPageSize());
  }

  @Override
  @NonNull
  public Pageable previousOrFirst() {
    return getPageNumber() == 0 ? this : new PageableRequest(getPageNumber() - 1, getPageSize());
  }

  @Override
  @NonNull
  public Pageable first() {
    return new PageableRequest(0, getPageSize());
  }

  @Override
  @NonNull
  public Pageable withPage(int pageNumber) {
    return new PageableRequest(pageNumber, getPageSize());
  }

  @Override
  public boolean hasPrevious() {
    return getPageNumber() > 0;
  }

  @Override
  @NonNull
  public Optional<Pageable> toOptional() {
    return Pageable.super.toOptional();
  }

  @Override
  @NonNull
  public Limit toLimit() {
    return Pageable.super.toLimit();
  }

  @Override
  @NonNull
  public OffsetScrollPosition toScrollPosition() {
    return Pageable.super.toScrollPosition();
  }
}
