package io.auction.preliminary.store;

import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;
import io.auction.paging.Pagination;
import io.auction.preliminary.aggregate.Preliminary;
import io.auction.preliminary.query.QueryPreliminaries;
import io.auction.preliminary.store.jpa.PreliminaryJpo;
import io.auction.preliminary.store.jpa.PreliminaryRepository;
import io.auction.preliminary.store.jpa.QPreliminaryJpo;
import jakarta.persistence.EntityManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

import java.security.SecureRandom;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.stream.Collectors;

@Repository
public class PreliminaryStore {
  //
  private static final Logger logger = LoggerFactory.getLogger(PreliminaryStore.class);
  //
  private static final String candidates = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789abcdefghijklmnopqrstuvwxyz";
  //
  private final PreliminaryRepository preliminaryRepository;
  private final JPAQueryFactory queryFactory;

  public PreliminaryStore(PreliminaryRepository preliminaryRepository,
                          EntityManager entityManager) {
    //
    this.preliminaryRepository = preliminaryRepository;
    this.queryFactory = new JPAQueryFactory(entityManager);
  }

  public String createIdentifier() {
    //
    String result;
    boolean exists;

    do {
        result = this.generateStringId();
        exists = this.preliminaryRepository.existsByPreliminaryId(result);
    } while (exists);

    return result;
  }

  private String generateStringId() {
    //
    StringBuilder result = new StringBuilder(8);
    for (int i = 0; i < 8; i++) {
        int index = new SecureRandom().nextInt(62);
        result.append(candidates.charAt(index));
    }
    return result.toString();
  }

  public void create(Preliminary preliminary) {
      //
      this.preliminaryRepository.save(new PreliminaryJpo(preliminary));
  }

  public Preliminary query(String preliminaryId) {
      //
      Optional<PreliminaryJpo> jpo = this.preliminaryRepository.queryByPreliminaryId(preliminaryId);
      if (jpo.isEmpty()) {
          throw new NoSuchElementException(String.format("Preliminary(%s) is not found.", preliminaryId));
      }
      return jpo.get().toPreliminary();
  }

  public Preliminary queryEmailPreliminary(String email) {
      //
      Optional<PreliminaryJpo> jpo = this.preliminaryRepository.queryByEmail(email);
      if (jpo.isEmpty()) {
          throw new NoSuchElementException(String.format("Preliminary(%s) is not found.", email));
      }
      return jpo.get().toPreliminary();
  }

  public boolean exists(String preliminaryId) {
      //
      return this.preliminaryRepository.existsByPreliminaryId(preliminaryId);
  }

  public boolean existsEmail(String email) {
      //
      return this.preliminaryRepository.existsByEmail(email);
  }

  public void update(Preliminary preliminary) {
      //
      this.preliminaryRepository.save(new PreliminaryJpo(preliminary));
  }

  public void delete(String preliminaryId) {
      //
      this.preliminaryRepository.deleteByPreliminaryId(preliminaryId);
  }

  public Pagination<Preliminary> queryPreliminaries(QueryPreliminaries query) {
      //
      QPreliminaryJpo preliminaryJpo = QPreliminaryJpo.preliminaryJpo;
      JPAQuery<PreliminaryJpo> jpaQuery = queryFactory.select(preliminaryJpo)
          .from(preliminaryJpo);

      if (query.getState() != null) {
          jpaQuery.where(preliminaryJpo.state.eq(query.getState().toString()));
      }

      long total = jpaQuery.stream().count();

      jpaQuery = jpaQuery.offset((long) query.getPageSize() * (query.getPage() - 1));
      jpaQuery = jpaQuery.limit(query.getPageSize());

      return new Pagination<>(query.getPage(), query.getPageSize(),
          jpaQuery.fetch().stream().map(PreliminaryJpo::toPreliminary).collect(Collectors.toList()),
          total / query.getPageSize() + (total % query.getPageSize() > 0 ? 1 : 0),
          total);
  }
}
