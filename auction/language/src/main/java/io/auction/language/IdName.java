package io.auction.language;

import java.util.Objects;

public record IdName(String id, String name) {
    //
    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        IdName idName = (IdName) o;
        return Objects.equals(id, idName.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
