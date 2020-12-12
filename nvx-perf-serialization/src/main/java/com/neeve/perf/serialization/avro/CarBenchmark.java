/**
 * Copyright 2016 Neeve Research, LLC
 *
 * This product includes software developed at Neeve Research, LLC
 * (http://www.neeveresearch.com/) as well as software licenced to
 * Neeve Research, LLC under one or more contributor license agreements.
 * See the NOTICE file distributed with this work for additional information
 * regarding copyright ownership.
 *
 * Neeve Research licenses this file to you under the Apache License,
 * Version 2.0 (the "License"); you may not use this file except in compliance
 * with the License.  You may obtain a copy of the License at:
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.neeve.perf.serialization.avro;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.ArrayList;

import com.neeve.perf.serialization.Provider;

public class CarBenchmark implements Provider {
    private static final String MANUFACTURER;
    private static final String MODEL;
    private static final String ENG_MAN_CODE;
    private static final String VEHICLE_CODE;
    static {
        MANUFACTURER = "MANUFACTURER";
        MODEL = "MODEL";
        ENG_MAN_CODE = "abc";
        VEHICLE_CODE = "abcdef";
    }

    private ByteBuffer encodeBuffer;
    final private ByteBuffer decodeBuffer;
    {
        decodeBuffer = doEncode();
    }

    private ByteBuffer doEncode() {
        Car.Builder builder = Car.newBuilder();
        builder.setCode(Code.A)
            .setModelYear(2005)
            .setSerialNumber(1234)
            .setAvailable(BooleanType.T)
            .setVehicleCode(VEHICLE_CODE);

        ArrayList<Integer> SOME_NUMBERS = new ArrayList<Integer>();
        for (int i = 0; i < 5; i++) SOME_NUMBERS.add(i);
        builder.setSomeNumbers(SOME_NUMBERS);

        ArrayList<OptionalExtras> EXTRAS = new ArrayList<OptionalExtras>();
        EXTRAS.add(OptionalExtras.sportsPack);
        EXTRAS.add(OptionalExtras.sunRoof);
        builder.setExtras(EXTRAS);

        Engine engine = Engine.newBuilder().setCapacity(4200).setNumCylinders(8).setManufacturerCode(ENG_MAN_CODE).build();
        builder.setEngine(engine);

        ArrayList<FuelFigure> FUEL_FIGURES = new ArrayList<FuelFigure>();
        FUEL_FIGURES.add(FuelFigure.newBuilder().setSpeed(30).setMpg(35.9f).build());
        FUEL_FIGURES.add(FuelFigure.newBuilder().setSpeed(55).setMpg(49.0f).build());
        FUEL_FIGURES.add(FuelFigure.newBuilder().setSpeed(75).setMpg(40.0f).build());
        builder.setFuelFigure(FUEL_FIGURES);

        ArrayList<PerformanceFigure> PERFORMANCE_FIGURES = new ArrayList<PerformanceFigure>();
        ArrayList<Acceleration> ACCELERATION = new ArrayList<Acceleration>();
        ACCELERATION.add(Acceleration.newBuilder().setMph(30).setSeconds(4.0f).build());
        ACCELERATION.add(Acceleration.newBuilder().setMph(60).setSeconds(7.5f).build());
        ACCELERATION.add(Acceleration.newBuilder().setMph(100).setSeconds(12.2f).build());
        PERFORMANCE_FIGURES.add(PerformanceFigure.newBuilder().setOctaneRating(95).setAcceleration(ACCELERATION).build());
        ACCELERATION = new ArrayList<Acceleration>();
        ACCELERATION.add(Acceleration.newBuilder().setMph(30).setSeconds(3.8f).build());
        ACCELERATION.add(Acceleration.newBuilder().setMph(60).setSeconds(7.1f).build());
        ACCELERATION.add(Acceleration.newBuilder().setMph(100).setSeconds(11.8f).build());
        PERFORMANCE_FIGURES.add(PerformanceFigure.newBuilder().setOctaneRating(99).setAcceleration(ACCELERATION).build());
        builder.setPerformanceFigure(PERFORMANCE_FIGURES);

        builder.setManufacturer(MANUFACTURER).setModel(MODEL);

        try {
            return builder.build().toByteBuffer();
        }
        catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private void doDecode() {
        try {
            Car car = Car.fromByteBuffer(decodeBuffer);
            car.getSerialNumber();
            car.getModelYear();
            car.getAvailable();
            car.getCode();
            car.getVehicleCode();
            for (int number: car.getSomeNumbers()) ;
            for (OptionalExtras extra: car.getExtras()) ;
            Engine engine = car.getEngine();
            engine.getCapacity();
            engine.getNumCylinders();
            engine.getManufacturerCode();
            for (FuelFigure fuelFigure: car.getFuelFigure()) {
                fuelFigure.getSpeed();
                fuelFigure.getMpg();
            }
            for (PerformanceFigure performanceFigure: car.getPerformanceFigure()) {
                performanceFigure.getOctaneRating();
                for (Acceleration acceleration: performanceFigure.getAcceleration()) {
                    acceleration.getMph();
                    acceleration.getSeconds();
                }
            }
            car.getManufacturer();
            car.getModel();
        }
        catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public String name() {
        return "avro";
    }

    @Override
    public void prepareToEncode() {
    }

    @Override
    public void encode() {
        encodeBuffer = doEncode();
    }

    @Override
    public int encodedLength() {
        return encodeBuffer.remaining();
    }

    @Override
    public void postEncode() {
    }

    @Override
    public void prepareToDecode() {
        decodeBuffer.mark();
    }

    @Override
    public void decode() {
        doDecode();
    }

    @Override
    public int decodedLength() {
        return decodeBuffer.remaining();
    }

    @Override
    public void postDecode() {
        decodeBuffer.reset();
    }
}
