package io.auction.item.command;

import io.auction.Validatable;
import io.auction.message.AbstractedCommand;
import io.auction.util.EmailUtil;
import jodd.util.StringUtil;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CreateItem extends AbstractedCommand implements Validatable {
    //
    private transient String itemId;
    private String name;
    private String description;

    @Override
    public void validate() {
        //
        if (StringUtil.isEmpty(name)) {
            throw new IllegalArgumentException("The name is empty.");
        }
        if (StringUtil.isEmpty(description)) {
            throw new IllegalArgumentException("The description is empty.");
        }
    }
}
