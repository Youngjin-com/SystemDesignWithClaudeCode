package io.auction.item.store.jpa;

import io.auction.item.aggregate.Item;
import io.auction.item.aggregate.Lifecycle;
import io.auction.item.aggregate.Policy;
import io.auction.language.IdName;
import io.auction.util.JsonUtil;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "TB_ITEM", comment = "상품")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ItemJpo {
    //
    @Id
    @Column(columnDefinition = "varchar(8)", comment = "상품식별자")
    private String itemId;
    @Column(comment = "상품명", length = 255)
    private String name;
    @Column(comment = "설명")
    @Lob
    private String description;
    @Column(comment = "판매자식별자", length = 8)
    private String sellerId;
    @Column(comment = "판매자명", length = 20)
    private String sellerName;
    @Column(comment = "현재입찰가")
    private int price;
    @Column(comment = "입찰규칙")
    @Lob
    private String policy;
    @Column(comment = "라이프사이클", length = 30)
    private String lifecycle;

    public ItemJpo(Item item) {
        //
        this.itemId = item.getItemId();
        this.name = item.getName();
        this.description = item.getDescription();
        this.sellerId = item.getSeller().id();
        this.sellerName = item.getSeller().name();
        this.price = item.getPrice();
        this.policy = JsonUtil.toJson(item.getPolicy());
        this.lifecycle = item.getLifecycle().toString();
    }

    public Item toItem() {
        //
        return new Item(this.itemId, this.name, this.description,
            new IdName(this.sellerId, this.sellerName),
            this.price,
            JsonUtil.fromJson(this.policy, Policy.class),
            Lifecycle.valueOf(this.lifecycle));
    }
}
