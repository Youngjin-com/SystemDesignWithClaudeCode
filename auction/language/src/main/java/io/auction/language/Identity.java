package io.auction.language;

import java.io.Serializable;

public record Identity(String id, String email, String name) implements Serializable {
    //
    public IdName toIdName() {
        //
        return new IdName(this.id, this.name);
    }

    @Override
    public String toString() {
        return "Identity{" +
                "id='" + id + '\'' +
                ", email='" + email + '\'' +
                ", name='" + name + '\'' +
                '}';
    }
}
