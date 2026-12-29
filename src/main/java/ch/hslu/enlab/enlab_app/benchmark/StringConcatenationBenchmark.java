package ch.hslu.enlab.enlab_app.benchmark;



import org.openjdk.jmh.annotations.*;

import java.util.concurrent.TimeUnit;

@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
@Warmup(iterations = 3)
@Measurement(iterations = 5)
@Fork(1)
@State(Scope.Thread)
public class StringConcatenationBenchmark {

    private String street;
    private String houseNumber;
    private String zipCode;
    private String city;

    @Setup
    public void setup() {
        street = "Pilatusstrasse";
        houseNumber = "10";
        zipCode = "6003";
        city = "Luzern";
    }

    @Benchmark
    public String simpleConcatenation() {
        return street + " " + houseNumber + ", " + zipCode + " " + city;
    }

    @Benchmark
    public String stringBuilder() {
        return new StringBuilder()
                .append(street)
                .append(" ")
                .append(houseNumber)
                .append(", ")
                .append(zipCode)
                .append(" ")
                .append(city)
                .toString();
    }

    @Benchmark
    public String stringBuffer() {
        return new StringBuffer()
                .append(street)
                .append(" ")
                .append(houseNumber)
                .append(", ")
                .append(zipCode)
                .append(" ")
                .append(city)
                .toString();
    }

    @Benchmark
    public String stringFormat() {
        return String.format("%s %s, %s %s", street, houseNumber, zipCode, city);
    }
}