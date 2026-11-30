package io.auction.item.store;

import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;
import io.auction.item.aggregate.Item;
import io.auction.item.store.jpa.ItemJpo;
import io.auction.item.store.jpa.ItemRepository;
import io.auction.item.store.jpa.QItemJpo;
import io.auction.paging.Pagination;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Repository;

import java.security.SecureRandom;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.stream.Collectors;

@Repository
public class ItemStore {
    //
    private final ItemRepository itemRepository;
    private final JPAQueryFactory queryFactory;

    public ItemStore(ItemRepository itemRepository,
                     EntityManager entityManager) {
        //
        this.itemRepository = itemRepository;
        this.queryFactory = new JPAQueryFactory(entityManager);
    }

    public String generateIdentifier() {
        //
        String candidates = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789abcdefghijklmnopqrstuvwxyz";
        StringBuilder result = new StringBuilder(8);
        for (int i = 0; i < 8; i++) {
            int index = new SecureRandom().nextInt(62);
            result.append(candidates.charAt(index));
        }
        return result.toString();
    }

    public void create(Item item) {
        //
        this.itemRepository.save(new ItemJpo(item));
    }

    public void update(Item item) {
        //
        this.itemRepository.save(new ItemJpo(item));
    }

    public Item query(String itemId) {
        //
        Optional<ItemJpo> jpo = this.itemRepository.queryByItemId(itemId);
        if (jpo.isPresent()) {
            return jpo.get().toItem();
        }
        throw new NoSuchElementException(String.format("item(%s) is not found", itemId));
    }

    public Pagination<Item> querySellerItems(String sellerId, int page, int pageSize) {
        //
        QItemJpo itemJpo = QItemJpo.itemJpo;
        JPAQuery<ItemJpo> jpaQuery = queryFactory.select(itemJpo)
            .from(itemJpo)
            .where(itemJpo.sellerId.eq(sellerId));

        long total = jpaQuery.stream().count();

        jpaQuery = jpaQuery.offset((long) pageSize * (page - 1));
        jpaQuery = jpaQuery.limit(pageSize);

        return new Pagination<>(page, pageSize,
            jpaQuery.fetch().stream().map(ItemJpo::toItem).collect(Collectors.toList()),
            total / pageSize + (total % pageSize > 0 ? 1 : 0),
            total);
    }

}
