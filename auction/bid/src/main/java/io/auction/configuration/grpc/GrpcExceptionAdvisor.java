package io.auction.configuration.grpc;

import io.grpc.Metadata;
import io.grpc.Status;
import io.grpc.StatusException;
import org.springframework.grpc.server.exception.GrpcExceptionHandler;
import org.springframework.stereotype.Component;

@Component
public class GrpcExceptionAdvisor implements GrpcExceptionHandler {
    //
    @Override
    public StatusException handleException(Throwable exception) {
        //
        exception.printStackTrace();

        StatusException result = new StatusException(Status.INTERNAL.withCause(exception));
        result.getTrailers().put(Metadata.Key.of("type", Metadata.ASCII_STRING_MARSHALLER), exception.getClass().getSimpleName());
        return result;
    }

}
