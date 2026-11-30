package io.auction.preliminary.endpoint;

import io.auction.paging.Pagination;
import io.auction.preliminary.aggregate.Preliminary;
import io.auction.preliminary.aggregate.SecretState;
import io.auction.preliminary.command.CreatePreliminary;
import io.auction.preliminary.command.CreateVerifiedPreliminary;
import io.auction.preliminary.command.ReissuePreliminarySecret;
import io.auction.preliminary.command.VerifyPreliminary;
import io.auction.preliminary.query.QueryPreliminaries;
import io.auction.preliminary.service.PreliminaryService;
import io.auction.security.EndpointAuthorize;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(value = "/**")
public class PreliminaryEndpoint {
    //
    private static final Logger logger = LoggerFactory.getLogger(PreliminaryEndpoint.class);
    //
    private final PreliminaryService preliminaryService;

    public PreliminaryEndpoint(PreliminaryService preliminaryService) {
        //
        this.preliminaryService = preliminaryService;
    }

    @EndpointAuthorize(anonymous = true)
    @PostMapping(headers = { "command=CreatePreliminary" })
    public String createPreliminary(@RequestBody CreatePreliminary command) {
        //
        command.validate();
        return this.preliminaryService.createPreliminary(command);
    }

    @PostMapping(headers = { "command=CreateVerifiedPreliminary" })
    public String createVerifiedPreliminary(@RequestBody CreateVerifiedPreliminary command) {
        //
        command.validate();
        return this.preliminaryService.createVerifiedPreliminary(command);
    }

    @EndpointAuthorize(anonymous = true)
    @PatchMapping(headers = { "command=VerifyPreliminary" })
    public void verifyPreliminary(@RequestBody VerifyPreliminary command) {
        //
        command.validate();
        this.preliminaryService.verifyPreliminary(command);
    }

    @EndpointAuthorize(anonymous = true)
    @PatchMapping(headers = { "command=ReissuePreliminarySecret" })
    public void reissuePreliminarySecret(@RequestBody ReissuePreliminarySecret command) {
        //
        command.validate();
        this.preliminaryService.reissuePreliminarySecret(command);
    }

    @EndpointAuthorize(anonymous = true)
    @GetMapping(headers = { "query=QueryPreliminaries"})
    public Pagination<Preliminary> queryPreliminaries(@RequestParam(defaultValue = "1") int page,
                                                      @RequestParam(defaultValue = "10") int pageSize,
                                                      @RequestParam(defaultValue = "") SecretState state) {
        //
        QueryPreliminaries query = new QueryPreliminaries(page, pageSize, state);
        return this.preliminaryService.queryPreliminaries(query);
    }
}
