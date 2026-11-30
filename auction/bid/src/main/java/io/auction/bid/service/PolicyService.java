package io.auction.bid.service;

import io.auction.bid.aggregate.Policy;
import io.auction.bid.command.ChangeCurrentPrice;
import io.auction.bid.command.ChangePolicy;
import io.auction.bid.command.CreatePolicy;
import io.auction.bid.store.PolicyStore;
import org.springframework.stereotype.Service;

@Service
public class PolicyService {
    //
    private final PolicyStore policyStore;

    public PolicyService(PolicyStore policyStore) {
        //
        this.policyStore = policyStore;
    }

    public void createPolicy(CreatePolicy command) {
        //
        Policy policy = new Policy(command);
        this.policyStore.create(policy);
    }

    public void changeCurrentPrice(ChangeCurrentPrice command) {
        //
        Policy policy = this.policyStore.query(command.getItemId());
        policy.changeCurrentPrice(command);
        this.policyStore.update(policy);
    }

    public void changePolicy(ChangePolicy command) {
      //
      Policy policy = this.policyStore.query(command.getItemId());
      policy.changePolicy(command);
      this.policyStore.update(policy);
    }

}
