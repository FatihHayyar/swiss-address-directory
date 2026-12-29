package ch.hslu.enlab.enlab_app.benchmark;

import ch.hslu.enlab.enlab_app.dto.response.AddressSearchResponse;
import ch.hslu.enlab.enlab_app.domain.entity.BuildingAddress;
import org.openjdk.jmh.annotations.*;
import org.openjdk.jmh.infra.Blackhole;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.MICROSECONDS)
@Warmup(iterations = 3, time = 1, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 5, time = 1, timeUnit = TimeUnit.SECONDS)
@Fork(1)
@State(Scope.Thread)
public class AddressMappingBenchmark {

    private List<BuildingAddress> addresses;

    @Setup(Level.Trial)
    public void setup() {
        addresses = new ArrayList<>();

        for (int i = 0; i < 10_000; i++) {
            addresses.add(new BuildingAddress(
                    i,
                    "Bahnhofstrasse",
                    String.valueOf(i),
                    "6000",
                    "Luzern",
                    "LU",
                    1061
            ));
        }
    }

    @Benchmark
    public void streamMapping(Blackhole bh) {
        List<AddressSearchResponse> result = addresses.stream()
                .map(this::toResponse)
                .toList();

        bh.consume(result);
    }

    @Benchmark
    public void forLoopMapping(Blackhole bh) {
        List<AddressSearchResponse> result = new ArrayList<>(addresses.size());

        for (BuildingAddress address : addresses) {
            result.add(toResponse(address));
        }

        bh.consume(result);
    }

    private AddressSearchResponse toResponse(BuildingAddress address) {
        return new AddressSearchResponse(
                address.getStreet(),
                address.getHouseNumber(),
                address.getZipCode(),
                address.getCity()
        );
    }
}