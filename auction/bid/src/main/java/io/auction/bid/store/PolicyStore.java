package io.auction.bid.store;

import io.auction.bid.aggregate.Policy;
import io.auction.bid.store.jpa.PolicyJpo;
import io.auction.bid.store.jpa.PolicyRepository;
import org.springframework.stereotype.Repository;

import java.util.NoSuchElementException;
import java.util.Optional;

@Repository
public class PolicyStore {
    //
    private final PolicyRepository policyRepository;

    public PolicyStore(PolicyRepository policyRepository) {
        //
        this.policyRepository = policyRepository;
    }

    public void create(Policy policy) {
        //
        this.policyRepository.save(new PolicyJpo(policy));
    }

    public Policy query(String itemId) {
        //
        Optional<PolicyJpo> jpo = this.policyRepository.queryByItemId(itemId);
        if (jpo.isPresent()) {
            return jpo.get().toPolicy();
        }
        throw new NoSuchElementException(String.format("Policy(%s) is not found", itemId));
    }

    public void update(Policy policy) {
        //
        this.policyRepository.save(new PolicyJpo(policy));
    }

}
