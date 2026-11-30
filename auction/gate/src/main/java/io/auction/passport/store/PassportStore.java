package io.auction.passport.store;

import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;
import io.auction.passport.aggregate.Passport;
import io.auction.passport.store.jpa.PassportJpo;
import io.auction.passport.store.jpa.PassportRepository;
import io.auction.passport.store.jpa.QPassportJpo;
import jakarta.persistence.EntityManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

import java.util.NoSuchElementException;
import java.util.Optional;

@Repository
public class PassportStore {
    //
    private static final Logger logger = LoggerFactory.getLogger(PassportStore.class);
    //
    private final PassportRepository passportRepository;
    //
    private final JPAQueryFactory queryFactory;

    public PassportStore(PassportRepository passportRepository,
                         EntityManager entityManager) {
        //
        this.passportRepository = passportRepository;
        //
        queryFactory = new JPAQueryFactory(entityManager);
    }

    public void create(Passport passport) {
        //
        this.passportRepository.save(new PassportJpo(passport));
    }

    public Passport query(String passportId) {
        //
        Optional<PassportJpo> jpo = this.passportRepository.queryByPassportId(passportId);
        if (jpo.isEmpty()) {
            throw new NoSuchElementException(String.format("Passport(%s) is not found.", passportId));
        }
        return jpo.get().toPassport();
    }

    public Passport queryEmailPassport(String email) {
        //
        QPassportJpo passportJpo = QPassportJpo.passportJpo;

        JPAQuery<PassportJpo> query = queryFactory.select(passportJpo)
            .from(passportJpo)
            .where(passportJpo.email.eq(email));

        PassportJpo jpo = query.fetchOne();
        if (jpo == null) {
            throw new NoSuchElementException(String.format("Passport(%s) is not found.", email));
        }
        return jpo.toPassport();
    }

    public void update(Passport passport) {
        //
        this.passportRepository.save(new PassportJpo(passport));
    }


    public void delete(String passportId) {
        //
        this.passportRepository.deleteByPassportId(passportId);
    }
}
